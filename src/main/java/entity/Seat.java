package entity;

public class Seat {
    private int seatId;
    private String seatNum;
    private String seatType;
    private int seatStatus; // 0-空闲 1-占用
    private int faultStatus; // 0-正常 1-故障

    // 1. 添加无参构造器（解决核心错误）
    public Seat() {}

    // 2. 保留带参构造器（用于初始化有参数的座位）
    public Seat(int seatId, String seatNum, String seatType) {
        this.seatId = seatId;
        this.seatNum = seatNum;
        this.seatType = seatType;
        // 可添加默认状态（空闲且正常）
        this.seatStatus = 0;
        this.faultStatus = 0;
    }

    // 3. Getter和Setter方法（保持不变）
    public int getSeatId() { return seatId; }
    public void setSeatId(int seatId) { this.seatId = seatId; }
    public String getSeatNum() { return seatNum; }
    public void setSeatNum(String seatNum) { this.seatNum = seatNum; }
    public String getSeatType() { return seatType; }
    public void setSeatType(String seatType) { this.seatType = seatType; }
    public int getSeatStatus() { return seatStatus; }
    public void setSeatStatus(int seatStatus) { this.seatStatus = seatStatus; }
    public int getFaultStatus() { return faultStatus; }
    public void setFaultStatus(int faultStatus) { this.faultStatus = faultStatus; }
    @Override
    public String toString() {
        return "座位ID：" + seatId
                + "，座位号：" + seatNum
                + "，类型：" + seatType
                + "（状态：" + (seatStatus == 0 ? "空闲" : "占用") + "）";
    }
}