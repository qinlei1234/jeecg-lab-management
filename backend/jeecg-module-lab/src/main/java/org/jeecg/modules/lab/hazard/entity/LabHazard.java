package org.jeecg.modules.lab.hazard.entity;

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
 * @Description: 实验室隐患整改（闭环）
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "实验室隐患整改")
@TableName("lab_hazard")
public class LabHazard extends JeecgEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 隐患编号 */
    @Excel(name = "隐患编号", width = 22)
    @Schema(description = "隐患编号")
    private java.lang.String hazardNo;

    /** 来源巡检记录ID */
    @Schema(description = "来源巡检记录ID")
    private java.lang.String inspectionId;

    /** 实验室ID */
    @Schema(description = "实验室ID")
    private java.lang.String roomId;

    /** 实验室名称 */
    @Excel(name = "实验室", width = 24)
    @Schema(description = "实验室名称")
    private java.lang.String roomName;

    /** 隐患描述 */
    @Excel(name = "隐患描述", width = 40)
    @Schema(description = "隐患描述")
    private java.lang.String hazardDesc;

    /** 隐患等级（字典 lab_hazard_level：1一般 2较大 3重大） */
    @Excel(name = "隐患等级", width = 14, dicCode = "lab_hazard_level")
    @Schema(description = "隐患等级（字典 lab_hazard_level）")
    private java.lang.String hazardLevel;

    /** 状态（字典 lab_hazard_status：1待整改 2整改中 3待复查 4已销号） */
    @Excel(name = "状态", width = 14, dicCode = "lab_hazard_status")
    @Schema(description = "状态（字典 lab_hazard_status）")
    private java.lang.String hazardStatus;

    /** 整改责任人 */
    @Excel(name = "整改责任人", width = 15)
    @Schema(description = "整改责任人")
    private java.lang.String dutyPerson;

    /** 整改期限 */
    @Excel(name = "整改期限", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "整改期限")
    private java.util.Date deadline;

    /** 整改说明 */
    @Excel(name = "整改说明", width = 40)
    @Schema(description = "整改说明")
    private java.lang.String rectifyDesc;

    /** 整改完成时间 */
    @Excel(name = "整改完成时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "整改完成时间")
    private java.util.Date rectifyTime;

    /** 复查人 */
    @Excel(name = "复查人", width = 15)
    @Schema(description = "复查人")
    private java.lang.String reviewPerson;

    /** 复查时间 */
    @Excel(name = "复查时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "复查时间")
    private java.util.Date reviewTime;

    /** 复查意见 */
    @Excel(name = "复查意见", width = 40)
    @Schema(description = "复查意见")
    private java.lang.String reviewRemark;

    /** 是否逾期（0否 1是） */
    @Excel(name = "是否逾期", width = 12)
    @Schema(description = "是否逾期（0否 1是）")
    private java.lang.String overdueFlag;

    /** 备注 */
    @Schema(description = "备注")
    private java.lang.String remark;

    /** 所属部门 */
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
}
