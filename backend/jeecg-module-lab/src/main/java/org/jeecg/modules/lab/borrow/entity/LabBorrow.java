package org.jeecg.modules.lab.borrow.entity;

import java.io.Serializable;

import org.jeecg.common.system.base.entity.JeecgEntity;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 设备借用单
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "设备借用单")
@TableName("lab_borrow")
public class LabBorrow extends JeecgEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 借用单号（自动生成） */
    @Excel(name = "借用单号", width = 22)
    @Schema(description = "借用单号")
    private java.lang.String borrowNo;

    /** 设备ID */
    @Schema(description = "设备ID")
    private java.lang.String deviceId;

    /** 设备名称（冗余） */
    @Excel(name = "设备名称", width = 28)
    @Schema(description = "设备名称")
    private java.lang.String deviceName;

    /** 设备编号（冗余） */
    @Excel(name = "设备编号", width = 18)
    @Schema(description = "设备编号")
    private java.lang.String deviceCode;

    /** 借用人ID */
    @Schema(description = "借用人ID")
    private java.lang.String borrowerId;

    /** 借用人姓名 */
    @Excel(name = "借用人", width = 15)
    @Schema(description = "借用人姓名")
    private java.lang.String borrowerName;

    /** 联系电话 */
    @Excel(name = "联系电话", width = 18)
    @Schema(description = "联系电话")
    private java.lang.String contactPhone;

    /** 所属实验室ID */
    @Schema(description = "所属实验室ID")
    private java.lang.String roomId;

    /** 所属实验室名称 */
    @Excel(name = "所属实验室", width = 24)
    @Schema(description = "所属实验室名称")
    private java.lang.String roomName;

    /** 借出时间 */
    @Excel(name = "借出时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "借出时间")
    private java.util.Date borrowTime;

    /** 应归还时间 */
    @Excel(name = "应归还时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "应归还时间")
    private java.util.Date dueTime;

    /** 实际归还时间 */
    @Excel(name = "实际归还时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "实际归还时间")
    private java.util.Date returnTime;

    /** 借用状态（字典 lab_borrow_status） */
    @Excel(name = "状态", width = 14, dicCode = "lab_borrow_status")
    @Schema(description = "借用状态（字典 lab_borrow_status：1借用中 2已归还 3已逾期 4损坏赔偿）")
    private java.lang.String borrowStatus;

    /** 借用用途 */
    @Excel(name = "借用用途", width = 40)
    @Schema(description = "借用用途")
    private java.lang.String purpose;

    /** 归还完好性（字典 lab_device_condition） */
    @Excel(name = "归还完好性", width = 14, dicCode = "lab_device_condition")
    @Schema(description = "归还完好性（字典 lab_device_condition：1完好 2损坏 3缺失）")
    private java.lang.String deviceCondition;

    /** 损坏/缺失说明 */
    @Excel(name = "损坏/缺失说明", width = 40)
    @Schema(description = "损坏/缺失说明")
    private java.lang.String damageRemark;

    /** 赔偿金额（元） */
    @Excel(name = "赔偿金额(元)", width = 16, type = 4)
    @Schema(description = "赔偿金额（元）")
    private java.math.BigDecimal compensation;

    /** 扣减信用分 */
    @Excel(name = "扣减信用分", width = 14, type = 4)
    @Schema(description = "扣减信用分")
    private java.lang.Integer creditDeduct;

    /** 归还验收人 */
    @Excel(name = "验收人", width = 15)
    @Schema(description = "归还验收人")
    private java.lang.String returnHandler;

    /** 备注 */
    @Excel(name = "备注", width = 40)
    @Schema(description = "备注")
    private java.lang.String remark;

    /** 所属部门 */
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
}
