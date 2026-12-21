package org.jeecg.modules.lab.inspection.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.lab.inspection.entity.LabInspection;

/**
 * @Description: 实验室巡检记录 Service
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
public interface ILabInspectionService extends IService<LabInspection> {

    /**
     * 新增巡检记录：自动生成巡检单号，缺省字段自动补值
     *
     * @return 生成的巡检单号
     */
    String saveMain(LabInspection inspection);
}
