package dao;

import entity.Seat;
import java.util.ArrayList;
import java.util.List;

public class SeatDaoImpl implements SeatDao {
    // 内存模拟座位数据
    private static List<Seat> seats = new ArrayList<>();

    // 静态代码块：初始化测试座位数据
    static {
        seats.add(new Seat(1, "A01", "普通区"));
        seats.add(new Seat(2, "A02", "普通区"));
        seats.add(new Seat(3, "B01", "VIP区"));
        seats.add(new Seat(4, "B02", "VIP区"));
        Seat seat5 = new Seat();
        seat5.setSeatId(5);
        seat5.setSeatNum("C01");
        seat5.setSeatType("电竞区");
        seats.add(seat5);
    }

    // 实现接口中缺失的isSeatAvailable方法（核心修复）
    @Override
    public boolean isSeatAvailable(int seatId) {
        // 1. 查找对应的座位
        Seat seat = findSeatById(seatId);
        if (seat == null) {
            return false; // 座位不存在，视为不可用
        }
        // 2. 判断座位状态：seatStatus=0（空闲）且faultStatus=0（正常）
        return seat.getSeatStatus() == 0 && seat.getFaultStatus() == 0;
    }

    // 辅助方法：根据ID查找座位（内部使用）
    private Seat findSeatById(int seatId) {
        for (Seat seat : seats) {
            if (seat.getSeatId() == seatId) {
                return seat;
            }
        }
        return null;
    }

    // 其他已实现的方法（示例）
    @Override
    public List<Seat> findAllSeats() {
        return new ArrayList<>(seats);
    }

    @Override
    public List<Seat> findFreeSeats() {
        List<Seat> freeSeats = new ArrayList<>();
        for (Seat seat : seats) {
            if (seat.getSeatStatus() == 0 && seat.getFaultStatus() == 0) {
                freeSeats.add(seat);
            }
        }
        return freeSeats;
    }

    @Override
    public List<Seat> findFaultSeats() {
        List<Seat> faultSeats = new ArrayList<>();
        for (Seat seat : seats) {
            if (seat.getFaultStatus() == 1) {
                faultSeats.add(seat);
            }
        }
        return faultSeats;
    }

    @Override
    public boolean updateSeatStatus(int seatId, int seatStatus, int faultStatus) {
        Seat seat = findSeatById(seatId);
        if (seat == null) {
            return false;
        }
        seat.setSeatStatus(seatStatus);
        seat.setFaultStatus(faultStatus);
        return true;
    }

    @Override
    public boolean releaseSeat(int seatId) {
        return updateSeatStatus(seatId, 0, 0); // 0-空闲，0-正常
    }

    public boolean occupySeat(int seatId) {
        // 只有可用的座位才能被占用
        if (isSeatAvailable(seatId)) {
            return updateSeatStatus(seatId, 1, 0); // 1-占用，0-正常
        }
        return false;
    }
    @Override
    public int findSeatIdByNum(String seatNum) {
        for (Seat seat : seats) {
            // 匹配座位号（忽略大小写，增强容错性）
            if (seat.getSeatNum().equalsIgnoreCase(seatNum)) {
                return seat.getSeatId();
            }
        }
        return -1; // 座位号不存在时返回-1
    }


    // 如果接口中还有其他方法，需要在此处补充实现...
}