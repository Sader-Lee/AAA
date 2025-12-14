package service;

import dao.LoginRecordDao;
import dao.LoginRecordDaoImpl;
import dao.UserDao;
import dao.UserDaoImpl;
import dao.SeatDao;
import dao.SeatDaoImpl; // 确保有这个实现类
import entity.LoginRecord;
import entity.User;
import java.util.Date;

public class LoginService {
    // 内部初始化所需的DAO（无需外部传入，解决构造器参数问题）
    private LoginRecordDao loginDao = new LoginRecordDaoImpl();
    private UserDao userDao = new UserDaoImpl();
    private SeatDao seatDao = new SeatDaoImpl(); // 新增SeatDao初始化

    // 无参构造器（与其他服务类保持一致）
    public LoginService() {
    }

    // 用户上机功能（逻辑不变）
    public String login(int userId, int seatId, Date loginTime) {
        // 检查用户是否存在
        User user = userDao.findById(userId);
        if (user == null) {
            return "用户不存在，无法上机";
        }

        // 检查座位是否可用（假设SeatDao有检查座位状态的方法）
        if (!seatDao.isSeatAvailable(seatId)) {
            return "座位" + seatId + "已被占用，请选择其他座位";
        }

        // 创建上机记录
        LoginRecord record = new LoginRecord();
        record.setUserId(userId);
        record.setSeatId(seatId);
        record.setLoginTime(loginTime);
        boolean success = loginDao.addLoginRecord(record);

        // 标记座位为已占用
        if (success) {
            seatDao.occupySeat(seatId);
        }

        return success ?
                "上机成功！记录ID：" + record.getRecordId() + "，座位号：" + seatId :
                "上机失败";
    }
}