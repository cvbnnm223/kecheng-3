package uav.entity;

import uav.entity.enums.MissionStatus;
import java.time.LocalDateTime;

/**
 * 飞行任务
 */
public class Mission {
    private String missionNo;             // 任务编号（主键）
    private String name;                  // 任务名称
    private String area;                  // 作业区域
    private LocalDateTime startTime;      // 开始时间
    private LocalDateTime endTime;        // 结束时间
    private String droneNo;               // 无人机编号（待指派时为空）
    private String pilotNo;               // 飞手工号（待指派时为空）
    private MissionStatus status;         // 任务状态

    public Mission() {
    }

    public String getMissionNo() {
        return missionNo;
    }

    public void setMissionNo(String missionNo) {
        this.missionNo = missionNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getDroneNo() {
        return droneNo;
    }

    public void setDroneNo(String droneNo) {
        this.droneNo = droneNo;
    }

    public String getPilotNo() {
        return pilotNo;
    }

    public void setPilotNo(String pilotNo) {
        this.pilotNo = pilotNo;
    }

    public MissionStatus getStatus() {
        return status;
    }

    public void setStatus(MissionStatus status) {
        this.status = status;
    }
}
