package dao;

import entity.CostRecord;
import util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CostRecordDaoImpl implements CostRecordDao {

    @Override
    public boolean addCostRecord(CostRecord record) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO cost_record (record_id, total_cost, pay_time, pay_status) VALUES (?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, record.getRecordId());
            ps.setBigDecimal(2, record.getTotalCost());
            ps.setTimestamp(3, new java.sql.Timestamp(record.getPayTime().getTime()));
            ps.setString(4, record.getPayStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeConnection(conn);
            try {
                if (ps != null) ps.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public List<CostRecord> findByUserId(int userId) {
        List<CostRecord> records = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            // 关联查询：通过login_record关联用户ID
            String sql = "SELECT c.* FROM cost_record c " +
                    "JOIN login_record l ON c.record_id = l.record_id " +
                    "WHERE l.user_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                CostRecord record = new CostRecord();
                record.setCostId(rs.getInt("cost_id"));
                record.setRecordId(rs.getInt("record_id"));
                record.setTotalCost(rs.getBigDecimal("total_cost"));
                record.setPayTime(rs.getTimestamp("pay_time"));
                record.setPayStatus(rs.getString("pay_status"));
                records.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeConnection(conn);
            try {
                if (ps != null) ps.close();
                if (rs != null) rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return records;
    }

    @Override
    public List<CostRecord> findAllRecords() {
        List<CostRecord> records = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM cost_record";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                CostRecord record = new CostRecord();
                record.setCostId(rs.getInt("cost_id"));
                record.setRecordId(rs.getInt("record_id"));
                record.setTotalCost(rs.getBigDecimal("total_cost"));
                record.setPayTime(rs.getTimestamp("pay_time"));
                record.setPayStatus(rs.getString("pay_status"));
                records.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeConnection(conn);
            try {
                if (ps != null) ps.close();
                if (rs != null) rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return records;
    }

    @Override
    public BigDecimal sumTodayCost() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            // 查询今日（按日期）的总消费
            String sql = "SELECT SUM(total_cost) AS total FROM cost_record " +
                    "WHERE DATE(pay_time) = CURDATE()";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal("total");
                return total != null ? total : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeConnection(conn);
            try {
                if (ps != null) ps.close();
                if (rs != null) rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return BigDecimal.ZERO;
    }
}