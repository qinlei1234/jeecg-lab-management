package org.jeecg.modules.lab.room.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.lab.room.entity.LabRoom;

import java.util.List;

/**
 * @Description: 实验室台账 Service
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
public interface ILabRoomService extends IService<LabRoom> {

    /**
     * 查询全部启用状态的实验室（供下拉选择使用）
     *
     * @return 实验室列表
     */
    List<LabRoom> listEnabled();
}
