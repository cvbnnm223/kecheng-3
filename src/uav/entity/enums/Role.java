package uav.entity.enums;

/**
 * 用户角色
 */
public enum Role {
    PILOT("飞手"),
    ADMIN("设备管理员");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
