package org.jeecg.modules.lab.borrow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.lab.borrow.entity.LabBorrow;

import java.util.List;

/**
 * @Description: 设备借用单 Service
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
public interface ILabBorrowService extends IService<LabBorrow> {

    /**
     * 新增借用：校验设备存在且状态正常，自动生成单号，状态置 1 借用中
     */
    void saveMain(LabBorrow labBorrow);

    /**
     * 归还验收：更新归还时间/完好性/赔偿金额；损坏或缺失时写入信用扣分记录
     *
     * @param id              借用单ID
     * @param deviceCondition 归还完好性：1 完好，2 损坏，3 缺失
     * @param damageRemark    损坏/缺失说明
     * @param compensation    赔偿金额（元）
     * @param creditDeduct    扣减信用分（正数表示扣多少分）
     * @param returnHandler   归还验收人
     */
    void returnDevice(String id, String deviceCondition, String damageRemark, java.math.BigDecimal compensation,
                      Integer creditDeduct, String returnHandler);

    /**
     * 逾期刷新：把"借用中"且已过应还时间的单据置为"已逾期"(3)，并写入一次信用扣分记录（不可重复扣）
     *
     * @return 本次刷新的逾期单据条数
     */
    int refreshOverdue();

    /**
     * 查询所有"借用中"的单据（供看板/前端使用）
     */
    List<LabBorrow> listBorrowing();
}
