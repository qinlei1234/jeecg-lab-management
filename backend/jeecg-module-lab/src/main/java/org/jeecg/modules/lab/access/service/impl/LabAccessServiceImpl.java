package org.jeecg.modules.lab.access.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.lab.access.entity.LabAccess;
import org.jeecg.modules.lab.access.mapper.LabAccessMapper;
import org.jeecg.modules.lab.access.service.ILabAccessService;
import org.jeecg.modules.lab.room.entity.LabRoom;
import org.jeecg.modules.lab.room.mapper.LabRoomMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * @Description: 实验室安全准入资格 Service 实现
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Service
public class LabAccessServiceImpl extends ServiceImpl<LabAccessMapper, LabAccess> implements ILabAccessService {

    @Autowired
    private LabRoomMapper labRoomMapper;

    /**
     * 新增或编辑准入资格
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveMain(LabAccess access) {
        checkAccessForm(access);
        fillRoomName(access);
        // 状态为空默认有效
        if (oConvertUtils.isEmpty(access.getAccessStatus())) {
            access.setAccessStatus("1");
        }
        if (oConvertUtils.isNotEmpty(access.getId())) {
            this.updateById(access);
        } else {
            this.save(access);
        }
        return access.getId();
    }

    @Override
    public boolean save(LabAccess entity) {
        checkAccessForm(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(LabAccess entity) {
        checkAccessForm(entity);
        fillRoomName(entity);
        return super.updateById(entity);
    }

    /**
     * 准入校验：有效资格 -> 未过期 -> 全院通用或指定实验室
     */
    @Override
    public boolean checkAccess(String userId, String roomId) {
        if (oConvertUtils.isEmpty(userId)) {
            return false;
        }
        LambdaQueryWrapper<LabAccess> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LabAccess::getUserId, userId);
        wrapper.eq(LabAccess::getAccessStatus, "1");
        List<LabAccess> list = this.list(wrapper);
        if (list == null || list.isEmpty()) {
            return false;
        }
        // 存在已过期的有效资格：刷新为失效，其余有效资格继续参与校验
        Date now = new Date();
        boolean expired = false;
        boolean match = false;
        for (LabAccess item : list) {
            Date expireTime = item.getExpireTime();
            if (expireTime != null && expireTime.before(now)) {
                expired = true;
                continue;
            }
            // 全院通用资格（roomId 为空）可准入任何实验室
            if (oConvertUtils.isEmpty(item.getRoomId())) {
                match = true;
                break;
            }
            if (oConvertUtils.isNotEmpty(roomId) && roomId.equals(item.getRoomId())) {
                match = true;
                break;
            }
        }
        if (!match && expired) {
            // 存在过期的有效资格但无可用资格，统一刷新一次过期状态
            refreshExpired();
        }
        return match;
    }

    /**
     * 查询 30 天内即将到期的有效资格
     */
    @Override
    public List<LabAccess> listExpiring() {
        Date now = new Date();
        Date limit = new Date(now.getTime() + 30L * 24 * 60 * 60 * 1000);
        LambdaQueryWrapper<LabAccess> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LabAccess::getAccessStatus, "1");
        wrapper.isNotNull(LabAccess::getExpireTime);
        wrapper.ge(LabAccess::getExpireTime, now);
        wrapper.le(LabAccess::getExpireTime, limit);
        wrapper.orderByAsc(LabAccess::getExpireTime);
        return this.list(wrapper);
    }

    /**
     * 把已过期但仍为有效状态的资格置为失效
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int refreshExpired() {
        LambdaUpdateWrapper<LabAccess> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(LabAccess::getAccessStatus, "1");
        wrapper.isNotNull(LabAccess::getExpireTime);
        wrapper.lt(LabAccess::getExpireTime, new Date());
        wrapper.set(LabAccess::getAccessStatus, "0");
        return this.baseMapper.update(null, wrapper);
    }

    /**
     * 服务端校验：用户姓名必填、成绩 0~100、有效期不早于考试时间
     *
     * @param access 准入资格实体
     */
    private void checkAccessForm(LabAccess access) {
        if (access == null) {
            throw new JeecgBootException("准入资格数据不能为空！");
        }
        if (oConvertUtils.isEmpty(access.getUserName())) {
            throw new JeecgBootException("用户姓名不能为空！");
        }
        Integer score = access.getExamScore();
        if (score != null && (score < 0 || score > 100)) {
            throw new JeecgBootException("考试成绩必须在 0~100 之间！");
        }
        Date examTime = access.getExamTime();
        Date expireTime = access.getExpireTime();
        if (examTime != null && expireTime != null && expireTime.before(examTime)) {
            throw new JeecgBootException("有效期不能早于考试时间！");
        }
    }

    /**
     * 服务端回填实验室名称：避免前端漏传导致冗余字段为空，保证列表展示完整。
     * roomId 为空时 roomName 一并置空，表示"全院通用"。
     *
     * @param entity 准入资格实体
     */
    private void fillRoomName(LabAccess entity) {
        if (oConvertUtils.isNotEmpty(entity.getRoomId())) {
            LabRoom room = labRoomMapper.selectById(entity.getRoomId());
            if (room != null) {
                entity.setRoomName(room.getRoomName());
            } else {
                // 实验室不存在时避免保留前端传入的脏名称
                entity.setRoomName(null);
            }
        } else {
            // roomId 为空（含前端传空串）时统一置空，表示"全院通用"
            entity.setRoomId(null);
            entity.setRoomName(null);
        }
    }
}
