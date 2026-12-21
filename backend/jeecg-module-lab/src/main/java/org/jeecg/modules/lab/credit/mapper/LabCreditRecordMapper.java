package org.jeecg.modules.lab.credit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import org.jeecg.modules.lab.credit.entity.LabCreditRecord;

import java.util.List;
import java.util.Map;

/**
 * @Description: 用户信用分变动记录 Mapper
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
public interface LabCreditRecordMapper extends BaseMapper<LabCreditRecord> {

    /**
     * 查询每个用户的最新信用分排行（按分数升序，用于识别信用风险用户）
     *
     * @return userId / userName / score / level
     */
    @Select("SELECT r.user_id AS userId, r.user_name AS userName, r.score_after AS score " +
            "FROM lab_credit_record r " +
            "WHERE r.id IN (SELECT MAX(id) FROM lab_credit_record GROUP BY user_id) " +
            "ORDER BY r.score_after ASC, r.user_name ASC")
    List<Map<String, Object>> selectScoreRanking();
}
