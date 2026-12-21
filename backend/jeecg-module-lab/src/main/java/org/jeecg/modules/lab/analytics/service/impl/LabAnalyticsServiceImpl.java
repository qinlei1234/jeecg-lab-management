package org.jeecg.modules.lab.analytics.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.lab.analytics.mapper.LabAnalyticsMapper;
import org.jeecg.modules.lab.analytics.service.ILabAnalyticsService;
import org.jeecg.modules.lab.credit.service.ILabCreditRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 实验室运行数据分析 Service 实现
 *              核心思路：把业务过程数据（预约、借用、巡检、隐患、耗材、准入）转换为
 *              统一口径的运行指标，并派生"使用率、闲置识别、风险预警"三类决策信息。
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Slf4j
@Service
public class LabAnalyticsServiceImpl implements ILabAnalyticsService {

    /** 使用率统计窗口（天） */
    private static final int USAGE_WINDOW_DAYS = 30;

    @Autowired
    private LabAnalyticsMapper labAnalyticsMapper;

    @Autowired
    private ILabCreditRecordService labCreditRecordService;

    @Override
    public Map<String, Object> overview() {
        Map<String, Object> data = labAnalyticsMapper.selectOverview();
        if (data == null) {
            data = new HashMap<>(4);
        }
        // 派生指标：平均实验室使用率
        List<Map<String, Object>> usageList = roomUsage();
        double totalRate = 0D;
        for (Map<String, Object> item : usageList) {
            totalRate += toDouble(item.get("usageRate"));
        }
        double avgRate = usageList.isEmpty() ? 0D : totalRate / usageList.size();
        data.put("avgUsageRate", round(avgRate, 1));
        data.put("roomUsageCount", usageList.size());
        // 闲置设备数量
        data.put("idleDeviceCount", idleDevices().size());
        // 预警总数
        data.put("warningCount", warnings().size());
        return data;
    }

    @Override
    public List<Map<String, Object>> roomUsage() {
        List<Map<String, Object>> list = labAnalyticsMapper.selectRoomUsage();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : list) {
            long usedMinutes = toLong(row.get("usedMinutes"));
            // 可用机时 = 统计窗口天数 × 每日开放小时数 × 60
            double openHours = openHours(String.valueOf(row.get("openStartTime")), String.valueOf(row.get("openEndTime")));
            double availableMinutes = USAGE_WINDOW_DAYS * openHours * 60D;
            double rate = availableMinutes <= 0 ? 0D : usedMinutes * 100D / availableMinutes;
            if (rate > 100D) {
                rate = 100D;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("roomId", row.get("roomId"));
            item.put("roomName", row.get("roomName"));
            item.put("capacity", row.get("capacity"));
            item.put("bookingCount", toLong(row.get("bookingCount")));
            item.put("usedHours", round(usedMinutes / 60D, 1));
            item.put("availableHours", round(availableMinutes / 60D, 0));
            item.put("usageRate", round(rate, 1));
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> bookingTrend(int days) {
        return labAnalyticsMapper.selectBookingTrend(days <= 0 ? USAGE_WINDOW_DAYS : days);
    }

    @Override
    public List<Map<String, Object>> bookingStatus() {
        return labAnalyticsMapper.selectBookingStatus();
    }

    @Override
    public List<Map<String, Object>> deviceStatus() {
        return labAnalyticsMapper.selectDeviceStatus();
    }

    @Override
    public List<Map<String, Object>> deviceType() {
        return labAnalyticsMapper.selectDeviceType();
    }

    @Override
    public List<Map<String, Object>> hazardLevel() {
        return labAnalyticsMapper.selectHazardLevel();
    }

    @Override
    public List<Map<String, Object>> hazardStatus() {
        return labAnalyticsMapper.selectHazardStatus();
    }

    @Override
    public List<Map<String, Object>> idleDevices() {
        return labAnalyticsMapper.selectIdleDevices();
    }

    @Override
    public List<Map<String, Object>> borrowRanking(int limit) {
        return labAnalyticsMapper.selectBorrowRanking(limit <= 0 ? 10 : limit);
    }

    @Override
    public List<Map<String, Object>> warnings() {
        List<Map<String, Object>> warnings = new ArrayList<>();
        // 1. 逾期未归还设备（高）
        for (Map<String, Object> row : labAnalyticsMapper.selectOverdueBorrows()) {
            warnings.add(buildWarning("借用逾期", "高", "设备借用逾期未归还",
                    "单号 " + row.get("bizNo") + "｜设备 " + row.get("subject") + "｜借用人 " + row.get("owner"),
                    row.get("dealTime")));
        }
        // 2. 未销号重大隐患（高）
        for (Map<String, Object> row : labAnalyticsMapper.selectMajorHazards()) {
            warnings.add(buildWarning("重大隐患", "高", "存在未销号的重大安全隐患",
                    "隐患 " + row.get("bizNo") + "｜" + row.get("subject") + "｜实验室 " + row.get("owner"),
                    row.get("dealTime")));
        }
        // 3. 超期未整改隐患（中）
        for (Map<String, Object> row : labAnalyticsMapper.selectOverdueHazards()) {
            warnings.add(buildWarning("整改超期", "中", "隐患整改已超过期限",
                    "隐患 " + row.get("bizNo") + "｜" + row.get("subject") + "｜实验室 " + row.get("owner"),
                    row.get("dealTime")));
        }
        // 4. 耗材低库存（中）
        for (Map<String, Object> row : labAnalyticsMapper.selectLowStockConsumables()) {
            warnings.add(buildWarning("库存预警", "中", "耗材库存低于安全库存",
                    "耗材 " + row.get("subject") + "｜当前 " + row.get("stockNum") + "，安全库存 " + row.get("safetyStock")
                            + "｜存放 " + row.get("owner"),
                    null));
        }
        // 5. 准入资格即将到期（低）
        for (Map<String, Object> row : labAnalyticsMapper.selectExpiringAccess()) {
            warnings.add(buildWarning("资格到期", "低", "安全准入资格即将到期",
                    "用户 " + row.get("owner") + "｜适用 " + (row.get("subject") == null ? "全院通用" : row.get("subject")),
                    row.get("dealTime")));
        }
        return warnings;
    }

    @Override
    public Map<String, Object> dashboard() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("overview", overview());
        data.put("roomUsage", roomUsage());
        data.put("bookingTrend", bookingTrend(30));
        data.put("bookingStatus", bookingStatus());
        data.put("deviceStatus", deviceStatus());
        data.put("deviceType", deviceType());
        data.put("hazardLevel", hazardLevel());
        data.put("hazardStatus", hazardStatus());
        data.put("idleDevices", idleDevices());
        data.put("borrowRanking", borrowRanking(8));
        data.put("creditRanking", labCreditRecordService.scoreRanking());
        data.put("warnings", warnings());
        return data;
    }

    // ------------------------------------------------------------------ 私有工具方法

    /**
     * 构造统一格式的预警条目
     */
    private Map<String, Object> buildWarning(String type, String level, String title, String detail, Object time) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("type", type);
        item.put("level", level);
        item.put("title", title);
        item.put("detail", detail);
        item.put("time", time);
        return item;
    }

    /**
     * 计算每日开放小时数（"08:00" ~ "22:00" → 14.0）
     */
    private double openHours(String start, String end) {
        try {
            String[] s = start.split(":");
            String[] e = end.split(":");
            double sh = Integer.parseInt(s[0].trim()) + Integer.parseInt(s[1].trim()) / 60D;
            double eh = Integer.parseInt(e[0].trim()) + Integer.parseInt(e[1].trim()) / 60D;
            double hours = eh - sh;
            return hours > 0 ? hours : 0D;
        } catch (Exception ex) {
            log.warn("解析开放时间失败：start={}, end={}", start, end);
            return 0D;
        }
    }

    private double toDouble(Object value) {
        if (value == null) {
            return 0D;
        }
        if (value instanceof BigDecimal) {
            return ((BigDecimal) value).doubleValue();
        }
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (Exception ex) {
            return 0D;
        }
    }

    private long toLong(Object value) {
        return (long) toDouble(value);
    }

    private double round(double value, int scale) {
        return BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP).doubleValue();
    }
}
