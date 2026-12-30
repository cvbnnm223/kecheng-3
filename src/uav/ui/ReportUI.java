package uav.ui;

import uav.entity.DurationStat;
import uav.entity.enums.MissionStatus;
import uav.service.ReportService;
import uav.util.ConsoleUtil;

import java.util.List;
import java.util.Map;

/**
 * 界面层：统计报表
 */
public class ReportUI {
    private final ReportService reportService = new ReportService();

    public void show() {
        while (true) {
            System.out.println();
            System.out.println("---------- 统计报表 ----------");
            System.out.println("  1. 任务状态统计");
            System.out.println("  2. 飞行时长汇总（按飞手）");
            System.out.println("  3. 飞行时长汇总（按无人机）");
            System.out.println("  0. 返回");
            String choice = ConsoleUtil.read("请选择：");
            switch (choice) {
                case "1":
                    taskStats();
                    break;
                case "2":
                    printDuration("按飞手", reportService.durationByPilot());
                    break;
                case "3":
                    printDuration("按无人机", reportService.durationByDrone());
                    break;
                case "0":
                    return;
                default:
                    System.out.println("  无效选项，请重新输入！");
            }
        }
    }

    private void taskStats() {
        Map<MissionStatus, Integer> stats = reportService.countMissionByStatus();
        System.out.println("  ---- 任务状态统计 ----");
        int total = 0;
        for (Map.Entry<MissionStatus, Integer> entry : stats.entrySet()) {
            System.out.println("  " + entry.getKey().getLabel() + "：" + entry.getValue() + " 个");
            total += entry.getValue();
        }
        System.out.println("  合计：" + total + " 个任务");
    }

    private void printDuration(String title, List<DurationStat> list) {
        System.out.println("  ---- 飞行时长汇总（" + title + "）----");
        if (list.isEmpty()) {
            System.out.println("  暂无飞行记录数据。");
            return;
        }
        long total = 0;
        for (DurationStat stat : list) {
            System.out.println("  " + stat.getName() + "：" + stat.getTotalMinutes() + " 分钟（约 "
                    + String.format("%.1f", stat.getTotalMinutes() / 60.0) + " 小时）");
            total += stat.getTotalMinutes();
        }
        System.out.println("  合计：" + total + " 分钟（约 " + String.format("%.1f", total / 60.0) + " 小时）");
    }
}
