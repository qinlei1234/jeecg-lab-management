package org.jeecg.modules.lab.credit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.lab.credit.entity.LabCreditRecord;
import org.jeecg.modules.lab.credit.mapper.LabCreditRecordMapper;
import org.jeecg.modules.lab.credit.service.ILabCreditRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Description: 用户信用分 Service 实现
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Service
public class LabCreditRecordServiceImpl extends ServiceImpl<LabCreditRecordMapper, LabCreditRecord>
        implements ILabCreditRecordService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addCredit(String userId, String userName, int changeScore, String bizType, String bizId, String reason) {
        if (changeScore == 0) {
            return;
        }
        // 计算变动后分值：以当前最新分值为基准
        int current = getScore(userId);
        int after = current + changeScore;
        if (after < 0) {
            after = 0;
        }
        LabCreditRecord record = new LabCreditRecord();
        record.setUserId(userId);
        record.setUserName(userName);
        record.setChangeScore(changeScore);
        record.setScoreAfter(after);
        record.setBizType(oConvertUtils.isEmpty(bizType) ? "6" : bizType);
        record.setBizId(bizId);
        record.setReason(reason);
        record.setRecordTime(new Date());
        this.save(record);
    }

    @Override
    public int getScore(String userId) {
        if (oConvertUtils.isEmpty(userId)) {
            return DEFAULT_SCORE;
        }
        LabCreditRecord last = this.getOne(new LambdaQueryWrapper<LabCreditRecord>()
                .eq(LabCreditRecord::getUserId, userId)
                .orderByDesc(LabCreditRecord::getRecordTime)
                .orderByDesc(LabCreditRecord::getCreateTime)
                .last("limit 1"));
        if (last == null || last.getScoreAfter() == null) {
            return DEFAULT_SCORE;
        }
        return last.getScoreAfter();
    }

    @Override
    public String getScoreLevel(int score) {
        if (score >= 100) {
            return "优秀";
        } else if (score >= 80) {
            return "良好";
        } else if (score >= 60) {
            return "警告";
        }
        return "黑名单";
    }

    @Override
    public boolean existsByBiz(String bizType, String bizId) {
        if (oConvertUtils.isEmpty(bizId)) {
            return false;
        }
        LambdaQueryWrapper<LabCreditRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LabCreditRecord::getBizType, bizType);
        wrapper.eq(LabCreditRecord::getBizId, bizId);
        return this.count(wrapper) > 0;
    }

    @Override
    public List<Map<String, Object>> scoreRanking() {
        return baseMapper.selectScoreRanking();
    }
}
