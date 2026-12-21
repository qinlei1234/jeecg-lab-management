package org.jeecg.modules.lab.hazard.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.lab.hazard.entity.LabHazard;

import java.util.List;

/**
 * @Description: 实验室隐患整改 Service
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
public interface ILabHazardService extends IService<LabHazard> {

    /**
     * 新增隐患：自动生成隐患编号，状态默认“1 待整改”，逾期标记默认“0”
     *
     * @return 生成的隐患编号
     */
    String saveMain(LabHazard hazard);

    /**
     * 提交整改：待整改/整改中 → 待复查
     *
     * @param id          隐患ID
     * @param rectifyDesc 整改说明（必填）
     */
    void rectify(String id, String rectifyDesc);

    /**
     * 复查销号：待复查 → 已销号（通过）或整改中（不通过）
     *
     * @param id           隐患ID
     * @param reviewResult 复查结果：1 通过，2 不通过
     * @param reviewRemark 复查意见（不通过时必填）
     */
    void review(String id, String reviewResult, String reviewRemark);

    /**
     * 刷新逾期标记：整改期限已过且未销号的隐患，逾期标记置“1”
     *
     * @return 更新的记录数
     */
    int refreshOverdue();

    /**
     * 查询所有未销号隐患（待整改/整改中/待复查），按等级降序、期限升序
     */
    List<LabHazard> listPending();
}
