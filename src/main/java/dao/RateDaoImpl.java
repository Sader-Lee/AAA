package dao;

import entity.Rate;
import util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;

public class RateDaoImpl implements RateDao {

    @Override
    public Rate findBySeatType(String seatType) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM rate WHERE seat_type = ? ORDER BY update_time DESC LIMIT 1";
            ps = conn.prepareStatement(sql);
            ps.setString(1, seatType);
            rs = ps.executeQuery();
            if (rs.next()) {
                Rate rate = new Rate();
                rate.setRateId(rs.getInt("rate_id"));
                rate.setSeatType(rs.getString("seat_type"));
                rate.setHourlyRate(rs.getBigDecimal("hourly_rate"));
                rate.setUpdateTime(rs.getTimestamp("update_time"));
                return rate;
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
        // 若未查询到，返回默认费率
        Rate defaultRate = new Rate();
        defaultRate.setSeatType(seatType);
        defaultRate.setHourlyRate(new BigDecimal("6.00"));
        return defaultRate;
    }
}