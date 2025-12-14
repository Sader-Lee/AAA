package dao;

import entity.Seat;
import util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SeatDaoImpl implements SeatDao {

    /**
     * 判断座位是否可用（空闲且无故障）
     */
    @Override
    public boolean isSeatAvailable(int seatId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            // 查询条件：座位ID匹配 + 状态为空闲(0) + 无故障(0)
            String sql = "SELECT * FROM seat WHERE seat_id = ? AND seat_status = 0 AND fault_status = 0";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, seatId);
            rs = ps.executeQuery();
            // 若查询到结果，说明座位可用
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            // 按顺序关闭资源
            closeResources(rs, ps, conn);
        }
    }

    /**
     * 占用座位（将状态改为1）
     */
    @Override
    public boolean occupySeat(int seatId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE seat SET seat_status = 1 WHERE seat_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, seatId);
            // 执行更新，返回是否成功（影响行数>0）
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(null, ps, conn);
        }
    }

    /**
     * 释放座位（将状态改为0）
     */
    @Override
    public boolean releaseSeat(int seatId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE seat SET seat_status = 0 WHERE seat_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, seatId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(null, ps, conn);
        }
    }

    /**
     * 查询所有空闲座位（状态0且无故障）
     */
    @Override
    public List<Seat> findFreeSeats() {
        List<Seat> freeSeats = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM seat WHERE seat_status = 0 AND fault_status = 0";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            // 封装查询结果为Seat对象
            while (rs.next()) {
                Seat seat = new Seat();
                seat.setSeatId(rs.getInt("seat_id"));
                seat.setSeatNum(rs.getString("seat_num"));
                seat.setSeatType(rs.getString("seat_type"));
                seat.setSeatStatus(rs.getInt("seat_status"));
                seat.setFaultStatus(rs.getInt("fault_status"));
                freeSeats.add(seat);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(rs, ps, conn);
        }
        return freeSeats;
    }

    /**
     * 查询所有座位（无论状态）
     */
    @Override
    public List<Seat> findAllSeats() {
        List<Seat> allSeats = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM seat"; // 无状态条件，查询所有座位
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Seat seat = new Seat();
                seat.setSeatId(rs.getInt("seat_id"));
                seat.setSeatNum(rs.getString("seat_num"));
                seat.setSeatType(rs.getString("seat_type"));
                seat.setSeatStatus(rs.getInt("seat_status"));
                seat.setFaultStatus(rs.getInt("fault_status"));
                allSeats.add(seat);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(rs, ps, conn);
        }
        return allSeats;
    }

    /**
     * 查询所有故障座位（fault_status=1）
     */
    @Override
    public List<Seat> findFaultSeats() {
        List<Seat> faultSeats = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM seat WHERE fault_status = 1"; // 只查故障座位
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Seat seat = new Seat();
                seat.setSeatId(rs.getInt("seat_id"));
                seat.setSeatNum(rs.getString("seat_num"));
                seat.setSeatType(rs.getString("seat_type"));
                seat.setSeatStatus(rs.getInt("seat_status"));
                seat.setFaultStatus(rs.getInt("fault_status"));
                faultSeats.add(seat);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(rs, ps, conn);
        }
        return faultSeats;
    }

    /**
     * 更新座位状态（包括占用状态和故障状态）
     */
    @Override
    public boolean updateSeatStatus(int seatId, int seatStatus, int faultStatus) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE seat SET seat_status = ?, fault_status = ? WHERE seat_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, seatStatus); // 更新占用状态（0/1）
            ps.setInt(2, faultStatus); // 更新故障状态（0/1）
            ps.setInt(3, seatId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(null, ps, conn);
        }
    }

    /**
     * 根据座位号查询座位ID（核心修复：解决之前映射错误问题）
     */
    @Override
    public int findSeatIdByNum(String seatNum) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT seat_id FROM seat WHERE seat_num = ?"; // 按座位号查ID
            ps = conn.prepareStatement(sql);
            ps.setString(1, seatNum); // 传入座位号（如"A01"）
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("seat_id"); // 查到返回对应ID
            }
            return -1; // 查不到返回-1（标识座位号不存在）
        } catch (SQLException e) {
            e.printStackTrace();
            return -1; // 异常时也返回-1
        } finally {
            closeResources(rs, ps, conn);
        }
    }

    /**
     * 工具方法：统一关闭资源（避免代码重复）
     */
    private void closeResources(ResultSet rs, PreparedStatement ps, Connection conn) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        if (ps != null) {
            try { ps.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        DBUtil.closeConnection(conn);
    }
}