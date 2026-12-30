package uav.entity.enums;

/**
 * 无人机设备状态
 */
public enum DeviceStatus {
    AVAILABLE("可用"),
    MAINTENANCE("维修中"),
    DISABLED("停用");

    private final String label;

    DeviceStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 只有“可用”状态的无人机才能被指派任务
     */
    public boolean canAssign() {
        return this == AVAILABLE;
    }
}
