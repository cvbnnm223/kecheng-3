package uav.entity;

import uav.entity.enums.MaintainType;
import java.time.LocalDate;

/**
 * 保养 / 维修记录
 */
public class MaintainRecord {
    private String recordNo;                // 记录编号（主键）
    private String droneNo;                 // 无人机编号
    private MaintainType type;              // 类型：保养 / 维修
    private LocalDate maintainDate;         // 维护日期
    private double cost;                    // 费用
    private LocalDate nextDate;             // 下次到期日（用于到期提醒）

    public MaintainRecord() {
    }

    public String getRecordNo() {
        return recordNo;
    }

    public void setRecordNo(String recordNo) {
        this.recordNo = recordNo;
    }

    public String getDroneNo() {
        return droneNo;
    }

    public void setDroneNo(String droneNo) {
        this.droneNo = droneNo;
    }

    public MaintainType getType() {
        return type;
    }

    public void setType(MaintainType type) {
        this.type = type;
    }

    public LocalDate getMaintainDate() {
        return maintainDate;
    }

    public void setMaintainDate(LocalDate maintainDate) {
        this.maintainDate = maintainDate;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public LocalDate getNextDate() {
        return nextDate;
    }

    public void setNextDate(LocalDate nextDate) {
        this.nextDate = nextDate;
    }
}
