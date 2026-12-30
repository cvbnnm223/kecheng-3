package uav.service;

import uav.dao.DroneDao;
import uav.dao.FlightLogDao;
import uav.dao.MissionDao;
import uav.dao.PilotDao;
import uav.entity.Drone;
import uav.entity.Mission;
import uav.entity.Pilot;
import uav.entity.enums.MissionStatus;
import uav.entity.enums.Role;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

/**
 * 业务层：飞行任务管理（创建、指派、取消、开始、结束、关闭）
 * <p>核心业务规则：
 * 1. 同一架无人机在同一时段不可被重复指派两个任务；
 * 2. 状态为“维修中”或“停用”的无人机不可指派；
 * 3. 任务结束必须登记飞行记录才能关闭任务。</p>
 */
public class MissionService {
    private final MissionDao missionDao = new MissionDao();
    private final DroneDao droneDao = new DroneDao();
    private final PilotDao pilotDao = new PilotDao();
    private final FlightLogDao flightLogDao = new FlightLogDao();

    /**
     * 创建任务：droneNo / pilotNo 同时传入时立即指派；
     * 都不传时创建为“待指派”任务，之后可再调用 assign 指派
     */
    public Mission create(String name, String area, LocalDateTime start, LocalDateTime end,
                          String droneNo, String pilotNo) {
        validateTime(start, end);

        Mission mission = new Mission();
        mission.setMissionNo(nextNo("M"));
        mission.setName(name);
        mission.setArea(area);
        mission.setStartTime(start);
        mission.setEndTime(end);
        mission.setStatus(MissionStatus.PENDING);

        boolean hasDrone = droneNo != null && !droneNo.trim().isEmpty();
        boolean hasPilot = pilotNo != null && !pilotNo.trim().isEmpty();
        if (hasDrone || hasPilot) {
            if (!hasDrone || !hasPilot) {
                throw new IllegalArgumentException("无人机与飞手必须同时指定");
            }
            validateAssignTarget(mission, droneNo, pilotNo);
            mission.setDroneNo(droneNo);
            mission.setPilotNo(pilotNo);
            mission.setStatus(MissionStatus.ASSIGNED);
        }

        missionDao.insert(mission);
        return mission;
    }

    /**
     * 指派任务：仅“待指派”任务可指派，并校验设备状态与时间冲突
     */
    public void assign(String missionNo, String droneNo, String pilotNo) {
        Mission mission = getMission(missionNo);
        if (mission.getStatus() != MissionStatus.PENDING) {
            throw new IllegalStateException("只有“待指派”的任务才能指派，当前状态：" + mission.getStatus().getLabel());
        }
        validateAssignTarget(mission, droneNo, pilotNo);
        mission.setDroneNo(droneNo);
        mission.setPilotNo(pilotNo);
        mission.setStatus(MissionStatus.ASSIGNED);
        missionDao.update(mission);
    }

    public void cancel(String missionNo) {
        Mission mission = getMission(missionNo);
        if (mission.getStatus() != MissionStatus.PENDING && mission.getStatus() != MissionStatus.ASSIGNED) {
            throw new IllegalStateException("只有待指派或已指派的任务可以取消，当前状态：" + mission.getStatus().getLabel());
        }
        missionDao.updateStatus(missionNo, MissionStatus.CANCELLED);
    }

    public void start(String missionNo) {
        Mission mission = getMission(missionNo);
        if (mission.getStatus() != MissionStatus.ASSIGNED) {
            throw new IllegalStateException("只有已指派的任务可以开始执行，当前状态：" + mission.getStatus().getLabel());
        }
        missionDao.updateStatus(missionNo, MissionStatus.IN_PROGRESS);
    }

    public void finish(String missionNo) {
        Mission mission = getMission(missionNo);
        if (mission.getStatus() != MissionStatus.ASSIGNED && mission.getStatus() != MissionStatus.IN_PROGRESS) {
            throw new IllegalStateException("只有已指派或执行中的任务可以结束，当前状态：" + mission.getStatus().getLabel());
        }
        missionDao.updateStatus(missionNo, MissionStatus.FINISHED);
    }

    /**
     * 关闭任务：任务必须已结束，且已登记过飞行记录
     */
    public void close(String missionNo) {
        Mission mission = getMission(missionNo);
        if (mission.getStatus() != MissionStatus.FINISHED) {
            throw new IllegalStateException("只有已结束的任务才能关闭，当前状态：" + mission.getStatus().getLabel());
        }
        if (flightLogDao.findByMission(missionNo).isEmpty()) {
            throw new IllegalStateException("任务结束必须登记飞行记录才能关闭任务");
        }
        missionDao.updateStatus(missionNo, MissionStatus.CLOSED);
    }

    /**
     * 时间冲突检测：查询同机“已指派 / 执行中”任务，用 Comparator 按开始时间排序后逐一比较，
     * 若新区间与任一活动任务的区间重叠则返回该任务
     */
    public Mission findConflict(String droneNo, LocalDateTime start, LocalDateTime end, String excludeMissionNo) {
        List<Mission> active = missionDao.findActiveByDrone(droneNo);
        active.sort(Comparator.comparing(Mission::getStartTime));
        for (Mission mission : active) {
            if (excludeMissionNo != null && excludeMissionNo.equals(mission.getMissionNo())) {
                continue;
            }
            // 区间重叠判定：newStart < oldEnd 且 newEnd > oldStart
            if (start.isBefore(mission.getEndTime()) && end.isAfter(mission.getStartTime())) {
                return mission;
            }
        }
        return null;
    }

    public List<Mission> listAll() {
        return missionDao.findAll();
    }

    public List<Mission> listByPilot(String pilotNo) {
        return missionDao.findByPilot(pilotNo);
    }

    public Mission find(String missionNo) {
        return getMission(missionNo);
    }

    // ---------- 内部校验 ----------

    private void validateTime(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("开始时间与结束时间不能为空");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("结束时间必须晚于开始时间");
        }
    }

    private void validateAssignTarget(Mission mission, String droneNo, String pilotNo) {
        Drone drone = droneDao.findByDroneNo(droneNo);
        if (drone == null) {
            throw new IllegalArgumentException("无人机不存在：" + droneNo);
        }
        if (!drone.getStatus().canAssign()) {
            throw new IllegalStateException("无人机状态为“" + drone.getStatus().getLabel() + "”，不可指派");
        }
        Pilot pilot = pilotDao.findByPilotNo(pilotNo);
        if (pilot == null) {
            throw new IllegalArgumentException("飞手不存在：" + pilotNo);
        }
        if (pilot.getRole() != Role.PILOT) {
            throw new IllegalArgumentException("该账号不是飞手，不能执行任务");
        }
        Mission conflict = findConflict(droneNo, mission.getStartTime(), mission.getEndTime(), mission.getMissionNo());
        if (conflict != null) {
            throw new IllegalStateException("无人机在该时段已被任务占用：" + conflict.getMissionNo()
                    + "（" + conflict.getName() + "）");
        }
    }

    private Mission getMission(String missionNo) {
        Mission mission = missionDao.findByMissionNo(missionNo);
        if (mission == null) {
            throw new IllegalArgumentException("任务不存在：" + missionNo);
        }
        return mission;
    }

    private String nextNo(String prefix) {
        return prefix + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
    }
}
