package org.jeecg.modules.lab.consumable.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.lab.consumable.entity.LabConsumableRecord;
import org.jeecg.modules.lab.consumable.mapper.LabConsumableRecordMapper;
import org.jeecg.modules.lab.consumable.service.ILabConsumableRecordService;
import org.springframework.stereotype.Service;

/**
 * @Description: 耗材出入库流水 Service 实现
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Service
public class LabConsumableRecordServiceImpl extends ServiceImpl<LabConsumableRecordMapper, LabConsumableRecord>
        implements ILabConsumableRecordService {
}
