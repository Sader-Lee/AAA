package dao;

import entity.LoginRecord;
import java.util.ArrayList;
import java.util.List;

// 上机记录DAO实现类
public class LoginRecordDaoImpl implements LoginRecordDao {
    // 模拟数据库：存储上机记录
    private static List<LoginRecord> loginRecords = new ArrayList<>();
    private static int nextId = 1; // 自增ID

    // 新增上机记录
    @Override
    public boolean addLoginRecord(LoginRecord record) {
        record.setRecordId(nextId++);
        loginRecords.add(record);
        return true;
    }

    // 按ID查询上机记录（实现接口方法）
    @Override
    public LoginRecord findById(int recordId) {
        for (LoginRecord record : loginRecords) {
            if (record.getRecordId() == recordId) {
                return record; // 找到返回记录
            }
        }
        return null; // 未找到返回null
    }

    // 更新上机记录（实现接口方法）
    @Override
    public boolean updateLoginRecord(LoginRecord record) {
        for (int i = 0; i < loginRecords.size(); i++) {
            if (loginRecords.get(i).getRecordId() == record.getRecordId()) {
                loginRecords.set(i, record); // 替换旧记录
                return true;
            }
        }
        return false; // 未找到记录，更新失败
    }

    // 按用户ID查询上机记录
    @Override
    public List<LoginRecord> findByUserId(int userId) {
        List<LoginRecord> userRecords = new ArrayList<>();
        for (LoginRecord record : loginRecords) {
            if (record.getUserId() == userId) {
                userRecords.add(record);
            }
        }
        return userRecords;
    }

    // 查询所有上机记录
    @Override
    public List<LoginRecord> findAll() {
        return new ArrayList<>(loginRecords);
    }
}