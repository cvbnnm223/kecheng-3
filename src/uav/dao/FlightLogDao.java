package uav.dao;

import uav.entity.DurationStat;
import uav.entity.FlightLog;
import uav.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据访问层：flight_log 表
 */
public class FlightLogDao {

    public void insert(FlightLog log) {
        String sql = "INSERT INTO flight_log (log_no, mission_no, route, takeoff_time, landing_time, duration_min, abnormal) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, log.getLogNo());
            ps.setString(2, log.getMissionNo());
            ps.setString(3, log.getRoute());
            ps.setTimestamp(4, Timestamp.valueOf(log.getTakeoffTime()));
            ps.setTimestamp(5, Timestamp.valueOf(log.getLandingTime()));
            ps.setInt(6, log.getDurationMinutes());
            ps.setString(7, log.getAbnormal());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("保存飞行记录失败：" + e.getMessage(), e);
        }
    }

    public List<FlightLog> findByMission(String missionNo) {
        String sql = "SELECT * FROM flight_log WHERE mission_no = ? ORDER BY takeoff_time";
        List<FlightLog> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, missionNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询任务飞行记录失败：" + e.getMessage(), e);
        }
        return list;
    }

    public List<FlightLog> findAll() {
        String sql = "SELECT * FROM flight_log ORDER BY takeoff_time DESC";
        List<FlightLog> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询飞行记录失败：" + e.getMessage(), e);
        }
        return list;
    }

    public List<FlightLog> findByPilot(String pilotNo) {
        String sql = "SELECT fl.* FROM flight_log fl JOIN mission m ON fl.mission_no = m.mission_no "
                + "WHERE m.pilot_no = ? ORDER BY fl.takeoff_time DESC";
        List<FlightLog> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pilotNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询飞手飞行记录失败：" + e.getMessage(), e);
        }
        return list;
    }

    /**
     * 按飞手汇总飞行时长（分钟）
     */
    public List<DurationStat> durationByPilot() {
        String sql = "SELECT p.pilot_no, p.name, IFNULL(SUM(fl.duration_min), 0) AS total "
                + "FROM flight_log fl "
                + "JOIN mission m ON fl.mission_no = m.mission_no "
                + "JOIN pilot p ON m.pilot_no = p.pilot_no "
                + "GROUP BY p.pilot_no, p.name ORDER BY total DESC";
        return queryStats(sql);
    }

    /**
     * 按无人机汇总飞行时长（分钟）
     */
    public List<DurationStat> durationByDrone() {
        String sql = "SELECT d.drone_no, d.model, IFNULL(SUM(fl.duration_min), 0) AS total "
                + "FROM flight_log fl "
                + "JOIN mission m ON fl.mission_no = m.mission_no "
                + "JOIN drone d ON m.drone_no = d.drone_no "
                + "GROUP BY d.drone_no, d.model ORDER BY total DESC";
        return queryStats(sql);
    }

    private List<DurationStat> queryStats(String sql) {
        List<DurationStat> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new DurationStat(rs.getString(1) + " " + rs.getString(2), rs.getLong("total")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("统计飞行时长失败：" + e.getMessage(), e);
        }
        return list;
    }

    private FlightLog map(ResultSet rs) throws SQLException {
        FlightLog log = new FlightLog();
        log.setLogNo(rs.getString("log_no"));
        log.setMissionNo(rs.getString("mission_no"));
        log.setRoute(rs.getString("route"));
        log.setTakeoffTime(rs.getTimestamp("takeoff_time").toLocalDateTime());
        log.setLandingTime(rs.getTimestamp("landing_time").toLocalDateTime());
        log.setDurationMinutes(rs.getInt("duration_min"));
        log.setAbnormal(rs.getString("abnormal"));
        return log;
    }
}
