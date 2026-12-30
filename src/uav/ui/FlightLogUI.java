package uav.ui;

import uav.entity.FlightLog;
import uav.entity.Pilot;
import uav.service.FlightLogService;
import uav.util.ConsoleUtil;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 界面层：飞行记录
 */
public class FlightLogUI {
    private final FlightLogService flightLogService = new FlightLogService();

    /** 飞手：登记、查看自己的记录、按任务查询 */
    public void showForPilot(Pilot pilot) {
        while (true) {
            System.out.println();
            System.out.println("---------- 飞行记录 ----------");
            System.out.println("  1. 登记飞行记录");
            System.out.println("  2. 我的飞行记录");
            System.out.println("  3. 按任务查询");
            System.out.println("  0. 返回");
            String choice = ConsoleUtil.read("请选择：");
            switch (choice) {
                case "1":
                    add();
                    break;
                case "2":
                    printList(flightLogService.listByPilot(pilot.getPilotNo()));
                    break;
                case "3":
                    byMission();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("  无效选项，请重新输入！");
            }
        }
    }

    /** 设备管理员：查看全部、按任务查询 */
    public void showForAdmin() {
        while (true) {
            System.out.println();
            System.out.println("---------- 飞行记录管理 ----------");
            System.out.println("  1. 查看全部记录");
            System.out.println("  2. 按任务查询");
            System.out.println("  0. 返回");
            String choice = ConsoleUtil.read("请选择：");
            switch (choice) {
                case "1":
                    printList(flightLogService.listAll());
                    break;
                case "2":
                    byMission();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("  无效选项，请重新输入！");
            }
        }
    }

    private void add() {
        System.out.println("---------- 登记飞行记录 ----------");
        String missionNo = ConsoleUtil.readRequired("请输入任务编号：");
        LocalDateTime takeoff = ConsoleUtil.readDateTime("请输入起飞时间");
        LocalDateTime landing = ConsoleUtil.readDateTime("请输入降落时间");
        String route = ConsoleUtil.readRequired("请输入航线：");
        String abnormal = ConsoleUtil.read("请输入异常说明（无异常直接回车）：");
        if (abnormal.isEmpty()) {
            abnormal = "无";
        }
        try {
            FlightLog log = flightLogService.add(missionNo, takeoff, landing, route, abnormal);
            System.out.println("  登记成功，记录编号：" + log.getLogNo()
                    + "，飞行时长：" + log.getDurationMinutes() + " 分钟");
        } catch (RuntimeException e) {
            System.out.println("  登记失败：" + e.getMessage());
        }
    }

    private void byMission() {
        String missionNo = ConsoleUtil.readRequired("请输入任务编号：");
        try {
            printList(flightLogService.listByMission(missionNo));
        } catch (RuntimeException e) {
            System.out.println("  查询失败：" + e.getMessage());
        }
    }

    private void printList(List<FlightLog> list) {
        if (list.isEmpty()) {
            System.out.println("  暂无飞行记录。");
            return;
        }
        for (FlightLog log : list) {
            System.out.println("  " + log.getLogNo() + " | 任务:" + log.getMissionNo()
                    + " | 航线:" + log.getRoute()
                    + " | " + ConsoleUtil.format(log.getTakeoffTime()) + " ~ " + ConsoleUtil.format(log.getLandingTime())
                    + " | " + log.getDurationMinutes() + "分钟 | 异常:" + log.getAbnormal());
        }
    }
}
