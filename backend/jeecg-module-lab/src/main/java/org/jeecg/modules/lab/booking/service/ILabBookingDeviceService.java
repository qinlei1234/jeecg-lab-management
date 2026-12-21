package org.jeecg.modules.lab.booking.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.lab.booking.entity.LabBookingDevice;

import java.util.List;

/**
 * @Description: 预约设备明细 Service
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
public interface ILabBookingDeviceService extends IService<LabBookingDevice> {

    /**
     * 按预约单ID查询设备明细
     */
    List<LabBookingDevice> selectByBookingId(String bookingId);

    /**
     * 按预约单ID删除设备明细
     */
    void deleteByBookingId(String bookingId);
}
