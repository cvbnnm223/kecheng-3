package uav.dao;

import uav.entity.Pilot;
import uav.entity.enums.Role;
import uav.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据访问层：pilot 表
 */
public class PilotDao {

    public void insert(Pilot pilot) {
        String sql = "INSERT INTO pilot (pilot_no, name, cert_no, phone, password, role) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pilot.getPilotNo());
            ps.setString(2, pilot.getName());
            ps.setString(3, pilot.getCertNo());
            ps.setString(4, pilot.getPhone());
            ps.setString(5, pilot.getPassword());
            ps.setString(6, pilot.getRole().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("保存人员信息失败：" + e.getMessage(), e);
        }
    }

    public Pilot findByPilotNo(String pilotNo) {
        String sql = "SELECT * FROM pilot WHERE pilot_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pilotNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询人员失败：" + e.getMessage(), e);
        }
    }

    public boolean existsByPilotNo(String pilotNo) {
        return exists("SELECT 1 FROM pilot WHERE pilot_no = ?", pilotNo);
    }

    public boolean existsByCertNo(String certNo) {
        return exists("SELECT 1 FROM pilot WHERE cert_no = ?", certNo);
    }

    public List<Pilot> findAll() {
        String sql = "SELECT * FROM pilot ORDER BY pilot_no";
        List<Pilot> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询人员列表失败：" + e.getMessage(), e);
        }
        return list;
    }

    public void delete(String pilotNo) {
        String sql = "DELETE FROM pilot WHERE pilot_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pilotNo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除人员失败：" + e.getMessage(), e);
        }
    }

    private boolean exists(String sql, String value) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("校验人员信息失败：" + e.getMessage(), e);
        }
    }

    private Pilot map(ResultSet rs) throws SQLException {
        Pilot pilot = new Pilot();
        pilot.setPilotNo(rs.getString("pilot_no"));
        pilot.setName(rs.getString("name"));
        pilot.setCertNo(rs.getString("cert_no"));
        pilot.setPhone(rs.getString("phone"));
        pilot.setPassword(rs.getString("password"));
        pilot.setRole(Role.valueOf(rs.getString("role")));
        return pilot;
    }
}
