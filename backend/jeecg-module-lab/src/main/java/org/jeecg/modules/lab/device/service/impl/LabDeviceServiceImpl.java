package org.jeecg.modules.lab.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.lab.device.entity.LabDevice;
import org.jeecg.modules.lab.device.mapper.LabDeviceMapper;
import org.jeecg.modules.lab.device.service.ILabDeviceService;
import org.jeecg.modules.lab.room.entity.LabRoom;
import org.jeecg.modules.lab.room.mapper.LabRoomMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 设备台账 Service 实现
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Service
public class LabDeviceServiceImpl extends ServiceImpl<LabDeviceMapper, LabDevice> implements ILabDeviceService {

    @Autowired
    private LabRoomMapper labRoomMapper;

    @Override
    public boolean save(LabDevice entity) {
        fillRoomName(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(LabDevice entity) {
        fillRoomName(entity);
        return super.updateById(entity);
    }

    @Override
    public List<LabDevice> listByRoom(String roomId) {
        LambdaQueryWrapper<LabDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LabDevice::getDeviceStatus, "1");
        if (oConvertUtils.isNotEmpty(roomId)) {
            wrapper.eq(LabDevice::getRoomId, roomId);
        }
        wrapper.orderByAsc(LabDevice::getDeviceCode);
        return this.list(wrapper);
    }

    /**
     * 服务端回填实验室名称：避免前端漏传导致冗余字段为空，保证列表展示完整。
     *
     * @param entity 设备实体
     */
    private void fillRoomName(LabDevice entity) {
        if (oConvertUtils.isNotEmpty(entity.getRoomId())) {
            LabRoom room = labRoomMapper.selectById(entity.getRoomId());
            if (room != null) {
                entity.setRoomName(room.getRoomName());
            }
        } else {
            entity.setRoomName(null);
        }
    }
}
