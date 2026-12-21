package org.jeecg.modules.lab.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.lab.booking.entity.LabBookingDevice;
import org.jeecg.modules.lab.booking.mapper.LabBookingDeviceMapper;
import org.jeecg.modules.lab.booking.service.ILabBookingDeviceService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 预约设备明细 Service 实现
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Service
public class LabBookingDeviceServiceImpl extends ServiceImpl<LabBookingDeviceMapper, LabBookingDevice>
        implements ILabBookingDeviceService {

    @Override
    public List<LabBookingDevice> selectByBookingId(String bookingId) {
        return this.list(new LambdaQueryWrapper<LabBookingDevice>()
                .eq(LabBookingDevice::getBookingId, bookingId));
    }

    @Override
    public void deleteByBookingId(String bookingId) {
        this.remove(new LambdaQueryWrapper<LabBookingDevice>()
                .eq(LabBookingDevice::getBookingId, bookingId));
    }
}
