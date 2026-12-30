package uav.ui;

import uav.entity.Pilot;
import uav.entity.enums.Role;
import uav.service.AuthService;
import uav.util.ConsoleUtil;

import java.util.List;

/**
 * 界面层：主菜单（按角色显示不同功能）
 */
public class MainMenuUI {
    private final Pilot current;
    private final AuthService authService = new AuthService();
    private final DroneUI droneUI = new DroneUI();
    private final MissionUI missionUI = new MissionUI();
    private final FlightLogUI flightLogUI = new FlightLogUI();
    private final MaintainUI maintainUI = new MaintainUI();
    private final ReportUI reportUI = new ReportUI();

    public MainMenuUI(Pilot current) {
        this.current = current;
    }

    public void show() {
        if (current.getRole() == Role.ADMIN) {
            showAdminMenu();
        } else {
            showPilotMenu();
        }
    }

    private void showAdminMenu() {
        while (true) {
            System.out.println();
            System.out.println("========== 主菜单（" + current.getName() + " - " + current.getRole().getLabel() + "）==========");
            System.out.println("  1. 无人机档案管理");
            System.out.println("  2. 飞手管理");
            System.out.println("  3. 飞行任务管理");
            System.out.println("  4. 飞行记录管理");
            System.out.println("  5. 维护保养管理");
            System.out.println("  6. 统计报表");
            System.out.println("  0. 退出登录");
            String choice = ConsoleUtil.read("请选择：");
            switch (choice) {
                case "1":
                    droneUI.showForAdmin();
                    break;
                case "2":
                    managePilots();
                    break;
                case "3":
                    missionUI.showForAdmin();
                    break;
                case "4":
                    flightLogUI.showForAdmin();
                    break;
                case "5":
                    maintainUI.showForAdmin();
                    break;
                case "6":
                    reportUI.show();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("  无效选项，请重新输入！");
            }
        }
    }

    private void showPilotMenu() {
        while (true) {
            System.out.println();
            System.out.println("========== 主菜单（" + current.getName() + " - " + current.getRole().getLabel() + "）==========");
            System.out.println("  1. 无人机档案查询");
            System.out.println("  2. 飞行任务（我的任务 / 创建 / 开始 / 结束 / 关闭 / 取消）");
            System.out.println("  3. 飞行记录（登记 / 我的记录 / 按任务查询）");
            System.out.println("  4. 维护到期提醒");
            System.out.println("  0. 退出登录");
            String choice = ConsoleUtil.read("请选择：");
            switch (choice) {
                case "1":
                    droneUI.showForPilot();
                    break;
                case "2":
                    missionUI.showForPilot(current);
                    break;
                case "3":
                    flightLogUI.showForPilot(current);
                    break;
                case "4":
                    maintainUI.listReminders();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("  无效选项，请重新输入！");
            }
        }
    }

    private void managePilots() {
        System.out.println();
        System.out.println("---------- 飞手管理 ----------");
        System.out.println("  1. 查看人员列表");
        System.out.println("  2. 删除飞手");
        System.out.println("  0. 返回");
        String choice = ConsoleUtil.read("请选择：");
        if ("1".equals(choice)) {
            List<Pilot> list = authService.listAll();
            if (list.isEmpty()) {
                System.out.println("  暂无人员数据。");
                return;
            }
            for (Pilot pilot : list) {
                System.out.println("  " + pilot.getPilotNo() + " | " + pilot.getName()
                        + " | 证书:" + pilot.getCertNo() + " | " + pilot.getPhone()
                        + " | " + pilot.getRole().getLabel());
            }
        } else if ("2".equals(choice)) {
            String pilotNo = ConsoleUtil.readRequired("请输入要删除的工号：");
            if (!ConsoleUtil.confirm("确认删除工号为 " + pilotNo + " 的人员？")) {
                System.out.println("  已取消删除。");
                return;
            }
            try {
                authService.deletePilot(pilotNo);
                System.out.println("  删除成功！");
            } catch (RuntimeException e) {
                System.out.println("  删除失败：" + e.getMessage());
            }
        } else if (!"0".equals(choice)) {
            System.out.println("  无效选项，请重新输入！");
        }
    }
}
