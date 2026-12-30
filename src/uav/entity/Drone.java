package uav.entity;

import uav.entity.enums.DeviceStatus;

/**
 * 无人机档案
 */
public class Drone {
    private String droneNo;           // 编号（主键）
    private String model;             // 型号
    private double payloadKg;         // 载重（kg）
    private int enduranceMin;         // 续航（分钟）
    private DeviceStatus status;      // 状态
    private String department;        // 所属部门

    public Drone() {
    }

    public String getDroneNo() {
        return droneNo;
    }

    public void setDroneNo(String droneNo) {
        this.droneNo = droneNo;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public double getPayloadKg() {
        return payloadKg;
    }

    public void setPayloadKg(double payloadKg) {
        this.payloadKg = payloadKg;
    }

    public int getEnduranceMin() {
        return enduranceMin;
    }

    public void setEnduranceMin(int enduranceMin) {
        this.enduranceMin = enduranceMin;
    }

    public DeviceStatus getStatus() {
        return status;
    }

    public void setStatus(DeviceStatus status) {
        this.status = status;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}
