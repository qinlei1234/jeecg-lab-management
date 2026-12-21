package org.jeecg.modules.lab.consumable.entity;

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
 * @Description: 耗材出入库流水
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "耗材出入库流水")
@TableName("lab_consumable_record")
public class LabConsumableRecord extends JeecgEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 耗材ID */
    @Schema(description = "耗材ID")
    private java.lang.String consumableId;

    /** 耗材名称 */
    @Excel(name = "耗材名称", width = 28)
    @Schema(description = "耗材名称（冗余）")
    private java.lang.String consumableName;

    /** 类型 */
    @Excel(name = "类型", width = 12, dicCode = "lab_record_type")
    @Schema(description = "类型（字典 lab_record_type：1入库 2领用 3报废）")
    private java.lang.String recordType;

    /** 数量 */
    @Excel(name = "数量", width = 12, type = 4)
    @Schema(description = "数量")
    private java.lang.Integer num;

    /** 操作前库存 */
    @Excel(name = "操作前库存", width = 14, type = 4)
    @Schema(description = "操作前库存")
    private java.lang.Integer beforeNum;

    /** 操作后库存 */
    @Excel(name = "操作后库存", width = 14, type = 4)
    @Schema(description = "操作后库存")
    private java.lang.Integer afterNum;

    /** 经办人ID */
    @Schema(description = "经办人ID")
    private java.lang.String handlerId;

    /** 经办人/领用人 */
    @Excel(name = "经办人/领用人", width = 16)
    @Schema(description = "经办人/领用人")
    private java.lang.String handlerName;

    /** 关联实验室ID */
    @Schema(description = "关联实验室ID")
    private java.lang.String roomId;

    /** 关联实验室名称 */
    @Excel(name = "关联实验室", width = 24)
    @Schema(description = "关联实验室名称")
    private java.lang.String roomName;

    /** 发生时间 */
    @Excel(name = "发生时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "发生时间")
    private java.util.Date recordTime;

    /** 备注 */
    @Excel(name = "备注", width = 40)
    @Schema(description = "备注")
    private java.lang.String remark;

    /** 所属部门 */
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
}
