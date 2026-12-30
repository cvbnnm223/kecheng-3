package uav.entity;

import java.time.LocalDateTime;

/**
 * 飞行记录
 */
public class FlightLog {
    private String logNo;                    // 记录编号（主键）
    private String missionNo;                // 任务编号
    private String route;                    // 航线
    private LocalDateTime takeoffTime;       // 起飞时间
    private LocalDateTime landingTime;       // 降落时间
    private int durationMinutes;             // 飞行时长（分钟，由 Duration 计算）
    private String abnormal;                 // 异常说明

    public FlightLog() {
    }

    public String getLogNo() {
        return logNo;
    }

    public void setLogNo(String logNo) {
        this.logNo = logNo;
    }

    public String getMissionNo() {
        return missionNo;
    }

    public void setMissionNo(String missionNo) {
        this.missionNo = missionNo;
    }

    public String getRoute() {
        return route;
    }

    public void setRoute(String route) {
        this.route = route;
    }

    public LocalDateTime getTakeoffTime() {
        return takeoffTime;
    }

    public void setTakeoffTime(LocalDateTime takeoffTime) {
        this.takeoffTime = takeoffTime;
    }

    public LocalDateTime getLandingTime() {
        return landingTime;
    }

    public void setLandingTime(LocalDateTime landingTime) {
        this.landingTime = landingTime;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getAbnormal() {
        return abnormal;
    }

    public void setAbnormal(String abnormal) {
        this.abnormal = abnormal;
    }
}
