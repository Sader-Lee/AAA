package service;

import dao.CostRecordDao;
import dao.CostRecordDaoImpl;
import dao.LoginRecordDao;
import dao.LoginRecordDaoImpl;
import dao.UserDao;
import dao.UserDaoImpl;
import entity.CostRecord;
import entity.LoginRecord;
import entity.User;
import java.math.BigDecimal;
import java.util.Date;

public class LogoutService {
    // 内部初始化DAO对象（无需外部传入，避免构造器参数问题）
    private LoginRecordDao loginDao = new LoginRecordDaoImpl();
    private CostRecordDao costDao = new CostRecordDaoImpl();
    private UserDao userDao = new UserDaoImpl();

    // 无参构造器（默认存在，显式写出更清晰）
    public LogoutService() {
    }

    /**
     * 用户下机处理逻辑
     * @param userId 用户ID
     * @param recordId 上机记录ID
     * @return 下机结果信息
     */
    public String logout(int userId, int recordId) {
        // 1. 查询上机记录
        LoginRecord loginRecord = loginDao.findById(recordId);
        if (loginRecord == null) {
            return "上机记录不存在，无法下机";
        }

        // 2. 计算消费时长（分钟）
        Date loginTime = loginRecord.getLoginTime();
        Date logoutTime = new Date(); // 当前时间作为下机时间
        long durationMillis = logoutTime.getTime() - loginTime.getTime();
        long durationMinutes = durationMillis / (1000 * 60);
        durationMinutes = Math.max(durationMinutes, 1); // 不足1分钟按1分钟计算

        // 3. 计算消费金额（假设费率0.1元/分钟）
        BigDecimal totalCost = BigDecimal.valueOf(durationMinutes)
                .multiply(BigDecimal.valueOf(0.1));

        // 4. 查询用户信息及余额
        User user = userDao.findById(userId);
        if (user == null) {
            return "用户不存在";
        }
        BigDecimal balance = BigDecimal.valueOf(user.getBalance()); // 假设User的balance是double类型

        // 5. 检查余额是否充足
        if (balance.compareTo(totalCost) < 0) {
            return String.format("余额不足！当前余额: %.2f元，需支付: %.2f元",
                    balance.doubleValue(), totalCost.doubleValue());
        }

        // 6. 更新用户余额
        BigDecimal newBalance = balance.subtract(totalCost);
        boolean updateSuccess = userDao.updateBalance(userId, newBalance.doubleValue());
        if (!updateSuccess) {
            return "余额更新失败，下机异常";
        }

        // 7. 更新上机记录的下机时间
        loginRecord.setLogoutTime(logoutTime);
        loginDao.updateLoginRecord(loginRecord);

        // 8. 生成消费记录
        CostRecord costRecord = new CostRecord();
        costRecord.setRecordId(recordId); // 关联上机记录
        costRecord.setTotalCost(totalCost); // 消费金额
        costRecord.setPayTime(new Date()); // 支付时间
        costRecord.setPayStatus("已支付"); // 支付状态
        costDao.addCostRecord(costRecord);

        // 9. 返回下机成功信息
        return String.format("下机成功！消费时长: %d分钟，消费金额: %.2f元，剩余余额: %.2f元",
                durationMinutes, totalCost.doubleValue(), newBalance.doubleValue());
    }
}