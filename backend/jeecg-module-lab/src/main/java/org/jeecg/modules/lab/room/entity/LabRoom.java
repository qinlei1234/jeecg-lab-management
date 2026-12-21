package org.jeecg.modules.lab.room.entity;

import java.io.Serializable;

import org.jeecg.common.system.base.entity.JeecgEntity;
import org.jeecgframework.poi.excel.annotation.Excel;

import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 实验室台账
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "实验室台账")
@TableName("lab_room")
public class LabRoom extends JeecgEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 实验室编号 */
    @Excel(name = "实验室编号", width = 18)
    @Schema(description = "实验室编号")
    private java.lang.String roomCode;

    /** 实验室名称 */
    @Excel(name = "实验室名称", width = 28)
    @Schema(description = "实验室名称")
    private java.lang.String roomName;

    /** 位置 */
    @Excel(name = "位置", width = 22)
    @Schema(description = "位置（楼栋/房间号）")
    private java.lang.String location;

    /** 容纳人数 */
    @Excel(name = "容纳人数", width = 12, type = 4)
    @Schema(description = "容纳人数")
    private java.lang.Integer capacity;

    /** 开放开始时间 */
    @Excel(name = "开放开始时间", width = 15)
    @Schema(description = "每日开放开始时间")
    private java.lang.String openStartTime;

    /** 开放结束时间 */
    @Excel(name = "开放结束时间", width = 15)
    @Schema(description = "每日开放结束时间")
    private java.lang.String openEndTime;

    /** 安全等级 */
    @Excel(name = "安全等级", width = 18, dicCode = "lab_safety_level")
    @Schema(description = "安全等级（字典 lab_safety_level）")
    private java.lang.String safetyLevel;

    /** 状态 */
    @Excel(name = "状态", width = 12, dicCode = "lab_room_status")
    @Schema(description = "状态（字典 lab_room_status）")
    private java.lang.String roomStatus;

    /** 责任人 */
    @Excel(name = "责任人", width = 15)
    @Schema(description = "责任人")
    private java.lang.String managerName;

    /** 联系电话 */
    @Excel(name = "联系电话", width = 18)
    @Schema(description = "联系电话")
    private java.lang.String managerPhone;

    /** 备注 */
    @Excel(name = "备注", width = 40)
    @Schema(description = "备注")
    private java.lang.String remark;

    /** 所属部门 */
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
}
