package uav.dao;

import uav.entity.Drone;
import uav.entity.enums.DeviceStatus;
import uav.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据访问层：drone 表
 */
public class DroneDao {

    public void insert(Drone drone) {
        String sql = "INSERT INTO drone (drone_no, model, payload_kg, endurance_min, status, department) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, drone.getDroneNo());
            ps.setString(2, drone.getModel());
            ps.setDouble(3, drone.getPayloadKg());
            ps.setInt(4, drone.getEnduranceMin());
            ps.setString(5, drone.getStatus().name());
            ps.setString(6, drone.getDepartment());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("保存无人机档案失败：" + e.getMessage(), e);
        }
    }

    public void update(Drone drone) {
        String sql = "UPDATE drone SET model = ?, payload_kg = ?, endurance_min = ?, department = ? WHERE drone_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, drone.getModel());
            ps.setDouble(2, drone.getPayloadKg());
            ps.setInt(3, drone.getEnduranceMin());
            ps.setString(4, drone.getDepartment());
            ps.setString(5, drone.getDroneNo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("修改无人机档案失败：" + e.getMessage(), e);
        }
    }

    public void updateStatus(String droneNo, DeviceStatus status) {
        String sql = "UPDATE drone SET status = ? WHERE drone_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, droneNo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("修改设备状态失败：" + e.getMessage(), e);
        }
    }

    public void delete(String droneNo) {
        String sql = "DELETE FROM drone WHERE drone_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, droneNo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除无人机档案失败：" + e.getMessage(), e);
        }
    }

    public Drone findByDroneNo(String droneNo) {
        String sql = "SELECT * FROM drone WHERE drone_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, droneNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询无人机失败：" + e.getMessage(), e);
        }
    }

    public boolean existsByDroneNo(String droneNo) {
        String sql = "SELECT 1 FROM drone WHERE drone_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, droneNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("校验无人机编号失败：" + e.getMessage(), e);
        }
    }

    public List<Drone> findAll() {
        String sql = "SELECT * FROM drone ORDER BY drone_no";
        List<Drone> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询无人机列表失败：" + e.getMessage(), e);
        }
        return list;
    }

    private Drone map(ResultSet rs) throws SQLException {
        Drone drone = new Drone();
        drone.setDroneNo(rs.getString("drone_no"));
        drone.setModel(rs.getString("model"));
        drone.setPayloadKg(rs.getDouble("payload_kg"));
        drone.setEnduranceMin(rs.getInt("endurance_min"));
        drone.setStatus(DeviceStatus.valueOf(rs.getString("status")));
        drone.setDepartment(rs.getString("department"));
        return drone;
    }
}
