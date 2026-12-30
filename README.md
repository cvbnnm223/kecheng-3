# 无人机管理系统的设计与实现（Java 三层架构）

课程设计项目：仅使用 **Java 基础 + JDBC**（无 Spring、MyBatis 等任何框架），采用经典三层架构：

```
界面层（ui，控制台菜单） → 业务层（service，业务规则） → 数据访问层（dao，JDBC） → MySQL
                                    工具层（util）：DBUtil、ConsoleUtil
```

## 一、目录结构

```
Java代码/
├── db/
│   └── schema.sql                 建库建表脚本（含示例数据）
├── src/
│   └── uav/
│       ├── App.java               程序入口
│       ├── entity/                实体层（POJO）
│       │   ├── Pilot.java         飞手/管理员
│       │   ├── Drone.java         无人机档案
│       │   ├── Mission.java       飞行任务
│       │   ├── FlightLog.java     飞行记录
│       │   ├── MaintainRecord.java 保养/维修记录
│       │   ├── DurationStat.java  汇总统计行（报表 DTO）
│       │   └── enums/             枚举
│       │       ├── Role.java            角色：飞手 / 设备管理员
│       │       ├── DeviceStatus.java    设备状态：可用 / 维修中 / 停用
│       │       ├── MissionStatus.java   任务状态：待指派/已指派/执行中/已结束/已关闭/已取消
│       │       └── MaintainType.java    维护类型：保养（默认周期90天）/ 维修（30天）
│       ├── dao/                  数据访问层（JDBC）
│       │   ├── PilotDao.java
│       │   ├── DroneDao.java
│       │   ├── MissionDao.java
│       │   ├── FlightLogDao.java
│       │   └── MaintainRecordDao.java
│       ├── service/              业务层
│       │   ├── AuthService.java      注册、登录、人员管理
│       │   ├── DroneService.java     无人机档案
│       │   ├── MissionService.java   任务生命周期 + 冲突检测
│       │   ├── FlightLogService.java 飞行记录 + 时长计算
│       │   ├── MaintainService.java  维护登记、完成维修、到期提醒
│       │   └── ReportService.java    任务统计、飞行时长汇总
│       ├── ui/                   界面层（控制台）
│       │   ├── LoginUI.java
│       │   ├── MainMenuUI.java
│       │   ├── DroneUI.java
│       │   ├── MissionUI.java
│       │   ├── FlightLogUI.java
│       │   ├── MaintainUI.java
│       │   └── ReportUI.java
│       └── util/
│           ├── DBUtil.java        JDBC 连接（驱动加载、URL/账号密码）
│           └── ConsoleUtil.java   控制台输入、日期解析与格式化
└── README.md
```

## 二、运行环境与准备

1. JDK 8 及以上（开发与验证使用 JDK 21）。
2. MySQL 8.x，并下载 **mysql-connector-j** 驱动 jar（例如 `mysql-connector-j-8.x.jar`）。
3. 执行建库脚本（可在 Navicat / MySQL 命令行中执行）：

```sql
source db/schema.sql;
```

4. 按本机情况修改 `src/uav/util/DBUtil.java` 中的 `URL / USERNAME / PASSWORD`（默认 `root / root`）。

## 三、编译与运行

在 `Java代码` 目录下执行（Windows 用 `;` 分隔 classpath，Linux/Mac 用 `:`）：

```bash
javac -encoding UTF-8 -d out src/uav/entity/enums/*.java src/uav/entity/*.java src/uav/util/*.java src/uav/dao/*.java src/uav/service/*.java src/uav/ui/*.java src/uav/App.java

java -cp "out;mysql-connector-j-8.x.jar" uav.Main
```

> 也可以直接在 IntelliJ IDEA 中打开 `Java代码` 目录，将 mysql-connector-j 加入 Libraries，运行 `uav.Main`。

## 四、默认账号

| 账号 | 密码 | 角色 |
|---|---|---|
| admin | 123456 | 设备管理员 |
| P001 | 123456 | 飞手（张三） |
| P002 | 123456 | 飞手（李四） |

飞手也可以在登录界面选择“飞手注册”自行注册（需填写唯一工号与操作证书编号）。

## 五、功能与业务规则对照

| 需求 | 实现位置 |
|---|---|
| 注册与登录，飞手登记操作证书编号 | `AuthService.register/login`、`LoginUI` |
| 无人机档案 增/删/改/查/状态维护 | `DroneService`、`DroneUI`、`DroneDao` |
| 飞行任务：创建、指派、取消、开始、结束、关闭 | `MissionService`、`MissionUI`（状态机：待指派→已指派→执行中→已结束→已关闭，可取消） |
| 同一无人机同一时段不可重复指派 | `MissionService.findConflict`：查同机“已指派/执行中”任务，`Comparator.comparing(Mission::getStartTime)` 排序后遍历比较区间是否重叠 |
| 维修中/停用的无人机不可指派 | `DroneService` + `MissionService.validateAssignTarget`（`DeviceStatus.canAssign()`） |
| 任务结束必须登记飞行记录才能关闭 | `MissionService.close`：检查 `FlightLogDao.findByMission` 是否为空 |
| 飞行记录：起降时间、航线、飞行时长、异常说明 | `FlightLogService.add`：`Duration.between(takeoff, landing).toMinutes()` 计算时长 |
| 维护保养：保养/维修登记、到期提醒 | `MaintainService.add/listReminders`；维修登记自动置“维修中”，`finishRepair` 恢复“可用”；提前 7 天提醒，区分已超期/即将到期 |
| 后台管理：设备/人员管理、任务统计、飞行时长报表 | `MainMenuUI.managePilots`、`ReportService`（按状态统计；`SUM(duration_min)` 按飞手/无人机汇总） |

## 六、设计要点

- **枚举**：`DeviceStatus`、`MissionStatus`、`MaintainType`、`Role` 统一表示设备与任务状态，数据库中存枚举名称，界面显示中文标签。
- **时间处理**：任务是 `LocalDateTime`（起止时间）；飞行记录用 `LocalDateTime` + `Duration` 计算时长；保养用 `LocalDate` 与默认周期推算下次到期日。
- **冲突检测**：集合遍历 + `Comparator` 排序，判断 `新开始 < 旧结束 && 新结束 > 旧开始`。
- **JDBC**：所有 SQL 使用 `PreparedStatement` 参数化，`try-with-resources` 自动关闭连接；数据库异常在 DAO 层统一包装为运行时异常，由界面层捕获并提示。
- **权限**：登录后按 `Role` 进入不同主菜单——飞手可查询档案、参与任务、登记飞行记录、查看到期提醒；设备管理员可管理档案与人员、指派/取消任务、查看全部记录与统计报表。
