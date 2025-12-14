package dao;

import entity.Seat;
import java.util.List;

public interface SeatDao {
    // 已有方法（保留）
    boolean isSeatAvailable(int seatId); // 检查座位是否可用（空闲且正常）
    boolean occupySeat(int seatId); // 标记座位为占用
    boolean releaseSeat(int seatId); // 标记座位为空闲
    List<Seat> findFreeSeats(); // 查询所有空闲座位（之前补充的）

    // 新增：查询所有座位（解决findAllSeats()找不到的错误）
    List<Seat> findAllSeats();

    // 新增：查询故障座位（如果SeatService用到）
    List<Seat> findFaultSeats();

    // 新增：更新座位状态（如故障报修、修复）
    boolean updateSeatStatus(int seatId, int seatStatus, int faultStatus);
    int findSeatIdByNum(String seatNum);
}