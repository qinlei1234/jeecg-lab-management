package org.jeecg.modules.lab.analytics.service;

import java.util.List;
import java.util.Map;

/**
 * @Description: 实验室运行数据分析 Service
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
public interface ILabAnalyticsService {

    /**
     * 运行概览指标
     */
    Map<String, Object> overview();

    /**
     * 各实验室使用率分析（按近 30 天预约时长 / 开放时长换算，含利用率排行）
     */
    List<Map<String, Object>> roomUsage();

    /**
     * 预约趋势（近 N 天）
     */
    List<Map<String, Object>> bookingTrend(int days);

    /**
     * 预约状态分布
     */
    List<Map<String, Object>> bookingStatus();

    /**
     * 设备状态分布
     */
    List<Map<String, Object>> deviceStatus();

    /**
     * 设备类型分布
     */
    List<Map<String, Object>> deviceType();

    /**
     * 隐患等级分布
     */
    List<Map<String, Object>> hazardLevel();

    /**
     * 隐患状态分布
     */
    List<Map<String, Object>> hazardStatus();

    /**
     * 闲置设备识别
     */
    List<Map<String, Object>> idleDevices();

    /**
     * 设备借用次数排行
     */
    List<Map<String, Object>> borrowRanking(int limit);

    /**
     * 综合预警清单（逾期借用 / 超期隐患 / 重大隐患 / 低库存耗材 / 临近到期准入资格）
     */
    List<Map<String, Object>> warnings();

    /**
     * 看板聚合数据：一次返回页面所需全部图表数据，减少前端请求次数
     */
    Map<String, Object> dashboard();
}
