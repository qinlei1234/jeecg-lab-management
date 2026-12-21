package org.jeecg.modules.lab.hazard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.lab.hazard.entity.LabHazard;
import org.jeecg.modules.lab.hazard.mapper.LabHazardMapper;
import org.jeecg.modules.lab.hazard.service.ILabHazardService;
import org.jeecg.modules.lab.room.entity.LabRoom;
import org.jeecg.modules.lab.room.mapper.LabRoomMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @Description: 实验室隐患整改 Service 实现
 *              业务核心：隐患“登记 → 整改 → 复查销号”闭环流转 + 逾期自动标记
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Service
public class LabHazardServiceImpl extends ServiceImpl<LabHazardMapper, LabHazard> implements ILabHazardService {

    /** 未销号状态：待整改、整改中、待复查 */
    private static final List<String> PENDING_STATUS = Arrays.asList("1", "2", "3");

    @Autowired
    private LabRoomMapper labRoomMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveMain(LabHazard hazard) {
        if (oConvertUtils.isEmpty(hazard.getRoomId())) {
            throw new JeecgBootException("请选择隐患所属实验室！");
        }
        if (oConvertUtils.isEmpty(hazard.getHazardLevel())) {
            throw new JeecgBootException("请选择隐患等级！");
        }
        if (oConvertUtils.isEmpty(hazard.getHazardDesc())) {
            throw new JeecgBootException("请填写隐患描述！");
        }
        fillRoomName(hazard);
        // 隐患编号：HZ + 时间戳 + 3位随机数
        if (oConvertUtils.isEmpty(hazard.getHazardNo())) {
            hazard.setHazardNo(generateHazardNo());
        }
        // 状态默认“1 待整改”
        if (oConvertUtils.isEmpty(hazard.getHazardStatus())) {
            hazard.setHazardStatus("1");
        }
        // 逾期标记默认“0 否”，实际逾期由 refreshOverdue 统一刷新
        if (oConvertUtils.isEmpty(hazard.getOverdueFlag())) {
            hazard.setOverdueFlag("0");
        }
        baseMapper.insert(hazard);
        return hazard.getHazardNo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rectify(String id, String rectifyDesc) {
        LabHazard hazard = this.getById(id);
        if (hazard == null) {
            throw new JeecgBootException("隐患记录不存在或已被删除！");
        }
        if (!"1".equals(hazard.getHazardStatus()) && !"2".equals(hazard.getHazardStatus())) {
            throw new JeecgBootException("只有【待整改】或【整改中】状态的隐患才能提交整改！");
        }
        if (oConvertUtils.isEmpty(rectifyDesc)) {
            throw new JeecgBootException("请填写整改说明");
        }
        hazard.setRectifyDesc(rectifyDesc);
        hazard.setRectifyTime(new Date());
        // 整改完成，进入待复查
        hazard.setHazardStatus("3");
        this.updateById(hazard);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void review(String id, String reviewResult, String reviewRemark) {
        LabHazard hazard = this.getById(id);
        if (hazard == null) {
            throw new JeecgBootException("隐患记录不存在或已被删除！");
        }
        if (!"3".equals(hazard.getHazardStatus())) {
            throw new JeecgBootException("只有【待复查】状态的隐患才能复查销号！");
        }
        if (!"1".equals(reviewResult) && !"2".equals(reviewResult)) {
            throw new JeecgBootException("复查结果只能为【通过】或【不通过】！");
        }
        if ("2".equals(reviewResult) && oConvertUtils.isEmpty(reviewRemark)) {
            throw new JeecgBootException("复查不通过必须填写意见");
        }
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        LambdaUpdateWrapper<LabHazard> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(LabHazard::getId, id)
                // 复查通过 → 已销号；复查不通过 → 退回整改中
                .set(LabHazard::getHazardStatus, "1".equals(reviewResult) ? "4" : "2")
                .set(LabHazard::getReviewPerson, user == null ? null : user.getRealname())
                .set(LabHazard::getReviewTime, new Date())
                .set(LabHazard::getReviewRemark, reviewRemark);
        if ("2".equals(reviewResult)) {
            // 复查不通过需要清空整改完成时间：实体更新会忽略 null 字段，必须用 set 强制置空
            updateWrapper.set(LabHazard::getRectifyTime, null);
        }
        this.update(updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int refreshOverdue() {
        LambdaUpdateWrapper<LabHazard> updateWrapper = new LambdaUpdateWrapper<>();
        // 整改期限已过且未销号（待整改/整改中）→ 逾期标记置“1”，重复执行结果一致
        updateWrapper.lt(LabHazard::getDeadline, new Date())
                .in(LabHazard::getHazardStatus, Arrays.asList("1", "2"))
                .set(LabHazard::getOverdueFlag, "1");
        return baseMapper.update(null, updateWrapper);
    }

    @Override
    public List<LabHazard> listPending() {
        QueryWrapper<LabHazard> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("hazard_status", PENDING_STATUS);
        // 等级降序（重大优先），同等级按整改期限由近到远
        queryWrapper.orderByDesc("hazard_level");
        queryWrapper.orderByAsc("deadline");
        return this.list(queryWrapper);
    }

    // ------------------------------------------------------------------ 私有方法

    /**
     * 服务端回填实验室名称，避免前端漏传导致列表名称缺失
     */
    private void fillRoomName(LabHazard hazard) {
        if (oConvertUtils.isNotEmpty(hazard.getRoomId())) {
            LabRoom room = labRoomMapper.selectById(hazard.getRoomId());
            if (room != null) {
                hazard.setRoomName(room.getRoomName());
            }
        }
    }

    /**
     * 生成隐患编号：HZ + 时间戳 + 3位随机数
     */
    private String generateHazardNo() {
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int random = (int) (Math.random() * 900) + 100;
        return "HZ" + time + random;
    }
}
