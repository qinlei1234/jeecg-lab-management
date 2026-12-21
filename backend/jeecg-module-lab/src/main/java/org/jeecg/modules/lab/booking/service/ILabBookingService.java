package org.jeecg.modules.lab.booking.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.lab.booking.entity.LabBooking;
import org.jeecg.modules.lab.booking.entity.LabBookingDevice;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 实验室预约单 Service
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
public interface ILabBookingService extends IService<LabBooking> {

    /**
     * 新增预约单（主表 + 设备明细子表），含时段合法性校验与冲突检测
     */
    void saveMain(LabBooking labBooking, List<LabBookingDevice> deviceList);

    /**
     * 编辑预约单（主表 + 设备明细子表），含时段合法性校验与冲突检测
     */
    void updateMain(LabBooking labBooking, List<LabBookingDevice> deviceList);

    /**
     * 删除预约单及其设备明细
     */
    void delMain(String id);

    /**
     * 批量删除预约单及其设备明细
     */
    void delBatchMain(Collection<? extends Serializable> idList);

    /**
     * 预约时段冲突检测
     *
     * @return 存在冲突时返回冲突说明，无冲突返回 null
     */
    String checkConflict(LabBooking labBooking);

    /**
     * 预约审批（通过 / 驳回）
     *
     * @param id            预约单ID
     * @param bookingStatus 审批结果：1 通过，2 驳回
     * @param auditRemark   审批意见
     */
    void audit(String id, String bookingStatus, String auditRemark);
}
