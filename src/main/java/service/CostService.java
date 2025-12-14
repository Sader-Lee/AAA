package service;

import dao.CostRecordDao;
import dao.CostRecordDaoImpl;
import entity.CostRecord;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;

// 消费记录业务服务（消费查询功能封装）
public class CostService {
    private CostRecordDao costDao = new CostRecordDaoImpl();
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    // 按用户ID查消费记录
    public String getCostRecordByUserId(int userId) {
        List<CostRecord> records = costDao.findByUserId(userId);
        if (records.isEmpty()) {
            return "该用户暂无消费记录";
        }
        StringBuilder sb = new StringBuilder("=== 用户" + userId + "消费记录 ===\n");
        for (CostRecord record : records) {
            // 修正：仅使用CostRecord中存在的字段和方法
            sb.append("消费ID：").append(record.getCostId())
                    .append(" | 关联上机记录ID：").append(record.getRecordId())
                    .append(" | 总费用：").append(String.format("%.2f", record.getTotalCost()))
                    .append("元 | 结算时间：").append(sdf.format(record.getPayTime()))
                    .append(" | 支付状态：").append(record.getPayStatus()).append("\n");
        }
        return sb.toString();
    }

    // 管理员查看所有消费记录
    public String getAllCostRecords() {
        List<CostRecord> records = costDao.findAllRecords();
        if (records.isEmpty()) {
            return "暂无消费记录";
        }
        StringBuilder sb = new StringBuilder("=== 所有消费记录 ===\n");
        for (CostRecord record : records) {
            // 修正：CostRecord无userId和seatId字段，调整为实际存在的字段
            sb.append("消费ID：").append(record.getCostId())
                    .append(" | 关联上机记录ID：").append(record.getRecordId())
                    .append(" | 消费金额：").append(String.format("%.2f", record.getTotalCost()))
                    .append("元 | 结算时间：").append(sdf.format(record.getPayTime())).append("\n");
        }
        return sb.toString();
    }
    public String getTodayTotalCost() {
        // 修复：通过实例对象调用非静态方法sumTodayCost()

        BigDecimal todayTotal = costDao.sumTodayCost();

        if (todayTotal.compareTo(BigDecimal.ZERO) == 0) {
            return "今日暂无消费记录";
        }
        return String.format("今日总消费金额：%.2f元", todayTotal.doubleValue());
    }
}