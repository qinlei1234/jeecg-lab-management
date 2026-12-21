package org.jeecg.modules.lab.credit.entity;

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
 * @Description: 用户信用分变动记录
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "用户信用分变动记录")
@TableName("lab_credit_record")
public class LabCreditRecord extends JeecgEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @Schema(description = "用户ID")
    private java.lang.String userId;

    /** 用户姓名 */
    @Excel(name = "用户姓名", width = 15)
    @Schema(description = "用户姓名")
    private java.lang.String userName;

    /** 分值变动 */
    @Excel(name = "分值变动", width = 12, type = 4)
    @Schema(description = "分值变动（正数为加分，负数为扣分）")
    private java.lang.Integer changeScore;

    /** 变动后信用分 */
    @Excel(name = "变动后信用分", width = 15, type = 4)
    @Schema(description = "变动后信用分")
    private java.lang.Integer scoreAfter;

    /** 业务类型 */
    @Excel(name = "业务类型", width = 15, dicCode = "lab_credit_biz")
    @Schema(description = "业务类型（字典 lab_credit_biz）")
    private java.lang.String bizType;

    /** 关联业务单据ID */
    @Schema(description = "关联业务单据ID")
    private java.lang.String bizId;

    /** 变动原因 */
    @Excel(name = "变动原因", width = 40)
    @Schema(description = "变动原因")
    private java.lang.String reason;

    /** 发生时间 */
    @Excel(name = "发生时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "发生时间")
    private java.util.Date recordTime;

    /** 所属部门 */
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
}
