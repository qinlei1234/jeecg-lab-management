package org.jeecg.modules.lab.inspection.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.lab.inspection.entity.LabInspection;
import org.jeecg.modules.lab.inspection.mapper.LabInspectionMapper;
import org.jeecg.modules.lab.inspection.service.ILabInspectionService;
import org.jeecg.modules.lab.room.entity.LabRoom;
import org.jeecg.modules.lab.room.mapper.LabRoomMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @Description: 实验室巡检记录 Service 实现
 *              业务核心：巡检单号自动生成 + 巡检人自动补全
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Service
public class LabInspectionServiceImpl extends ServiceImpl<LabInspectionMapper, LabInspection> implements ILabInspectionService {

    @Autowired
    private LabRoomMapper labRoomMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveMain(LabInspection inspection) {
        if (oConvertUtils.isEmpty(inspection.getRoomId())) {
            throw new JeecgBootException("请选择被巡检的实验室！");
        }
        fillRoomName(inspection);
        // 巡检单号：IN + 时间戳 + 3位随机数
        if (oConvertUtils.isEmpty(inspection.getInspectionNo())) {
            inspection.setInspectionNo(generateInspectionNo());
        }
        // 巡检时间为空则取当前时间
        if (inspection.getInspectTime() == null) {
            inspection.setInspectTime(new Date());
        }
        if (oConvertUtils.isEmpty(inspection.getInspectResult())) {
            inspection.setInspectResult("1");
        }
        // 巡检结果为“发现隐患”时也允许隐患数量为 0，由用户稍后单独登记隐患
        if (inspection.getHazardCount() == null) {
            inspection.setHazardCount(0);
        }
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (user != null) {
            if (oConvertUtils.isEmpty(inspection.getInspectorId())) {
                inspection.setInspectorId(user.getId());
            }
            // 巡检人为空则取登录用户姓名
            if (oConvertUtils.isEmpty(inspection.getInspectorName())) {
                inspection.setInspectorName(user.getRealname());
            }
        }
        baseMapper.insert(inspection);
        return inspection.getInspectionNo();
    }

    // ------------------------------------------------------------------ 私有方法

    /**
     * 服务端回填实验室名称，避免前端漏传导致列表名称缺失
     */
    private void fillRoomName(LabInspection inspection) {
        if (oConvertUtils.isNotEmpty(inspection.getRoomId())) {
            LabRoom room = labRoomMapper.selectById(inspection.getRoomId());
            if (room != null) {
                inspection.setRoomName(room.getRoomName());
            }
        }
    }

    /**
     * 生成巡检单号：IN + 时间戳 + 3位随机数
     */
    private String generateInspectionNo() {
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int random = (int) (Math.random() * 900) + 100;
        return "IN" + time + random;
    }
}
