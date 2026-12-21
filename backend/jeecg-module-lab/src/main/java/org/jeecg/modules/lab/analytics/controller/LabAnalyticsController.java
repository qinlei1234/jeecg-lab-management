package org.jeecg.modules.lab.analytics.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.lab.analytics.service.ILabAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description: 实验室运行数据分析与决策支持
 *              对应需求文档 FR-601 ~ FR-607：使用率多维分析、预约趋势、闲置设备识别、综合预警、看板数据
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Slf4j
@Tag(name = "实验室数据分析")
@RestController
@RequestMapping("/lab/analytics")
public class LabAnalyticsController {

    @Autowired
    private ILabAnalyticsService labAnalyticsService;

    /**
     * 看板聚合数据（推荐前端使用，一次请求拿全部图表数据）
     */
    @Operation(summary = "数据分析-看板聚合数据")
    @GetMapping(value = "/dashboard")
    public Result<?> dashboard() {
        return Result.OK(labAnalyticsService.dashboard());
    }

    /**
     * 运行概览
     */
    @Operation(summary = "数据分析-运行概览")
    @GetMapping(value = "/overview")
    public Result<?> overview() {
        return Result.OK(labAnalyticsService.overview());
    }

    /**
     * 实验室使用率分析（FR-601）
     */
    @Operation(summary = "数据分析-实验室使用率")
    @GetMapping(value = "/roomUsage")
    public Result<?> roomUsage() {
        return Result.OK(labAnalyticsService.roomUsage());
    }

    /**
     * 预约趋势（FR-602 数据基础）
     */
    @Operation(summary = "数据分析-预约趋势")
    @GetMapping(value = "/bookingTrend")
    public Result<?> bookingTrend(@RequestParam(name = "days", defaultValue = "30") Integer days) {
        return Result.OK(labAnalyticsService.bookingTrend(days));
    }

    /**
     * 预约状态分布
     */
    @Operation(summary = "数据分析-预约状态分布")
    @GetMapping(value = "/bookingStatus")
    public Result<?> bookingStatus() {
        return Result.OK(labAnalyticsService.bookingStatus());
    }

    /**
     * 设备状态分布
     */
    @Operation(summary = "数据分析-设备状态分布")
    @GetMapping(value = "/deviceStatus")
    public Result<?> deviceStatus() {
        return Result.OK(labAnalyticsService.deviceStatus());
    }

    /**
     * 设备类型分布
     */
    @Operation(summary = "数据分析-设备类型分布")
    @GetMapping(value = "/deviceType")
    public Result<?> deviceType() {
        return Result.OK(labAnalyticsService.deviceType());
    }

    /**
     * 隐患等级分布
     */
    @Operation(summary = "数据分析-隐患等级分布")
    @GetMapping(value = "/hazardLevel")
    public Result<?> hazardLevel() {
        return Result.OK(labAnalyticsService.hazardLevel());
    }

    /**
     * 隐患状态分布
     */
    @Operation(summary = "数据分析-隐患状态分布")
    @GetMapping(value = "/hazardStatus")
    public Result<?> hazardStatus() {
        return Result.OK(labAnalyticsService.hazardStatus());
    }

    /**
     * 闲置设备识别（FR-603）
     */
    @Operation(summary = "数据分析-闲置设备识别")
    @GetMapping(value = "/idleDevices")
    public Result<?> idleDevices() {
        return Result.OK(labAnalyticsService.idleDevices());
    }

    /**
     * 设备借用排行
     */
    @Operation(summary = "数据分析-设备借用排行")
    @GetMapping(value = "/borrowRanking")
    public Result<?> borrowRanking(@RequestParam(name = "limit", defaultValue = "10") Integer limit) {
        return Result.OK(labAnalyticsService.borrowRanking(limit));
    }

    /**
     * 综合预警清单（FR-604/FR-605）
     */
    @Operation(summary = "数据分析-综合预警清单")
    @GetMapping(value = "/warnings")
    public Result<?> warnings() {
        return Result.OK(labAnalyticsService.warnings());
    }
}
