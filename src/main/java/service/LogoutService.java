package service;

import dao.CostRecordDao;
import dao.CostRecordDaoImpl;
import dao.LoginRecordDao;
import dao.LoginRecordDaoImpl;
import dao.SeatDao;
import dao.SeatDaoImpl;
import dao.UserDao;
import dao.UserDaoImpl;
import entity.CostRecord;
import entity.LoginRecord;
import entity.User;
import util.DBUtil; // 新增：导入数据库连接工具类
import java.math.BigDecimal;
import java.sql.Connection; // 新增：事务控制需要
import java.sql.SQLException; // 新增：处理SQL异常
import java.util.Date;

public class LogoutService {
    // 内部初始化DAO对象
    private LoginRecordDao loginDao = new LoginRecordDaoImpl();
    private CostRecordDao costDao = new CostRecordDaoImpl();
    private UserDao userDao = new UserDaoImpl();
    private SeatDao seatDao = new SeatDaoImpl(); // 新增：初始化座位DAO（核心）

    // 无参构造器
    public LogoutService() {
    }

    /**
     * 用户下机处理逻辑（新增事务控制+释放座位）
     * @param userId 用户ID
     * @param recordId 上机记录ID
     * @return 下机结果信息
     */
    public String logout(int userId, int recordId) {
        Connection conn = null; // 新增：事务连接
        try {
            // 1. 开启事务（关闭自动提交）
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false); // 核心：所有操作在同一事务中

            // 2. 查询上机记录
            LoginRecord loginRecord = loginDao.findById(recordId);
            if (loginRecord == null) {
                return "上机记录不存在，无法下机";
            }

            // 3. 校验记录归属（避免替他人下机）
            if (loginRecord.getUserId() != userId) {
                return "该上机记录不属于当前用户，无法下机";
            }

            // 4. 计算消费时长（分钟）
            Date loginTime = loginRecord.getLoginTime();
            Date logoutTime = new Date(); // 当前时间作为下机时间
            long durationMillis = logoutTime.getTime() - loginTime.getTime();
            long durationMinutes = durationMillis / (1000 * 60);
            durationMinutes = Math.max(durationMinutes, 1); // 不足1分钟按1分钟计算

            // 5. 计算消费金额（假设费率0.1元/分钟，可后续对接rate表）
            BigDecimal totalCost = BigDecimal.valueOf(durationMinutes)
                    .multiply(BigDecimal.valueOf(0.1));

            // 6. 查询用户信息及余额
            User user = userDao.findById(userId);
            if (user == null) {
                return "用户不存在";
            }
            BigDecimal balance = BigDecimal.valueOf(user.getBalance());

            // 7. 检查余额是否充足
            if (balance.compareTo(totalCost) < 0) {
                return String.format("余额不足！当前余额: %.2f元，需支付: %.2f元",
                        balance.doubleValue(), totalCost.doubleValue());
            }

            // 8. 更新用户余额（扣减消费金额）
            BigDecimal newBalance = balance.subtract(totalCost);
            boolean updateSuccess = userDao.updateBalance(userId, newBalance.doubleValue());
            if (!updateSuccess) {
                conn.rollback(); // 事务回滚
                return "余额更新失败，下机异常";
            }

            // 9. 更新上机记录的下机时间和结束状态
            loginRecord.setLogoutTime(logoutTime);
            loginRecord.setIsEnd(1); // 标记为已结束
            loginDao.updateLoginRecord(loginRecord);

            // 10. 释放座位（核心修改：将座位状态改回空闲）
            int seatId = loginRecord.getSeatId(); // 获取该记录对应的座位ID
            boolean releaseSuccess = seatDao.releaseSeat(seatId); // 调用释放座位方法
            if (!releaseSuccess) {
                conn.rollback(); // 事务回滚
                return "座位释放失败，下机异常";
            }

            // 11. 生成消费记录
            CostRecord costRecord = new CostRecord();
            costRecord.setRecordId(recordId); // 关联上机记录
            costRecord.setTotalCost(totalCost); // 消费金额
            costRecord.setPayTime(new Date()); // 支付时间
            costRecord.setPayStatus("已支付"); // 支付状态
            costDao.addCostRecord(costRecord);

            // 12. 事务提交（所有操作成功才提交）
            conn.commit();

            // 13. 返回下机成功信息
            return String.format("下机成功！消费时长: %d分钟，消费金额: %.2f元，剩余余额: %.2f元",
                    durationMinutes, totalCost.doubleValue(), newBalance.doubleValue());

        } catch (SQLException e) {
            // 事务回滚：任意操作失败则回滚所有修改
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return "下机失败：" + e.getMessage();
        } finally {
            // 关闭数据库连接
            if (conn != null) {
                DBUtil.closeConnection(conn);
            }
        }
    }
}