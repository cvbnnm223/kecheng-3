package uav.service;

import uav.dao.FlightLogDao;
import uav.dao.MissionDao;
import uav.entity.DurationStat;
import uav.entity.enums.MissionStatus;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 业务层：后台统计报表
 */
public class ReportService {
    private final MissionDao missionDao = new MissionDao();
    private final FlightLogDao flightLogDao = new FlightLogDao();

    /**
     * 任务统计：按任务状态汇总数量（所有状态都返回，无数据为 0）
     */
    public Map<MissionStatus, Integer> countMissionByStatus() {
        Map<MissionStatus, Integer> result = new LinkedHashMap<>();
        for (MissionStatus status : MissionStatus.values()) {
            result.put(status, 0);
        }
        Map<String, Integer> rows = missionDao.countByStatus();
        for (Map.Entry<String, Integer> entry : rows.entrySet()) {
            result.put(MissionStatus.valueOf(entry.getKey()), entry.getValue());
        }
        return result;
    }

    public List<DurationStat> durationByPilot() {
        return flightLogDao.durationByPilot();
    }

    public List<DurationStat> durationByDrone() {
        return flightLogDao.durationByDrone();
    }
}
