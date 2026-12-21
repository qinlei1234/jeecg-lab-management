package org.jeecg.modules.lab.consumable.entity;

import java.io.Serializable;

import org.jeecg.common.system.base.entity.JeecgEntity;
import org.jeecgframework.poi.excel.annotation.Excel;

import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 耗材台账
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "耗材台账")
@TableName("lab_consumable")
public class LabConsumable extends JeecgEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 耗材编号 */
    @Excel(name = "耗材编号", width = 18)
    @Schema(description = "耗材编号")
    private java.lang.String consumableCode;

    /** 耗材名称 */
    @Excel(name = "耗材名称", width = 28)
    @Schema(description = "耗材名称")
    private java.lang.String consumableName;

    /** 规格型号 */
    @Excel(name = "规格型号", width = 24)
    @Schema(description = "规格型号")
    private java.lang.String spec;

    /** 计量单位 */
    @Excel(name = "计量单位", width = 12)
    @Schema(description = "计量单位")
    private java.lang.String unit;

    /** 当前库存 */
    @Excel(name = "当前库存", width = 12, type = 4)
    @Schema(description = "当前库存")
    private java.lang.Integer stockNum;

    /** 安全库存 */
    @Excel(name = "安全库存", width = 12, type = 4)
    @Schema(description = "安全库存（低于该值触发预警）")
    private java.lang.Integer safetyStock;

    /** 单价 */
    @Excel(name = "单价(元)", width = 14, type = 4)
    @Schema(description = "单价（元）")
    private java.math.BigDecimal unitPrice;

    /** 存放实验室ID */
    @Schema(description = "存放实验室ID")
    private java.lang.String roomId;

    /** 存放实验室名称 */
    @Excel(name = "存放实验室", width = 24)
    @Schema(description = "存放实验室名称")
    private java.lang.String roomName;

    /** 状态 */
    @Excel(name = "状态", width = 12, dicCode = "lab_consumable_status")
    @Schema(description = "状态（字典 lab_consumable_status）")
    private java.lang.String consumableStatus;

    /** 备注 */
    @Excel(name = "备注", width = 40)
    @Schema(description = "备注")
    private java.lang.String remark;

    /** 所属部门 */
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
}
