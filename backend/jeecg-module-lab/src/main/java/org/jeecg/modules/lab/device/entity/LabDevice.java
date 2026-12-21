package org.jeecg.modules.lab.device.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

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
 * @Description: 设备台账
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "设备台账")
@TableName("lab_device")
public class LabDevice extends JeecgEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 设备编号 */
    @Excel(name = "设备编号", width = 18)
    @Schema(description = "设备编号")
    private java.lang.String deviceCode;

    /** 设备名称 */
    @Excel(name = "设备名称", width = 28)
    @Schema(description = "设备名称")
    private java.lang.String deviceName;

    /** 规格型号 */
    @Excel(name = "规格型号", width = 28)
    @Schema(description = "规格型号")
    private java.lang.String deviceModel;

    /** 设备类型 */
    @Excel(name = "设备类型", width = 15, dicCode = "lab_device_type")
    @Schema(description = "设备类型（字典 lab_device_type）")
    private java.lang.String deviceType;

    /** 所属实验室ID */
    @Schema(description = "所属实验室ID")
    private java.lang.String roomId;

    /** 所属实验室名称 */
    @Excel(name = "所属实验室", width = 24)
    @Schema(description = "所属实验室名称")
    private java.lang.String roomName;

    /** 设备原值 */
    @Excel(name = "设备原值(元)", width = 16, type = 4)
    @Schema(description = "设备原值（元）")
    private java.math.BigDecimal price;

    /** 购置日期 */
    @Excel(name = "购置日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "购置日期")
    private java.util.Date purchaseDate;

    /** 设备状态 */
    @Excel(name = "设备状态", width = 15, dicCode = "lab_device_status")
    @Schema(description = "设备状态（字典 lab_device_status）")
    private java.lang.String deviceStatus;

    /** 备注 */
    @Excel(name = "备注", width = 40)
    @Schema(description = "备注")
    private java.lang.String remark;

    /** 所属部门 */
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
}
