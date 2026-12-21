package org.jeecg.modules.lab.inspection.entity;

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
 * @Description: 实验室巡检记录
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "实验室巡检记录")
@TableName("lab_inspection")
public class LabInspection extends JeecgEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 巡检单号 */
    @Excel(name = "巡检单号", width = 22)
    @Schema(description = "巡检单号")
    private java.lang.String inspectionNo;

    /** 实验室ID */
    @Schema(description = "实验室ID")
    private java.lang.String roomId;

    /** 实验室名称 */
    @Excel(name = "实验室", width = 24)
    @Schema(description = "实验室名称")
    private java.lang.String roomName;

    /** 巡检人ID */
    @Schema(description = "巡检人ID")
    private java.lang.String inspectorId;

    /** 巡检人姓名 */
    @Excel(name = "巡检人", width = 15)
    @Schema(description = "巡检人姓名")
    private java.lang.String inspectorName;

    /** 巡检时间 */
    @Excel(name = "巡检时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "巡检时间")
    private java.util.Date inspectTime;

    /** 巡检结果（1正常 2发现隐患） */
    @Excel(name = "巡检结果", width = 14)
    @Schema(description = "巡检结果（1正常 2发现隐患）")
    private java.lang.String inspectResult;

    /** 发现隐患数量 */
    @Excel(name = "隐患数量", width = 12, type = 4)
    @Schema(description = "发现隐患数量")
    private java.lang.Integer hazardCount;

    /** 巡检项摘要 */
    @Excel(name = "巡检项", width = 40)
    @Schema(description = "巡检项摘要（用电安全、消防设施、卫生状况、设备运行等）")
    private java.lang.String inspectItems;

    /** 备注 */
    @Schema(description = "备注")
    private java.lang.String remark;

    /** 所属部门 */
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
}
