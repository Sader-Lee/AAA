package service;

import dao.SeatDao;
import dao.SeatDaoImpl;
import entity.Seat;
import java.util.List;

// 类定义开始
public class SeatService {
    // 成员变量定义
    private SeatDao seatDao = new SeatDaoImpl();

    // 1. 查询所有座位
    public String getAllSeats() {
        List<Seat> allSeats = seatDao.findAllSeats();
        if (allSeats.isEmpty()) {
            return "暂无座位数据";
        }
        StringBuilder sb = new StringBuilder("=== 所有座位列表 ===\n");
        for (Seat seat : allSeats) {
            sb.append(seat).append("\n");
        }
        return sb.toString();
    }

    // 2. 查询空闲座位
    public String getFreeSeats() {
        List<Seat> freeSeats = seatDao.findFreeSeats();
        if (freeSeats.isEmpty()) {
            return "当前无空闲座位";
        }
        StringBuilder sb = new StringBuilder("=== 空闲座位列表 ===\n");
        for (Seat seat : freeSeats) {
            sb.append(seat).append("\n");
        }
        return sb.toString();
    }

    // 3. 查询故障座位
    public String getFaultSeats() {
        List<Seat> faultSeats = seatDao.findFaultSeats();
        if (faultSeats.isEmpty()) {
            return "暂无故障座位";
        }
        StringBuilder sb = new StringBuilder("=== 故障座位列表 ===\n");
        for (Seat seat : faultSeats) {
            sb.append(seat).append("\n");
        }
        return sb.toString();
    }

    // 4. 标记座位为故障
    public String reportFault(int seatId) {
        // 注意：原代码中这里的参数可能需要根据实际DAO方法调整
        boolean success = seatDao.updateSeatStatus(seatId, 0, 1); // 状态：空闲，故障
        return success ? "座位" + seatId + "已标记为故障" : "标记失败，座位不存在";
    }

    // 5. 修复故障座位（如果需要这个方法，确保放在类内部）
    public String repairFault(int seatId) {
        boolean success = seatDao.updateSeatStatus(seatId, 0, 0); // 状态：空闲，正常
        return success ? "座位" + seatId + "已修复" : "修复失败，座位不存在";
    }

} // 类定义结束（确保这个闭合括号存在且位置正确）