package org.jeecg.modules.lab.access.entity;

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
 * @Description: 实验室安全准入资格
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "实验室安全准入资格")
@TableName("lab_access")
public class LabAccess extends JeecgEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @Excel(name = "用户ID", width = 18)
    @Schema(description = "用户ID")
    private java.lang.String userId;

    /** 用户姓名 */
    @Excel(name = "用户姓名", width = 15)
    @Schema(description = "用户姓名")
    private java.lang.String userName;

    /** 适用实验室ID（为空表示全院通用） */
    @Schema(description = "适用实验室ID（为空表示全院通用）")
    private java.lang.String roomId;

    /** 适用实验室名称（为空表示全院通用） */
    @Excel(name = "适用实验室", width = 24)
    @Schema(description = "适用实验室名称（为空表示全院通用）")
    private java.lang.String roomName;

    /** 准入等级 */
    @Excel(name = "准入等级", width = 15, dicCode = "lab_access_level")
    @Schema(description = "准入等级（字典 lab_access_level）")
    private java.lang.String accessLevel;

    /** 安全考试成绩 */
    @Excel(name = "考试成绩", width = 12)
    @Schema(description = "安全考试成绩")
    private java.lang.Integer examScore;

    /** 考试时间 */
    @Excel(name = "考试时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "考试时间")
    private java.util.Date examTime;

    /** 资格有效期至 */
    @Excel(name = "有效期至", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "资格有效期至")
    private java.util.Date expireTime;

    /** 状态 */
    @Excel(name = "状态", width = 15, dicCode = "lab_access_status")
    @Schema(description = "状态（字典 lab_access_status：1有效 0失效）")
    private java.lang.String accessStatus;

    /** 备注 */
    @Excel(name = "备注", width = 40)
    @Schema(description = "备注")
    private java.lang.String remark;

    /** 所属部门 */
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
}
