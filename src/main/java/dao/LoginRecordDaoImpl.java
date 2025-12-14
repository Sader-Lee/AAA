package dao;

import entity.LoginRecord;
import util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LoginRecordDaoImpl implements LoginRecordDao {

    @Override
    public boolean addLoginRecord(LoginRecord record) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null; // 新增：接收自增主键
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO login_record (user_id, seat_id, login_time, is_end) VALUES (?, ?, ?, ?)";
            // 修复1：添加RETURN_GENERATED_KEYS，要求返回自增主键
            ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            ps.setInt(1, record.getUserId());
            ps.setInt(2, record.getSeatId());
            ps.setTimestamp(3, new java.sql.Timestamp(record.getLoginTime().getTime()));
            ps.setInt(4, record.getIsEnd());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                // 修复2：获取自增主键并赋值给record
                rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    record.setRecordId(rs.getInt(1)); // 数据库生成的record_id
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            // 修复3：调用统一关闭方法（替换原有零散关闭代码）
            closeResources(rs, ps, conn);
        }
    }

    @Override
    public LoginRecord findById(int recordId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM login_record WHERE record_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, recordId);
            rs = ps.executeQuery();
            if (rs.next()) {
                LoginRecord record = new LoginRecord();
                record.setRecordId(rs.getInt("record_id"));
                record.setUserId(rs.getInt("user_id"));
                record.setSeatId(rs.getInt("seat_id"));
                record.setLoginTime(rs.getTimestamp("login_time"));
                record.setLogoutTime(rs.getTimestamp("logout_time"));
                record.setIsEnd(rs.getInt("is_end"));
                return record;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            // 修复：调用统一关闭方法
            closeResources(rs, ps, conn);
        }
        return null;
    }

    @Override
    public boolean updateLoginRecord(LoginRecord record) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE login_record SET logout_time = ?, is_end = ? WHERE record_id = ?";
            ps = conn.prepareStatement(sql);
            // 修复：处理logout_time为null的情况，避免空指针
            if (record.getLogoutTime() != null) {
                ps.setTimestamp(1, new java.sql.Timestamp(record.getLogoutTime().getTime()));
            } else {
                ps.setNull(1, java.sql.Types.TIMESTAMP); // 数据库中设为null
            }
            ps.setInt(2, record.getIsEnd());
            ps.setInt(3, record.getRecordId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            // 修复：调用统一关闭方法
            closeResources(null, ps, conn);
        }
    }

    @Override
    public List<LoginRecord> findByUserId(int userId) {
        List<LoginRecord> records = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM login_record WHERE user_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                LoginRecord record = new LoginRecord();
                record.setRecordId(rs.getInt("record_id"));
                record.setUserId(rs.getInt("user_id"));
                record.setSeatId(rs.getInt("seat_id"));
                record.setLoginTime(rs.getTimestamp("login_time"));
                record.setLogoutTime(rs.getTimestamp("logout_time"));
                record.setIsEnd(rs.getInt("is_end"));
                records.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            // 修复：调用统一关闭方法
            closeResources(rs, ps, conn);
        }
        return records;
    }

    @Override
    public List<LoginRecord> findAll() {
        List<LoginRecord> records = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM login_record";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                LoginRecord record = new LoginRecord();
                record.setRecordId(rs.getInt("record_id"));
                record.setUserId(rs.getInt("user_id"));
                record.setSeatId(rs.getInt("seat_id"));
                record.setLoginTime(rs.getTimestamp("login_time"));
                record.setLogoutTime(rs.getTimestamp("logout_time"));
                record.setIsEnd(rs.getInt("is_end"));
                records.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            // 修复：调用统一关闭方法
            closeResources(rs, ps, conn);
        }
        return records;
    }

    // 新增：统一资源关闭工具方法（按规范顺序）
    private void closeResources(ResultSet rs, PreparedStatement ps, Connection conn) {
        // 第一步：关闭ResultSet
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        // 第二步：关闭PreparedStatement
        if (ps != null) {
            try {
                ps.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        // 第三步：关闭Connection
        if (conn != null) {
            DBUtil.closeConnection(conn);
        }
    }
}