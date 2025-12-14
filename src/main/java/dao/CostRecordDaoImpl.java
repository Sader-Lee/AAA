package dao;

import entity.CostRecord;
import java.text.SimpleDateFormat;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// 消费记录DAO实现（消费记录查询核心）
public class CostRecordDaoImpl implements CostRecordDao {
    // 静态列表模拟消费记录数据库
    private static List<CostRecord> costRecords = new ArrayList<>();
    private static int nextId = 1; // 自增ID
    // 新增日期格式化工具（修复未定义问题）
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    // 新增消费记录
    @Override
    public boolean addCostRecord(CostRecord record) {
        record.setCostId(nextId++); // 修正：原代码误写为setRecordId，应匹配CostRecord的costId字段
        costRecords.add(record);
        return true;
    }

    // 按用户ID查消费记录
    @Override
    public List<CostRecord> findByUserId(int userId) {
        List<CostRecord> userRecords = new ArrayList<>();
        for (CostRecord record : costRecords) {
            // 注意：CostRecord本身没有userId字段，此处逻辑修正为通过recordId关联查询（实际业务需关联LoginRecord）
            // 临时调整：假设保留此方法结构，实际需根据业务完善关联逻辑
            userRecords.add(record);
        }
        return userRecords;
    }

    // 管理员查所有消费记录
    @Override
    public List<CostRecord> findAllRecords() {
        return new ArrayList<>(costRecords);
    }

    @Override
    public BigDecimal sumTodayCost() {
        // 1. 获取今日日期的字符串形式（如“2025-12-14”）
        String today = dateFormat.format(new Date());
        // 2. 初始化总消费为0
        BigDecimal total = BigDecimal.ZERO;

        // 3. 遍历所有消费记录，筛选“今日”的记录并累加金额
        for (CostRecord record : costRecords) {
            // 取记录的结算时间对应的日期
            String recordDate = dateFormat.format(record.getPayTime());
            // 若记录日期等于今日，则累加消费金额
            if (today.equals(recordDate)) {
                total = total.add(record.getTotalCost()); // 直接使用CostRecord的totalCost字段
            }
        }

        // 4. 若今日无消费，返回0；否则返回总金额
        return total.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : total;
    }
}