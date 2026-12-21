package org.jeecg.modules.lab.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.lab.device.entity.LabDevice;

import java.util.List;

/**
 * @Description: 设备台账 Service
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
public interface ILabDeviceService extends IService<LabDevice> {

    /**
     * 按实验室查询可用设备（状态为正常）
     *
     * @param roomId 实验室ID，可为空（为空则查询全部）
     * @return 设备列表
     */
    List<LabDevice> listByRoom(String roomId);
}
