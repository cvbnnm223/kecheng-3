package uav.entity;

/**
 * 飞行时长汇总统计行（报表 DTO）
 */
public class DurationStat {
    private String name;          // 飞手（工号 姓名）或无人机（编号 型号）
    private long totalMinutes;    // 累计飞行时长（分钟）

    public DurationStat() {
    }

    public DurationStat(String name, long totalMinutes) {
        this.name = name;
        this.totalMinutes = totalMinutes;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getTotalMinutes() {
        return totalMinutes;
    }

    public void setTotalMinutes(long totalMinutes) {
        this.totalMinutes = totalMinutes;
    }
}
