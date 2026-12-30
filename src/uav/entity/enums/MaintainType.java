package uav.entity.enums;

/**
 * 维护保养类型
 */
public enum MaintainType {
    MAINTAIN("保养", 90),
    REPAIR("维修", 30);

    private final String label;
    private final int defaultCycleDays; // 未填写下次到期日时，按该周期自动推算

    MaintainType(String label, int defaultCycleDays) {
        this.label = label;
        this.defaultCycleDays = defaultCycleDays;
    }

    public String getLabel() {
        return label;
    }

    public int getDefaultCycleDays() {
        return defaultCycleDays;
    }
}
