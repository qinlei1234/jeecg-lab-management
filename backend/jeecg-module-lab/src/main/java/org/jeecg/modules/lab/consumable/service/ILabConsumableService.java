package org.jeecg.modules.lab.consumable.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.lab.consumable.entity.LabConsumable;

import java.util.List;

/**
 * @Description: 耗材台账 Service
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
public interface ILabConsumableService extends IService<LabConsumable> {

    /**
     * 查询全部在库状态的耗材（供下拉选择使用）
     *
     * @return 耗材列表
     */
    List<LabConsumable> listEnabled();

    /**
     * 入库：更新库存并写入流水，返回是否需要补货提示（不需要提示时返回 null）
     *
     * @param consumableId 耗材ID
     * @param num          入库数量
     * @param handlerName  经办人
     * @param remark       备注
     * @return 提示文本，无提示返回 null
     */
    String stockIn(String consumableId, Integer num, String handlerName, String remark);

    /**
     * 领用：校验库存 -&gt; 扣减 -&gt; 写流水，num 超过库存时抛 JeecgBootException
     *
     * @param consumableId 耗材ID
     * @param num          领用数量
     * @param handlerName  领用人
     * @param roomId       关联实验室ID
     * @param remark       备注
     * @return 提示文本（如库存低于安全库存），无提示返回 null
     */
    String stockOut(String consumableId, Integer num, String handlerName, String roomId, String remark);

    /**
     * 查询当前库存低于安全库存的耗材（低库存预警）
     *
     * @return 低库存耗材列表
     */
    List<LabConsumable> listLowStock();
}
