package uav.service;

import uav.dao.DroneDao;
import uav.dao.MaintainRecordDao;
import uav.entity.Drone;
import uav.entity.MaintainRecord;
import uav.entity.enums.DeviceStatus;
import uav.entity.enums.MaintainType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 业务层：维护保养管理
 */
public class MaintainService {
    private static final int REMIND_DAYS = 7; // 提前 7 天提醒

    private final MaintainRecordDao maintainRecordDao = new MaintainRecordDao();
    private final DroneDao droneDao = new DroneDao();

    /**
     * 登记保养 / 维修记录：
     * 1. 下次到期日为空时按类型默认周期推算（保养 90 天、维修 30 天）；
     * 2. 类型为“维修”时，把设备状态置为“维修中”（停用状态保持不变）。
     */
    public MaintainRecord add(String droneNo, MaintainType type, LocalDate date,
                              double cost, LocalDate nextDate) {
        Drone drone = droneDao.findByDroneNo(droneNo);
        if (drone == null) {
            throw new IllegalArgumentException("无人机不存在：" + droneNo);
        }
        if (date == null) {
            throw new IllegalArgumentException("维护日期不能为空");
        }
        if (cost < 0) {
            throw new IllegalArgumentException("费用不能为负数");
        }
        if (nextDate == null) {
            nextDate = date.plusDays(type.getDefaultCycleDays());
        }

        MaintainRecord record = new MaintainRecord();
        record.setRecordNo("R" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")));
        record.setDroneNo(droneNo);
        record.setType(type);
        record.setMaintainDate(date);
        record.setCost(cost);
        record.setNextDate(nextDate);
        maintainRecordDao.insert(record);

        if (type == MaintainType.REPAIR && drone.getStatus() != DeviceStatus.DISABLED) {
            droneDao.updateStatus(droneNo, DeviceStatus.MAINTENANCE);
        }
        return record;
    }

    /**
     * 完成维修：仅“维修中”的设备可恢复为“可用”
     */
    public void finishRepair(String droneNo) {
        Drone drone = droneDao.findByDroneNo(droneNo);
        if (drone == null) {
            throw new IllegalArgumentException("无人机不存在：" + droneNo);
        }
        if (drone.getStatus() != DeviceStatus.MAINTENANCE) {
            throw new IllegalStateException("该无人机当前不是“维修中”状态：" + drone.getStatus().getLabel());
        }
        droneDao.updateStatus(droneNo, DeviceStatus.AVAILABLE);
    }

    /**
     * 到期提醒：下次到期日 <= 今天 + 7 天的记录（包含已超期）
     */
    public List<MaintainRecord> listReminders() {
        return maintainRecordDao.findReminders(LocalDate.now().plusDays(REMIND_DAYS));
    }

    public List<MaintainRecord> listByDrone(String droneNo) {
        return maintainRecordDao.findByDrone(droneNo);
    }

    public List<MaintainRecord> listAll() {
        return maintainRecordDao.findAll();
    }
}
