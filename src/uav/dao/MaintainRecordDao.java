package uav.dao;

import uav.entity.MaintainRecord;
import uav.entity.enums.MaintainType;
import uav.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据访问层：maintain_record 表
 */
public class MaintainRecordDao {

    public void insert(MaintainRecord record) {
        String sql = "INSERT INTO maintain_record (record_no, drone_no, type, maintain_date, cost, next_date) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, record.getRecordNo());
            ps.setString(2, record.getDroneNo());
            ps.setString(3, record.getType().name());
            ps.setDate(4, Date.valueOf(record.getMaintainDate()));
            ps.setDouble(5, record.getCost());
            if (record.getNextDate() == null) {
                ps.setNull(6, java.sql.Types.DATE);
            } else {
                ps.setDate(6, Date.valueOf(record.getNextDate()));
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("保存维护记录失败：" + e.getMessage(), e);
        }
    }

    public List<MaintainRecord> findByDrone(String droneNo) {
        String sql = "SELECT * FROM maintain_record WHERE drone_no = ? ORDER BY maintain_date DESC";
        List<MaintainRecord> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, droneNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询无人机维护记录失败：" + e.getMessage(), e);
        }
        return list;
    }

    public List<MaintainRecord> findAll() {
        String sql = "SELECT * FROM maintain_record ORDER BY maintain_date DESC";
        List<MaintainRecord> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询维护记录失败：" + e.getMessage(), e);
        }
        return list;
    }

    /**
     * 查询下次到期日不晚于 limit 的记录（到期提醒）
     */
    public List<MaintainRecord> findReminders(LocalDate limit) {
        String sql = "SELECT * FROM maintain_record WHERE next_date IS NOT NULL AND next_date <= ? "
                + "ORDER BY next_date ASC";
        List<MaintainRecord> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询到期提醒失败：" + e.getMessage(), e);
        }
        return list;
    }

    private MaintainRecord map(ResultSet rs) throws SQLException {
        MaintainRecord record = new MaintainRecord();
        record.setRecordNo(rs.getString("record_no"));
        record.setDroneNo(rs.getString("drone_no"));
        record.setType(MaintainType.valueOf(rs.getString("type")));
        record.setMaintainDate(rs.getDate("maintain_date").toLocalDate());
        record.setCost(rs.getDouble("cost"));
        Date next = rs.getDate("next_date");
        record.setNextDate(next == null ? null : next.toLocalDate());
        return record;
    }
}
