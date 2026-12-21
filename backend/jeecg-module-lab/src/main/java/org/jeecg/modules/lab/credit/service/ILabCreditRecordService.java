package org.jeecg.modules.lab.credit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.lab.credit.entity.LabCreditRecord;

import java.util.List;
import java.util.Map;

/**
 * @Description: 用户信用分 Service
 *              信用分被"设备借用逾期/损坏""预约爽约""违规操作"等多个业务模块共用，
 *              统一通过本接口写入，保证分值口径一致。
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
public interface ILabCreditRecordService extends IService<LabCreditRecord> {

    /** 初始信用分 */
    int DEFAULT_SCORE = 100;

    /**
     * 写入一条信用分变动记录（其它业务模块调用的统一入口）
     *
     * @param userId      用户ID
     * @param userName    用户姓名
     * @param changeScore 分值变动：正数加分、负数扣分
     * @param bizType     业务类型：1 逾期未还、2 损坏赔偿、3 违规操作、4 爽约未签到、5 按时归还、6 其他
     * @param bizId       关联业务单据ID（用于防重复扣分）
     * @param reason      变动原因
     */
    void addCredit(String userId, String userName, int changeScore, String bizType, String bizId, String reason);

    /**
     * 查询用户当前信用分（取最近一条记录的变动后分值，无记录返回默认分）
     */
    int getScore(String userId);

    /**
     * 信用等级：优秀（>=100）、良好（80~99）、警告（60~79）、黑名单（<60）
     */
    String getScoreLevel(int score);

    /**
     * 判断某个业务单据是否已经扣过分（防止重复扣分）
     */
    boolean existsByBiz(String bizType, String bizId);

    /**
     * 全部用户信用分排行（升序）
     */
    List<Map<String, Object>> scoreRanking();
}
