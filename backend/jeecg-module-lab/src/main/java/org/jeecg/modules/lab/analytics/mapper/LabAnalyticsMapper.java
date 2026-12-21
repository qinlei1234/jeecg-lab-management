package org.jeecg.modules.lab.analytics.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * @Description: 实验室运行数据分析 Mapper
 *              说明：本模块只做只读聚合查询，不承载业务写入；SQL 均按 ONLY_FULL_GROUP_BY 规范编写
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
public interface LabAnalyticsMapper {

    /**
     * 运行概览：一次查询返回全部核心指标
     */
    @Select("SELECT " +
            " (SELECT COUNT(*) FROM lab_room WHERE room_status='1') AS roomCount, " +
            " (SELECT COUNT(*) FROM lab_device) AS deviceCount, " +
            " (SELECT IFNULL(SUM(price),0) FROM lab_device) AS deviceValue, " +
            " (SELECT COUNT(*) FROM lab_device WHERE device_status='1') AS deviceNormal, " +
            " (SELECT COUNT(*) FROM lab_device WHERE device_status='2') AS deviceRepair, " +
            " (SELECT COUNT(*) FROM lab_booking WHERE booking_status='0') AS bookingPending, " +
            " (SELECT COUNT(*) FROM lab_booking WHERE start_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)) AS bookingRecent, " +
            " (SELECT IFNULL(ROUND(AVG(TIMESTAMPDIFF(MINUTE, create_time, audit_time))/60, 1), 0) FROM lab_booking WHERE audit_time IS NOT NULL) AS avgAuditHours, " +
            " (SELECT COUNT(*) FROM lab_borrow WHERE borrow_status='1') AS borrowActive, " +
            " (SELECT COUNT(*) FROM lab_borrow WHERE borrow_status='3') AS borrowOverdue, " +
            " (SELECT COUNT(*) FROM lab_hazard WHERE hazard_status <> '4') AS hazardPending, " +
            " (SELECT COUNT(*) FROM lab_hazard WHERE hazard_level='3' AND hazard_status <> '4') AS hazardMajor, " +
            " (SELECT COUNT(*) FROM lab_inspection WHERE inspect_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)) AS inspectionRecent, " +
            " (SELECT COUNT(*) FROM lab_access WHERE access_status='1' AND (expire_time IS NULL OR expire_time > NOW())) AS accessValid, " +
            " (SELECT COUNT(*) FROM lab_consumable WHERE stock_num < safety_stock) AS lowStockCount ")
    Map<String, Object> selectOverview();

    /**
     * 各实验室近 30 天使用情况（使用率在 Service 层按开放时长换算）
     */
    @Select("SELECT r.id AS roomId, r.room_name AS roomName, r.capacity AS capacity, " +
            "       r.open_start_time AS openStartTime, r.open_end_time AS openEndTime, " +
            "       COUNT(b.id) AS bookingCount, " +
            "       IFNULL(SUM(TIMESTAMPDIFF(MINUTE, b.start_time, b.end_time)), 0) AS usedMinutes " +
            "FROM lab_room r " +
            "LEFT JOIN lab_booking b ON b.room_id = r.id " +
            "     AND b.booking_status IN ('1','4') " +
            "     AND b.start_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "WHERE r.room_status = '1' " +
            "GROUP BY r.id, r.room_name, r.capacity, r.open_start_time, r.open_end_time " +
            "ORDER BY usedMinutes DESC")
    List<Map<String, Object>> selectRoomUsage();

    /**
     * 近 N 天预约趋势
     */
    @Select("SELECT DATE_FORMAT(start_time, '%m-%d') AS label, COUNT(*) AS value " +
            "FROM lab_booking " +
            "WHERE start_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) " +
            "GROUP BY DATE_FORMAT(start_time, '%m-%d') " +
            "ORDER BY label")
    List<Map<String, Object>> selectBookingTrend(@Param("days") int days);

    /**
     * 预约状态分布
     */
    @Select("SELECT booking_status AS label, COUNT(*) AS value FROM lab_booking GROUP BY booking_status")
    List<Map<String, Object>> selectBookingStatus();

    /**
     * 设备状态分布
     */
    @Select("SELECT device_status AS label, COUNT(*) AS value FROM lab_device GROUP BY device_status")
    List<Map<String, Object>> selectDeviceStatus();

    /**
     * 设备类型分布与资产金额
     */
    @Select("SELECT device_type AS label, COUNT(*) AS value, IFNULL(SUM(price),0) AS amount " +
            "FROM lab_device GROUP BY device_type")
    List<Map<String, Object>> selectDeviceType();

    /**
     * 隐患等级分布
     */
    @Select("SELECT hazard_level AS label, COUNT(*) AS value FROM lab_hazard GROUP BY hazard_level")
    List<Map<String, Object>> selectHazardLevel();

    /**
     * 隐患状态分布
     */
    @Select("SELECT hazard_status AS label, COUNT(*) AS value FROM lab_hazard GROUP BY hazard_status")
    List<Map<String, Object>> selectHazardStatus();

    /**
     * 闲置设备识别：状态正常但从未被借用过的设备，按资产原值降序
     */
    @Select("SELECT d.id AS id, d.device_code AS deviceCode, d.device_name AS deviceName, " +
            "       d.room_name AS roomName, d.price AS price, COUNT(b.id) AS borrowCount " +
            "FROM lab_device d " +
            "LEFT JOIN lab_borrow b ON b.device_id = d.id " +
            "WHERE d.device_status = '1' " +
            "GROUP BY d.id, d.device_code, d.device_name, d.room_name, d.price " +
            "HAVING COUNT(b.id) = 0 " +
            "ORDER BY d.price DESC")
    List<Map<String, Object>> selectIdleDevices();

    /**
     * 设备借用次数排行
     */
    @Select("SELECT b.device_name AS label, COUNT(*) AS value FROM lab_borrow b " +
            "GROUP BY b.device_name ORDER BY value DESC LIMIT #{limit}")
    List<Map<String, Object>> selectBorrowRanking(@Param("limit") int limit);

    /**
     * 借用使用率排行：最活跃借用人
     */
    @Select("SELECT b.borrower_name AS label, COUNT(*) AS value FROM lab_borrow b " +
            "GROUP BY b.borrower_name ORDER BY value DESC LIMIT #{limit}")
    List<Map<String, Object>> selectBorrowerRanking(@Param("limit") int limit);

    /**
     * 预警：逾期未还的借用单
     */
    @Select("SELECT borrow_no AS bizNo, device_name AS subject, borrower_name AS owner, " +
            "       due_time AS dealTime, borrow_status AS status " +
            "FROM lab_borrow " +
            "WHERE borrow_status = '3' OR (borrow_status = '1' AND due_time < NOW()) " +
            "ORDER BY due_time ASC")
    List<Map<String, Object>> selectOverdueBorrows();

    /**
     * 预警：超期未整改的隐患
     */
    @Select("SELECT hazard_no AS bizNo, hazard_desc AS subject, room_name AS owner, " +
            "       deadline AS dealTime, hazard_level AS status " +
            "FROM lab_hazard " +
            "WHERE hazard_status IN ('1','2') AND deadline IS NOT NULL AND deadline < NOW() " +
            "ORDER BY deadline ASC")
    List<Map<String, Object>> selectOverdueHazards();

    /**
     * 预警：未销号的重大隐患
     */
    @Select("SELECT hazard_no AS bizNo, hazard_desc AS subject, room_name AS owner, " +
            "       deadline AS dealTime, hazard_status AS status " +
            "FROM lab_hazard " +
            "WHERE hazard_level = '3' AND hazard_status <> '4' " +
            "ORDER BY deadline ASC")
    List<Map<String, Object>> selectMajorHazards();

    /**
     * 预警：库存低于安全库存的耗材
     */
    @Select("SELECT consumable_code AS bizNo, consumable_name AS subject, room_name AS owner, " +
            "       stock_num AS stockNum, safety_stock AS safetyStock " +
            "FROM lab_consumable " +
            "WHERE stock_num < safety_stock " +
            "ORDER BY (safety_stock - stock_num) DESC")
    List<Map<String, Object>> selectLowStockConsumables();

    /**
     * 预警：30 天内到期的准入资格
     */
    @Select("SELECT user_name AS bizNo, room_name AS subject, user_name AS owner, expire_time AS dealTime " +
            "FROM lab_access " +
            "WHERE access_status = '1' AND expire_time IS NOT NULL " +
            "  AND expire_time <= DATE_ADD(NOW(), INTERVAL 30 DAY) " +
            "ORDER BY expire_time ASC")
    List<Map<String, Object>> selectExpiringAccess();
}
