package dao;

import entity.LoginRecord;
import java.util.List;

// 上机记录数据访问接口（补充findById和update方法）
public interface LoginRecordDao {
    // 新增上机记录
    boolean addLoginRecord(LoginRecord record);

    // 按ID查询上机记录（新增：解决“找不到findById”错误）
    LoginRecord findById(int recordId);

    // 更新上机记录（如下机时间）（新增：解决“找不到updateLoginRecord”错误）
    boolean updateLoginRecord(LoginRecord record);

    // 按用户ID查询上机记录
    List<LoginRecord> findByUserId(int userId);

    // 查询所有上机记录
    List<LoginRecord> findAll();
}