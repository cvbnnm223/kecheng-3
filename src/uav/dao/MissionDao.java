package uav.dao;

import uav.entity.Mission;
import uav.entity.enums.MissionStatus;
import uav.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据访问层：mission 表
 */
public class MissionDao {

    public void insert(Mission mission) {
        String sql = "INSERT INTO mission (mission_no, name, area, start_time, end_time, drone_no, pilot_no, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mission.getMissionNo());
            ps.setString(2, mission.getName());
            ps.setString(3, mission.getArea());
            ps.setTimestamp(4, Timestamp.valueOf(mission.getStartTime()));
            ps.setTimestamp(5, Timestamp.valueOf(mission.getEndTime()));
            if (mission.getDroneNo() == null) {
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setString(6, mission.getDroneNo());
            }
            if (mission.getPilotNo() == null) {
                ps.setNull(7, Types.VARCHAR);
            } else {
                ps.setString(7, mission.getPilotNo());
            }
            ps.setString(8, mission.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("保存飞行任务失败：" + e.getMessage(), e);
        }
    }

    public void update(Mission mission) {
        String sql = "UPDATE mission SET drone_no = ?, pilot_no = ?, status = ? WHERE mission_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mission.getDroneNo());
            ps.setString(2, mission.getPilotNo());
            ps.setString(3, mission.getStatus().name());
            ps.setString(4, mission.getMissionNo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新飞行任务失败：" + e.getMessage(), e);
        }
    }

    public void updateStatus(String missionNo, MissionStatus status) {
        String sql = "UPDATE mission SET status = ? WHERE mission_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, missionNo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新任务状态失败：" + e.getMessage(), e);
        }
    }

    public Mission findByMissionNo(String missionNo) {
        String sql = "SELECT * FROM mission WHERE mission_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, missionNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询飞行任务失败：" + e.getMessage(), e);
        }
    }

    public List<Mission> findAll() {
        return queryList("SELECT * FROM mission ORDER BY start_time DESC");
    }

    public List<Mission> findByPilot(String pilotNo) {
        String sql = "SELECT * FROM mission WHERE pilot_no = ? ORDER BY start_time DESC";
        List<Mission> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pilotNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询飞手任务失败：" + e.getMessage(), e);
        }
        return list;
    }

    public List<Mission> findByDrone(String droneNo) {
        String sql = "SELECT * FROM mission WHERE drone_no = ? ORDER BY start_time DESC";
        List<Mission> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, droneNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询无人机任务失败：" + e.getMessage(), e);
        }
        return list;
    }

    /**
     * 查询某架无人机“已指派 / 执行中”的任务（用于时间冲突检测），按开始时间升序
     */
    public List<Mission> findActiveByDrone(String droneNo) {
        String sql = "SELECT * FROM mission WHERE drone_no = ? AND status IN ('ASSIGNED', 'IN_PROGRESS') "
                + "ORDER BY start_time";
        List<Mission> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, droneNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询无人机活动任务失败：" + e.getMessage(), e);
        }
        return list;
    }

    /**
     * 按任务状态统计数量，key 为枚举名称
     */
    public Map<String, Integer> countByStatus() {
        String sql = "SELECT status, COUNT(*) AS cnt FROM mission GROUP BY status";
        Map<String, Integer> result = new LinkedHashMap<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString("status"), rs.getInt("cnt"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("统计任务状态失败：" + e.getMessage(), e);
        }
        return result;
    }

    public boolean existsByDrone(String droneNo) {
        return exists("SELECT 1 FROM mission WHERE drone_no = ?", droneNo);
    }

    public boolean existsByPilot(String pilotNo) {
        return exists("SELECT 1 FROM mission WHERE pilot_no = ?", pilotNo);
    }

    private boolean exists(String sql, String value) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("校验任务关联失败：" + e.getMessage(), e);
        }
    }

    private List<Mission> queryList(String sql) {
        List<Mission> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询任务列表失败：" + e.getMessage(), e);
        }
        return list;
    }

    private Mission map(ResultSet rs) throws SQLException {
        Mission mission = new Mission();
        mission.setMissionNo(rs.getString("mission_no"));
        mission.setName(rs.getString("name"));
        mission.setArea(rs.getString("area"));
        mission.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
        mission.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
        mission.setDroneNo(rs.getString("drone_no"));
        mission.setPilotNo(rs.getString("pilot_no"));
        mission.setStatus(MissionStatus.valueOf(rs.getString("status")));
        return mission;
    }
}
