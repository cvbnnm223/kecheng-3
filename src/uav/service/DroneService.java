package uav.service;

import uav.dao.DroneDao;
import uav.dao.MissionDao;
import uav.entity.Drone;
import uav.entity.enums.DeviceStatus;

import java.util.List;

/**
 * 业务层：无人机档案管理
 */
public class DroneService {
    private final DroneDao droneDao = new DroneDao();
    private final MissionDao missionDao = new MissionDao();

    public void add(Drone drone) {
        if (droneDao.existsByDroneNo(drone.getDroneNo())) {
            throw new IllegalArgumentException("无人机编号已存在：" + drone.getDroneNo());
        }
        if (drone.getPayloadKg() <= 0) {
            throw new IllegalArgumentException("载重必须大于 0");
        }
        if (drone.getEnduranceMin() <= 0) {
            throw new IllegalArgumentException("续航必须大于 0 分钟");
        }
        if (drone.getStatus() == null) {
            drone.setStatus(DeviceStatus.AVAILABLE);
        }
        droneDao.insert(drone);
    }

    public void update(Drone drone) {
        if (droneDao.findByDroneNo(drone.getDroneNo()) == null) {
            throw new IllegalArgumentException("无人机不存在：" + drone.getDroneNo());
        }
        if (drone.getPayloadKg() <= 0) {
            throw new IllegalArgumentException("载重必须大于 0");
        }
        if (drone.getEnduranceMin() <= 0) {
            throw new IllegalArgumentException("续航必须大于 0 分钟");
        }
        droneDao.update(drone);
    }

    public void delete(String droneNo) {
        if (droneDao.findByDroneNo(droneNo) == null) {
            throw new IllegalArgumentException("无人机不存在：" + droneNo);
        }
        if (missionDao.existsByDrone(droneNo)) {
            throw new IllegalStateException("该无人机存在关联飞行任务，不能删除");
        }
        droneDao.delete(droneNo);
    }

    /**
     * 修改设备状态（启用 / 维修中 / 停用）：
     * 存在已指派或执行中任务时，不允许改为不可指派状态
     */
    public void changeStatus(String droneNo, DeviceStatus status) {
        Drone drone = droneDao.findByDroneNo(droneNo);
        if (drone == null) {
            throw new IllegalArgumentException("无人机不存在：" + droneNo);
        }
        if (status != DeviceStatus.AVAILABLE && !missionDao.findActiveByDrone(droneNo).isEmpty()) {
            throw new IllegalStateException("该无人机存在已指派/执行中的任务，不能改为“" + status.getLabel() + "”");
        }
        droneDao.updateStatus(droneNo, status);
    }

    public Drone find(String droneNo) {
        Drone drone = droneDao.findByDroneNo(droneNo);
        if (drone == null) {
            throw new IllegalArgumentException("无人机不存在：" + droneNo);
        }
        return drone;
    }

    public List<Drone> listAll() {
        return droneDao.findAll();
    }
}
