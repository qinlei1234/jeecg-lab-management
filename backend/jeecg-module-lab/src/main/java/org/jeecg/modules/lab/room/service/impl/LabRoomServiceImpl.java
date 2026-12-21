package org.jeecg.modules.lab.room.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.lab.room.entity.LabRoom;
import org.jeecg.modules.lab.room.mapper.LabRoomMapper;
import org.jeecg.modules.lab.room.service.ILabRoomService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 实验室台账 Service 实现
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Service
public class LabRoomServiceImpl extends ServiceImpl<LabRoomMapper, LabRoom> implements ILabRoomService {

    @Override
    public List<LabRoom> listEnabled() {
        LambdaQueryWrapper<LabRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LabRoom::getRoomStatus, "1");
        wrapper.orderByAsc(LabRoom::getRoomCode);
        return this.list(wrapper);
    }
}
