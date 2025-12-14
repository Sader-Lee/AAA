package dao;
import dao.*;
import entity.*;
/**
 * 费率数据访问接口：定义费率表的操作规范
 */
public interface RateDao {
    /**
     * 根据机位类型查询费率
     * @param seatType 机位类型（普通区/电竞区）
     * @return 费率实体
     */
    Rate findBySeatType(String seatType);
}