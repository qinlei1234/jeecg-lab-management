package org.jeecg.modules.lab.booking.entity;

import java.io.Serializable;

import org.jeecg.common.system.base.entity.JeecgEntity;
import org.jeecgframework.poi.excel.annotation.Excel;

import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 预约设备明细（子表）
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "预约设备明细")
@TableName("lab_booking_device")
public class LabBookingDevice extends JeecgEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 预约单ID */
    @Schema(description = "预约单ID")
    private java.lang.String bookingId;

    /** 设备ID */
    @Schema(description = "设备ID")
    private java.lang.String deviceId;

    /** 设备名称 */
    @Excel(name = "设备名称", width = 28)
    @Schema(description = "设备名称")
    private java.lang.String deviceName;

    /** 使用数量 */
    @Excel(name = "数量", width = 12, type = 4)
    @Schema(description = "使用数量")
    private java.lang.Integer num;

    /** 备注 */
    @Schema(description = "备注")
    private java.lang.String remark;

    /** 所属部门 */
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
}
