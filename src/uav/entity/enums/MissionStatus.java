package uav.entity.enums;

/**
 * 飞行任务状态
 */
public enum MissionStatus {
    PENDING("待指派"),
    ASSIGNED("已指派"),
    IN_PROGRESS("执行中"),
    FINISHED("已结束"),
    CLOSED("已关闭"),
    CANCELLED("已取消");

    private final String label;

    MissionStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 已指派或执行中的任务占用无人机时段，用于时间冲突检测
     */
    public boolean isActive() {
        return this == ASSIGNED || this == IN_PROGRESS;
    }
}
