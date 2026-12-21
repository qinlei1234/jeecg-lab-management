package org.jeecg.modules.lab.borrow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.lab.borrow.entity.LabBorrow;
import org.jeecg.modules.lab.borrow.mapper.LabBorrowMapper;
import org.jeecg.modules.lab.borrow.service.ILabBorrowService;
import org.jeecg.modules.lab.credit.service.ILabCreditRecordService;
import org.jeecg.modules.lab.device.entity.LabDevice;
import org.jeecg.modules.lab.device.mapper.LabDeviceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * @Description: 设备借用单 Service 实现
 *              业务核心：借出登记（设备状态校验 + 单号生成）+ 归还验收（完好性判定 + 信用分联动）+ 逾期刷新
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Service
public class LabBorrowServiceImpl extends ServiceImpl<LabBorrowMapper, LabBorrow> implements ILabBorrowService {

    /** 借用中 */
    private static final String STATUS_BORROWING = "1";

    /** 已归还 */
    private static final String STATUS_RETURNED = "2";

    /** 已逾期 */
    private static final String STATUS_OVERDUE = "3";

    /** 损坏赔偿 */
    private static final String STATUS_DAMAGED = "4";

    /** 设备状态：正常 */
    private static final String DEVICE_STATUS_NORMAL = "1";

    /** 归还完好性：完好 */
    private static final String CONDITION_GOOD = "1";

    /** 归还完好性：损坏 */
    private static final String CONDITION_DAMAGED = "2";

    /** 归还完好性：缺失 */
    private static final String CONDITION_MISSING = "3";

    /** 逾期扣分分值 */
    private static final int OVERDUE_DEDUCT_SCORE = -5;

    /** 按时归还加分分值 */
    private static final int ON_TIME_ADD_SCORE = 5;

    /** 信用业务类型：逾期未还 */
    private static final String CREDIT_BIZ_OVERDUE = "1";

    /** 信用业务类型：损坏赔偿 */
    private static final String CREDIT_BIZ_DAMAGE = "2";

    /** 信用业务类型：按时归还 */
    private static final String CREDIT_BIZ_ON_TIME = "5";

    @Autowired
    private LabDeviceMapper labDeviceMapper;

    @Autowired
    private ILabCreditRecordService labCreditRecordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveMain(LabBorrow labBorrow) {
        if (oConvertUtils.isEmpty(labBorrow.getDeviceId())) {
            throw new JeecgBootException("请选择要借用的设备！");
        }
        // 设备必须存在
        LabDevice device = labDeviceMapper.selectById(labBorrow.getDeviceId());
        if (device == null) {
            throw new JeecgBootException("设备不存在");
        }
        // 设备必须处于正常状态才允许借出
        if (!DEVICE_STATUS_NORMAL.equals(device.getDeviceStatus())) {
            throw new JeecgBootException("该设备当前状态不可借用（仅正常状态设备可借出）！");
        }
        if (labBorrow.getBorrowTime() == null || labBorrow.getDueTime() == null) {
            throw new JeecgBootException("请选择借出时间与应归还时间！");
        }
        if (!labBorrow.getDueTime().after(labBorrow.getBorrowTime())) {
            throw new JeecgBootException("应归还时间必须晚于借出时间！");
        }
        // 服务端回填设备信息与所属实验室，不信任前端传值
        labBorrow.setDeviceName(device.getDeviceName());
        labBorrow.setDeviceCode(device.getDeviceCode());
        labBorrow.setRoomId(device.getRoomId());
        labBorrow.setRoomName(device.getRoomName());
        if (oConvertUtils.isEmpty(labBorrow.getBorrowNo())) {
            labBorrow.setBorrowNo(generateBorrowNo());
        }
        // 新增单据一律置为"借用中"
        labBorrow.setBorrowStatus(STATUS_BORROWING);
        labBorrow.setReturnTime(null);
        labBorrow.setDeviceCondition(null);
        labBorrow.setDamageRemark(null);
        labBorrow.setCompensation(null);
        labBorrow.setCreditDeduct(0);
        labBorrow.setReturnHandler(null);
        baseMapper.insert(labBorrow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnDevice(String id, String deviceCondition, String damageRemark, BigDecimal compensation,
                             Integer creditDeduct, String returnHandler) {
        LabBorrow borrow = this.getById(id);
        if (borrow == null) {
            throw new JeecgBootException("借用单不存在或已被删除！");
        }
        // 仅"借用中"、"已逾期"的单据可归还，避免重复归还
        if (!STATUS_BORROWING.equals(borrow.getBorrowStatus()) && !STATUS_OVERDUE.equals(borrow.getBorrowStatus())) {
            throw new JeecgBootException("该借用单当前状态不可归还（已归还或已赔偿），请勿重复归还！");
        }
        if (oConvertUtils.isEmpty(deviceCondition)) {
            throw new JeecgBootException("请选择归还完好性！");
        }
        boolean damaged = CONDITION_DAMAGED.equals(deviceCondition) || CONDITION_MISSING.equals(deviceCondition);
        // 损坏或缺失必须说明原因
        if (damaged && oConvertUtils.isEmpty(damageRemark)) {
            throw new JeecgBootException("设备存在损坏或缺失时，必须填写损坏/缺失说明！");
        }
        int deduct = creditDeduct == null ? 0 : creditDeduct;
        if (deduct < 0) {
            deduct = 0;
        }
        borrow.setReturnTime(new Date());
        borrow.setDeviceCondition(deviceCondition);
        borrow.setReturnHandler(returnHandler);
        if (damaged) {
            // 损坏赔偿
            borrow.setBorrowStatus(STATUS_DAMAGED);
            borrow.setDamageRemark(damageRemark);
            borrow.setCompensation(compensation);
            borrow.setCreditDeduct(deduct);
            // 按前端传入的扣减分值写入信用记录（无扣减则不写 0 分记录之外的流水）
            labCreditRecordService.addCredit(borrow.getBorrowerId(), borrow.getBorrowerName(), -deduct,
                    CREDIT_BIZ_DAMAGE, id, "归还损坏/缺失：" + borrow.getDeviceName());
        } else {
            // 完好归还
            borrow.setBorrowStatus(STATUS_RETURNED);
            borrow.setDamageRemark(null);
            borrow.setCompensation(null);
            borrow.setCreditDeduct(0);
            labCreditRecordService.addCredit(borrow.getBorrowerId(), borrow.getBorrowerName(), ON_TIME_ADD_SCORE,
                    CREDIT_BIZ_ON_TIME, id, "按时归还" + borrow.getDeviceName());
        }
        this.updateById(borrow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int refreshOverdue() {
        // 借用中 且 已过应归还时间
        LambdaQueryWrapper<LabBorrow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LabBorrow::getBorrowStatus, STATUS_BORROWING)
                .lt(LabBorrow::getDueTime, new Date());
        List<LabBorrow> overdueList = this.list(wrapper);
        // 注意：oConvertUtils.isNotEmpty 只判断 null 与空串，不能用于判断集合是否为空
        if (overdueList == null || overdueList.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (LabBorrow borrow : overdueList) {
            borrow.setBorrowStatus(STATUS_OVERDUE);
            this.updateById(borrow);
            count++;
            // 同一张借用单只扣一次信用分：先查是否已有该单据的信用记录
            if (!labCreditRecordService.existsByBiz(CREDIT_BIZ_OVERDUE, borrow.getId())) {
                labCreditRecordService.addCredit(borrow.getBorrowerId(), borrow.getBorrowerName(), OVERDUE_DEDUCT_SCORE,
                        CREDIT_BIZ_OVERDUE, borrow.getId(), "借用设备逾期未归还：" + borrow.getDeviceName());
            }
        }
        return count;
    }

    @Override
    public List<LabBorrow> listBorrowing() {
        LambdaQueryWrapper<LabBorrow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LabBorrow::getBorrowStatus, STATUS_BORROWING)
                .orderByAsc(LabBorrow::getDueTime);
        return this.list(wrapper);
    }

    // ------------------------------------------------------------------ 私有方法

    /**
     * 生成借用单号：BR + 时间戳 + 3位随机数
     */
    private String generateBorrowNo() {
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int random = (int) (Math.random() * 900) + 100;
        return "BR" + time + random;
    }
}
