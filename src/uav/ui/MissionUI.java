package uav.ui;

import uav.entity.Mission;
import uav.entity.Pilot;
import uav.service.MissionService;
import uav.util.ConsoleUtil;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 界面层：飞行任务
 */
public class MissionUI {
    private final MissionService missionService = new MissionService();

    /** 设备管理员：全部任务 + 完整生命周期操作（含指派） */
    public void showForAdmin() {
        while (true) {
            System.out.println();
            System.out.println("---------- 飞行任务管理 ----------");
            System.out.println("  1. 查看全部任务");
            System.out.println("  2. 创建任务");
            System.out.println("  3. 指派任务");
            System.out.println("  4. 取消任务");
            System.out.println("  5. 开始执行");
            System.out.println("  6. 结束任务");
            System.out.println("  7. 关闭任务");
            System.out.println("  0. 返回");
            String choice = ConsoleUtil.read("请选择：");
            switch (choice) {
                case "1":
                    printList(missionService.listAll());
                    break;
                case "2":
                    create(null);
                    break;
                case "3":
                    assign();
                    break;
                case "4":
                    cancel();
                    break;
                case "5":
                    start();
                    break;
                case "6":
                    finish();
                    break;
                case "7":
                    close();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("  无效选项，请重新输入！");
            }
        }
    }

    /** 飞手：我的任务 + 创建任务（自动指派给自己） + 执行操作 */
    public void showForPilot(Pilot current) {
        while (true) {
            System.out.println();
            System.out.println("---------- 飞行任务 ----------");
            System.out.println("  1. 我的任务");
            System.out.println("  2. 创建任务");
            System.out.println("  3. 开始执行");
            System.out.println("  4. 结束任务");
            System.out.println("  5. 关闭任务");
            System.out.println("  6. 取消任务");
            System.out.println("  0. 返回");
            String choice = ConsoleUtil.read("请选择：");
            switch (choice) {
                case "1":
                    printList(missionService.listByPilot(current.getPilotNo()));
                    break;
                case "2":
                    create(current);
                    break;
                case "3":
                    start();
                    break;
                case "4":
                    finish();
                    break;
                case "5":
                    close();
                    break;
                case "6":
                    cancel();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("  无效选项，请重新输入！");
            }
        }
    }

    private void create(Pilot actor) {
        System.out.println("---------- 创建飞行任务 ----------");
        String name = ConsoleUtil.readRequired("请输入任务名称：");
        String area = ConsoleUtil.readRequired("请输入作业区域：");
        LocalDateTime start = ConsoleUtil.readDateTime("请输入开始时间");
        LocalDateTime end = ConsoleUtil.readDateTime("请输入结束时间");
        try {
            boolean immediate = ConsoleUtil.confirm("是否立即指派飞手与无人机");
            String droneNo = null;
            String pilotNo = null;
            if (immediate) {
                droneNo = ConsoleUtil.readRequired("请输入无人机编号：");
                pilotNo = actor != null ? actor.getPilotNo() : ConsoleUtil.readRequired("请输入执行飞手工号：");
            }
            Mission mission = missionService.create(name, area, start, end, droneNo, pilotNo);
            System.out.println("  任务创建成功，任务编号：" + mission.getMissionNo()
                    + "，状态：" + mission.getStatus().getLabel());
        } catch (RuntimeException e) {
            System.out.println("  创建失败：" + e.getMessage());
        }
    }

    private void assign() {
        String missionNo = ConsoleUtil.readRequired("请输入任务编号：");
        String droneNo = ConsoleUtil.readRequired("请输入无人机编号：");
        String pilotNo = ConsoleUtil.readRequired("请输入执行飞手工号：");
        try {
            missionService.assign(missionNo, droneNo, pilotNo);
            System.out.println("  指派成功，状态：已指派");
        } catch (RuntimeException e) {
            System.out.println("  指派失败：" + e.getMessage());
        }
    }

    private void cancel() {
        String missionNo = ConsoleUtil.readRequired("请输入任务编号：");
        try {
            missionService.cancel(missionNo);
            System.out.println("  任务已取消（状态：已取消）");
        } catch (RuntimeException e) {
            System.out.println("  操作失败：" + e.getMessage());
        }
    }

    private void start() {
        String missionNo = ConsoleUtil.readRequired("请输入任务编号：");
        try {
            missionService.start(missionNo);
            System.out.println("  已开始执行（状态：执行中）");
        } catch (RuntimeException e) {
            System.out.println("  操作失败：" + e.getMessage());
        }
    }

    private void finish() {
        String missionNo = ConsoleUtil.readRequired("请输入任务编号：");
        try {
            missionService.finish(missionNo);
            System.out.println("  任务已结束（状态：已结束），请登记飞行记录后再关闭任务。");
        } catch (RuntimeException e) {
            System.out.println("  操作失败：" + e.getMessage());
        }
    }

    private void close() {
        String missionNo = ConsoleUtil.readRequired("请输入任务编号：");
        try {
            missionService.close(missionNo);
            System.out.println("  任务已关闭（状态：已关闭）");
        } catch (RuntimeException e) {
            System.out.println("  操作失败：" + e.getMessage());
        }
    }

    private void printList(List<Mission> list) {
        if (list.isEmpty()) {
            System.out.println("  暂无任务。");
            return;
        }
        for (Mission mission : list) {
            System.out.println("  " + mission.getMissionNo() + " | " + mission.getName()
                    + " | " + mission.getArea()
                    + " | " + ConsoleUtil.format(mission.getStartTime())
                    + " ~ " + ConsoleUtil.format(mission.getEndTime())
                    + " | 无人机:" + (mission.getDroneNo() == null ? "未指派" : mission.getDroneNo())
                    + " | 飞手:" + (mission.getPilotNo() == null ? "未指派" : mission.getPilotNo())
                    + " | " + mission.getStatus().getLabel());
        }
    }
}
