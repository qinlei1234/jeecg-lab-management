package org.jeecg.modules.lab.booking.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import org.jeecg.common.system.base.entity.JeecgEntity;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 实验室预约单（主表）
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "实验室预约单")
@TableName("lab_booking")
public class LabBooking extends JeecgEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 预约单号 */
    @Excel(name = "预约单号", width = 22)
    @Schema(description = "预约单号")
    private java.lang.String bookingNo;

    /** 实验室ID */
    @Schema(description = "实验室ID")
    private java.lang.String roomId;

    /** 实验室名称 */
    @Excel(name = "实验室", width = 24)
    @Schema(description = "实验室名称")
    private java.lang.String roomName;

    /** 申请人ID */
    @Schema(description = "申请人ID")
    private java.lang.String applicantId;

    /** 申请人姓名 */
    @Excel(name = "申请人", width = 15)
    @Schema(description = "申请人姓名")
    private java.lang.String applicantName;

    /** 使用开始时间 */
    @Excel(name = "开始时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "使用开始时间")
    private java.util.Date startTime;

    /** 使用结束时间 */
    @Excel(name = "结束时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "使用结束时间")
    private java.util.Date endTime;

    /** 使用用途 */
    @Excel(name = "使用用途", width = 40)
    @Schema(description = "使用用途")
    private java.lang.String purpose;

    /** 使用人数 */
    @Excel(name = "使用人数", width = 12, type = 4)
    @Schema(description = "使用人数")
    private java.lang.Integer peopleNum;

    /** 联系电话 */
    @Excel(name = "联系电话", width = 18)
    @Schema(description = "联系电话")
    private java.lang.String contactPhone;

    /** 预约状态 */
    @Excel(name = "状态", width = 14, dicCode = "lab_booking_status")
    @Schema(description = "预约状态（字典 lab_booking_status）")
    private java.lang.String bookingStatus;

    /** 审批人ID */
    @Schema(description = "审批人ID")
    private java.lang.String auditorId;

    /** 审批人姓名 */
    @Excel(name = "审批人", width = 15)
    @Schema(description = "审批人姓名")
    private java.lang.String auditorName;

    /** 审批时间 */
    @Excel(name = "审批时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "审批时间")
    private java.util.Date auditTime;

    /** 审批意见 */
    @Schema(description = "审批意见")
    private java.lang.String auditRemark;

    /** 备注 */
    @Schema(description = "备注")
    private java.lang.String remark;

    /** 所属部门 */
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;

    /** 预约使用的设备明细（子表，非数据库字段） */
    @TableField(exist = false)
    @Schema(description = "预约设备明细")
    private List<LabBookingDevice> deviceList;
}
