package org.jeecg.modules.lab.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.lab.booking.entity.LabBooking;
import org.jeecg.modules.lab.booking.entity.LabBookingDevice;
import org.jeecg.modules.lab.booking.mapper.LabBookingDeviceMapper;
import org.jeecg.modules.lab.booking.mapper.LabBookingMapper;
import org.jeecg.modules.lab.booking.service.ILabBookingService;
import org.jeecg.modules.lab.room.entity.LabRoom;
import org.jeecg.modules.lab.room.mapper.LabRoomMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * @Description: 实验室预约单 Service 实现
 *              业务核心：预约时段冲突检测 + 多级审批状态流转 + 主子表一致性维护
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Service
public class LabBookingServiceImpl extends ServiceImpl<LabBookingMapper, LabBooking> implements ILabBookingService {

    /** 占用实验室时段的状态：待审核、已通过 */
    private static final List<String> OCCUPY_STATUS = Arrays.asList("0", "1");

    @Autowired
    private LabBookingDeviceMapper labBookingDeviceMapper;

    @Autowired
    private LabRoomMapper labRoomMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveMain(LabBooking labBooking, List<LabBookingDevice> deviceList) {
        validate(labBooking);
        fillRoomName(labBooking);
        if (oConvertUtils.isEmpty(labBooking.getBookingNo())) {
            labBooking.setBookingNo(generateBookingNo());
        }
        if (oConvertUtils.isEmpty(labBooking.getBookingStatus())) {
            labBooking.setBookingStatus("0");
        }
        baseMapper.insert(labBooking);
        saveDevices(labBooking.getId(), deviceList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMain(LabBooking labBooking, List<LabBookingDevice> deviceList) {
        validate(labBooking);
        fillRoomName(labBooking);
        baseMapper.updateById(labBooking);
        // 子表先删后插，保证与前端提交的数据一致
        labBookingDeviceMapper.delete(new LambdaQueryWrapper<LabBookingDevice>()
                .eq(LabBookingDevice::getBookingId, labBooking.getId()));
        saveDevices(labBooking.getId(), deviceList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delMain(String id) {
        labBookingDeviceMapper.delete(new LambdaQueryWrapper<LabBookingDevice>()
                .eq(LabBookingDevice::getBookingId, id));
        baseMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delBatchMain(Collection<? extends Serializable> idList) {
        for (Serializable id : idList) {
            delMain(id.toString());
        }
    }

    @Override
    public String checkConflict(LabBooking labBooking) {
        if (oConvertUtils.isEmpty(labBooking.getRoomId())
                || labBooking.getStartTime() == null || labBooking.getEndTime() == null) {
            return null;
        }
        // 冲突判定：存在同实验室、状态占用中、且时间区间相交的预约单
        // 相交条件：已有开始时间 < 本次结束时间 且 已有结束时间 > 本次开始时间
        LambdaQueryWrapper<LabBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LabBooking::getRoomId, labBooking.getRoomId())
                .in(LabBooking::getBookingStatus, OCCUPY_STATUS)
                .lt(LabBooking::getStartTime, labBooking.getEndTime())
                .gt(LabBooking::getEndTime, labBooking.getStartTime());
        if (oConvertUtils.isNotEmpty(labBooking.getId())) {
            wrapper.ne(LabBooking::getId, labBooking.getId());
        }
        List<LabBooking> conflicts = this.list(wrapper);
        // 注意：oConvertUtils.isNotEmpty 只判断 null 与空串，不能用于判断集合是否为空
        if (conflicts != null && !conflicts.isEmpty()) {
            LabBooking c = conflicts.get(0);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            return "该时段与已有预约冲突：" + c.getBookingNo() + "（"
                    + sdf.format(c.getStartTime()) + " ~ " + sdf.format(c.getEndTime())
                    + "，申请人：" + c.getApplicantName() + "），请调整使用时间或更换实验室。";
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(String id, String bookingStatus, String auditRemark) {
        LabBooking booking = this.getById(id);
        if (booking == null) {
            throw new JeecgBootException("预约单不存在或已被删除！");
        }
        if (!"0".equals(booking.getBookingStatus())) {
            throw new JeecgBootException("该预约单当前不是【待审核】状态，无法重复审批！");
        }
        if (!"1".equals(bookingStatus) && !"2".equals(bookingStatus)) {
            throw new JeecgBootException("审批结果只能为【通过】或【驳回】！");
        }
        if ("2".equals(bookingStatus) && oConvertUtils.isEmpty(auditRemark)) {
            throw new JeecgBootException("驳回时必须填写审批意见！");
        }
        // 审批通过前再次校验冲突，防止等待审批期间该时段已被占用
        if ("1".equals(bookingStatus)) {
            String conflict = checkConflict(booking);
            if (conflict != null) {
                throw new JeecgBootException("审批失败：" + conflict);
            }
        }
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        booking.setBookingStatus(bookingStatus);
        booking.setAuditRemark(auditRemark);
        booking.setAuditTime(new Date());
        if (user != null) {
            booking.setAuditorId(user.getId());
            booking.setAuditorName(user.getRealname());
        }
        this.updateById(booking);
    }

    // ------------------------------------------------------------------ 私有方法

    /**
     * 预约单合法性校验
     */
    private void validate(LabBooking booking) {
        if (oConvertUtils.isEmpty(booking.getRoomId())) {
            throw new JeecgBootException("请选择要预约的实验室！");
        }
        if (booking.getStartTime() == null || booking.getEndTime() == null) {
            throw new JeecgBootException("请选择使用开始时间与结束时间！");
        }
        if (!booking.getEndTime().after(booking.getStartTime())) {
            throw new JeecgBootException("使用结束时间必须晚于开始时间！");
        }
        String conflict = checkConflict(booking);
        if (conflict != null) {
            throw new JeecgBootException(conflict);
        }
    }

    /**
     * 服务端回填实验室名称，避免前端漏传
     */
    private void fillRoomName(LabBooking booking) {
        if (oConvertUtils.isNotEmpty(booking.getRoomId())) {
            LabRoom room = labRoomMapper.selectById(booking.getRoomId());
            if (room != null) {
                booking.setRoomName(room.getRoomName());
            }
        }
    }

    /**
     * 保存设备明细
     */
    private void saveDevices(String bookingId, List<LabBookingDevice> deviceList) {
        if (deviceList == null || deviceList.isEmpty()) {
            return;
        }
        for (LabBookingDevice device : deviceList) {
            device.setId(null);
            device.setBookingId(bookingId);
            if (device.getNum() == null) {
                device.setNum(1);
            }
            labBookingDeviceMapper.insert(device);
        }
    }

    /**
     * 生成预约单号：BK + 时间戳 + 3位随机数
     */
    private String generateBookingNo() {
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int random = (int) (Math.random() * 900) + 100;
        return "BK" + time + random;
    }
}
