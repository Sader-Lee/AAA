package service;
import java.math.BigDecimal;
import java.util.List;
import dao.*;
import entity.*;

/**
 * 查询业务逻辑：处理各类数据查询的核心规则
 */
public class QueryService {
    // 依赖DAO接口
    private SeatDao seatDao;
    private CostRecordDao costRecordDao;
    private LoginRecordDao loginRecordDao;
    private UserDao userDao;

    // 构造注入DAO
    public QueryService(SeatDao seatDao, CostRecordDao costRecordDao,
                        LoginRecordDao loginRecordDao, UserDao userDao) {
        this.seatDao = seatDao;
        this.costRecordDao = costRecordDao;
        this.loginRecordDao = loginRecordDao;
        this.userDao = userDao;
    }

    /**
     * 查询所有空闲机位
     * @return 空闲机位列表（拼接成字符串）
     */
    public String queryFreeSeats() {
        List<Seat> freeSeats = seatDao.findFreeSeats();
        if (freeSeats.isEmpty()) {
            return "当前无空闲机位！";
        }
        StringBuilder sb = new StringBuilder("空闲机位列表：\n");
        for (Seat seat : freeSeats) {
            sb.append("机位编号：").append(seat.getSeatNum())
                    .append("，类型：").append(seat.getSeatType()).append("\n");
        }
        return sb.toString();
    }

    /**
     * 查询用户的消费记录
     * @param userId 用户ID
     * @return 消费记录（拼接成字符串）
     */
    public String queryUserCost(int userId) {
        // 校验用户是否存在
        User user = userDao.findById(userId);
        if (user == null) {
            return "错误：用户不存在！";
        }

        List<CostRecord> costRecords = costRecordDao.findByUserId(userId);
        if (costRecords.isEmpty()) {
            return "用户" + user.getUserName() + "暂无消费记录！";
        }

        StringBuilder sb = new StringBuilder("用户" + user.getUserName() + "的消费记录：\n");
        for (CostRecord record : costRecords) {
            sb.append("消费金额：").append(record.getTotalCost())
                    .append("元，结算时间：").append(record.getPayTime())
                    .append("，状态：").append(record.getPayStatus()).append("\n");
        }
        return sb.toString();
    }

    /**
     * 查询今日总消费
     * @return 今日总消费金额
     */
    public String queryTodayTotalCost() {
        BigDecimal total = costRecordDao.sumTodayCost();
        if (total == null || total.compareTo(BigDecimal.ZERO) == 0) {
            return "今日暂无消费记录！";
        }
        return "今日总消费金额：" + total + "元";
    }
}