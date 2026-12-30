package uav.service;

import uav.dao.FlightLogDao;
import uav.dao.MissionDao;
import uav.entity.FlightLog;
import uav.entity.Mission;
import uav.entity.enums.MissionStatus;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 业务层：飞行记录管理
 */
public class FlightLogService {
    private final FlightLogDao flightLogDao = new FlightLogDao();
    private final MissionDao missionDao = new MissionDao();

    /**
     * 登记飞行记录：校验任务与起降时间，使用 LocalDateTime + Duration 计算飞行时长
     */
    public FlightLog add(String missionNo, LocalDateTime takeoff, LocalDateTime landing,
                         String route, String abnormal) {
        Mission mission = missionDao.findByMissionNo(missionNo);
        if (mission == null) {
            throw new IllegalArgumentException("任务不存在：" + missionNo);
        }
        if (mission.getStatus() == MissionStatus.CLOSED || mission.getStatus() == MissionStatus.CANCELLED) {
            throw new IllegalStateException("任务" + mission.getStatus().getLabel() + "，不能登记飞行记录");
        }
        if (takeoff == null || landing == null) {
            throw new IllegalArgumentException("起飞时间与降落时间不能为空");
        }
        if (!landing.isAfter(takeoff)) {
            throw new IllegalArgumentException("降落时间必须晚于起飞时间");
        }
        long minutes = Duration.between(takeoff, landing).toMinutes();
        if (minutes <= 0) {
            throw new IllegalArgumentException("飞行时长必须大于 0 分钟");
        }

        FlightLog log = new FlightLog();
        log.setLogNo("L" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")));
        log.setMissionNo(missionNo);
        log.setRoute(route);
        log.setTakeoffTime(takeoff);
        log.setLandingTime(landing);
        log.setDurationMinutes((int) minutes);
        log.setAbnormal(abnormal);
        flightLogDao.insert(log);
        return log;
    }

    public List<FlightLog> listByMission(String missionNo) {
        return flightLogDao.findByMission(missionNo);
    }

    public List<FlightLog> listByPilot(String pilotNo) {
        return flightLogDao.findByPilot(pilotNo);
    }

    public List<FlightLog> listAll() {
        return flightLogDao.findAll();
    }
}
