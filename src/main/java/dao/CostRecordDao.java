package dao;

import entity.CostRecord;

import java.math.BigDecimal;
import java.util.List;

// 消费记录数据访问接口（消费记录查询功能）
public interface CostRecordDao {
    // 原有方法
    boolean addCostRecord(CostRecord record);
    // 新增查询方法
    List<CostRecord> findByUserId(int userId); // 按用户查消费记录
    List<CostRecord> findAllRecords();
    BigDecimal sumTodayCost();// 管理员查所有记录
}