package org.jeecg.modules.lab.consumable.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.lab.consumable.entity.LabConsumable;
import org.jeecg.modules.lab.consumable.entity.LabConsumableRecord;
import org.jeecg.modules.lab.consumable.mapper.LabConsumableMapper;
import org.jeecg.modules.lab.consumable.mapper.LabConsumableRecordMapper;
import org.jeecg.modules.lab.consumable.service.ILabConsumableService;
import org.jeecg.modules.lab.room.entity.LabRoom;
import org.jeecg.modules.lab.room.mapper.LabRoomMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * @Description: 耗材台账 Service 实现
 *              业务核心：入库 / 领用的库存变更与流水一致性维护 + 低库存预警
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Service
public class LabConsumableServiceImpl extends ServiceImpl<LabConsumableMapper, LabConsumable> implements ILabConsumableService {

    /** 流水类型：入库 */
    private static final String RECORD_TYPE_IN = "1";

    /** 流水类型：领用 */
    private static final String RECORD_TYPE_OUT = "2";

    /** 领用后低库存提示文案 */
    private static final String LOW_STOCK_TIP = "库存已低于安全库存，建议补货";

    @Autowired
    private LabConsumableRecordMapper labConsumableRecordMapper;

    @Autowired
    private LabRoomMapper labRoomMapper;

    @Override
    public boolean save(LabConsumable entity) {
        normalize(entity);
        fillRoomName(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(LabConsumable entity) {
        normalize(entity);
        fillRoomName(entity);
        return super.updateById(entity);
    }

    @Override
    public List<LabConsumable> listEnabled() {
        LambdaQueryWrapper<LabConsumable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LabConsumable::getConsumableStatus, "1");
        wrapper.orderByAsc(LabConsumable::getConsumableCode);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String stockIn(String consumableId, Integer num, String handlerName, String remark) {
        if (oConvertUtils.isEmpty(handlerName)) {
            throw new JeecgBootException("经办人不能为空！");
        }
        if (num == null || num <= 0) {
            throw new JeecgBootException("入库数量必须大于0！");
        }
        LabConsumable consumable = this.getById(consumableId);
        if (consumable == null) {
            throw new JeecgBootException("耗材不存在或已被删除！");
        }
        int beforeNum = safeNum(consumable.getStockNum());
        int afterNum = beforeNum + num;
        // 只更新库存字段，避免覆盖其他并发修改的字段
        updateStockNum(consumable.getId(), afterNum);
        // 写入流水
        saveRecord(consumable, RECORD_TYPE_IN, num, beforeNum, afterNum, handlerName,
                consumable.getRoomId(), consumable.getRoomName(), remark);
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String stockOut(String consumableId, Integer num, String handlerName, String roomId, String remark) {
        if (oConvertUtils.isEmpty(handlerName)) {
            throw new JeecgBootException("领用人不能为空！");
        }
        if (num == null || num <= 0) {
            throw new JeecgBootException("领用数量必须大于0！");
        }
        LabConsumable consumable = this.getById(consumableId);
        if (consumable == null) {
            throw new JeecgBootException("耗材不存在或已被删除！");
        }
        int beforeNum = safeNum(consumable.getStockNum());
        if (num > beforeNum) {
            throw new JeecgBootException("库存不足，当前库存 " + beforeNum);
        }
        int afterNum = beforeNum - num;
        // 只更新库存字段，避免覆盖其他并发修改的字段
        updateStockNum(consumable.getId(), afterNum);
        // 关联实验室名称：优先取入参实验室，缺省回落到耗材存放实验室
        String recordRoomId = oConvertUtils.isNotEmpty(roomId) ? roomId : consumable.getRoomId();
        String recordRoomName = consumable.getRoomName();
        if (oConvertUtils.isNotEmpty(roomId) && !roomId.equals(consumable.getRoomId())) {
            LabRoom room = labRoomMapper.selectById(roomId);
            if (room != null) {
                recordRoomName = room.getRoomName();
            }
        }
        // 写入流水
        saveRecord(consumable, RECORD_TYPE_OUT, num, beforeNum, afterNum, handlerName,
                recordRoomId, recordRoomName, remark);
        // 领用后低于安全库存，返回补货提示
        if (afterNum < safeNum(consumable.getSafetyStock())) {
            return LOW_STOCK_TIP + "（" + consumable.getConsumableName() + "，当前库存 " + afterNum
                    + "，安全库存 " + safeNum(consumable.getSafetyStock()) + "）";
        }
        return null;
    }

    @Override
    public List<LabConsumable> listLowStock() {
        LambdaQueryWrapper<LabConsumable> wrapper = new LambdaQueryWrapper<>();
        // 仅取在库耗材：停用耗材不再参与补货预警
        wrapper.eq(LabConsumable::getConsumableStatus, "1");
        wrapper.apply("ifnull(stock_num, 0) < ifnull(safety_stock, 0)");
        wrapper.orderByAsc(LabConsumable::getConsumableCode);
        return this.list(wrapper);
    }

    // ------------------------------------------------------------------ 私有方法

    /**
     * 只更新库存字段（不影响其他字段，避免并发覆盖）
     *
     * @param consumableId 耗材ID
     * @param stockNum     更新后的库存
     */
    private void updateStockNum(String consumableId, int stockNum) {
        LambdaUpdateWrapper<LabConsumable> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(LabConsumable::getId, consumableId);
        wrapper.set(LabConsumable::getStockNum, stockNum);
        this.baseMapper.update(null, wrapper);
    }

    /**
     * 写入一条出入库流水
     *
     * @param consumable  耗材
     * @param recordType  类型：1入库 2领用
     * @param num         数量
     * @param beforeNum   操作前库存
     * @param afterNum    操作后库存
     * @param handlerName 经办人/领用人
     * @param roomId      关联实验室ID
     * @param roomName    关联实验室名称
     * @param remark      备注
     */
    private void saveRecord(LabConsumable consumable, String recordType, Integer num, Integer beforeNum,
                            Integer afterNum, String handlerName, String roomId, String roomName, String remark) {
        LabConsumableRecord record = new LabConsumableRecord();
        record.setConsumableId(consumable.getId());
        record.setConsumableName(consumable.getConsumableName());
        record.setRecordType(recordType);
        record.setNum(num);
        record.setBeforeNum(beforeNum);
        record.setAfterNum(afterNum);
        record.setHandlerName(handlerName);
        LoginUser user = getLoginUser();
        if (user != null) {
            record.setHandlerId(user.getId());
        }
        record.setRoomId(roomId);
        record.setRoomName(roomName);
        record.setRecordTime(new Date());
        record.setRemark(remark);
        labConsumableRecordMapper.insert(record);
    }

    /**
     * 服务端回填实验室名称：避免前端漏传导致冗余字段为空，保证列表展示完整。
     *
     * @param entity 耗材实体
     */
    private void fillRoomName(LabConsumable entity) {
        if (oConvertUtils.isNotEmpty(entity.getRoomId())) {
            LabRoom room = labRoomMapper.selectById(entity.getRoomId());
            if (room != null) {
                entity.setRoomName(room.getRoomName());
            }
        } else {
            entity.setRoomName(null);
        }
    }

    /**
     * 数量字段兜底：库存与安全库存为空时按 0 处理，避免空指针
     */
    private void normalize(LabConsumable entity) {
        if (entity.getStockNum() == null) {
            entity.setStockNum(0);
        }
        if (entity.getSafetyStock() == null) {
            entity.setSafetyStock(0);
        }
    }

    /**
     * 数值兜底
     */
    private int safeNum(Integer value) {
        return value == null ? 0 : value;
    }

    /**
     * 获取当前登录用户（无登录上下文时返回 null）
     */
    private LoginUser getLoginUser() {
        try {
            Object principal = SecurityUtils.getSubject().getPrincipal();
            return principal instanceof LoginUser ? (LoginUser) principal : null;
        } catch (Exception e) {
            return null;
        }
    }
}
