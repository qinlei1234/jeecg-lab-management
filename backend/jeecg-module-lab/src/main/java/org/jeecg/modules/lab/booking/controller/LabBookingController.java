package org.jeecg.modules.lab.booking.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.lab.booking.entity.LabBooking;
import org.jeecg.modules.lab.booking.service.ILabBookingDeviceService;
import org.jeecg.modules.lab.booking.service.ILabBookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;

/**
 * @Description: 实验室预约管理
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Slf4j
@Tag(name = "实验室预约管理")
@RestController
@RequestMapping("/lab/booking")
public class LabBookingController extends JeecgController<LabBooking, ILabBookingService> {

    @Autowired
    private ILabBookingService labBookingService;

    @Autowired
    private ILabBookingDeviceService labBookingDeviceService;

    /**
     * 分页列表查询
     */
    @Operation(summary = "预约管理-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "lab/booking/index")
    public Result<?> queryPageList(LabBooking labBooking,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<LabBooking> queryWrapper = QueryGenerator.initQueryWrapper(labBooking, req.getParameterMap());
        queryWrapper.orderByDesc("create_time");
        Page<LabBooking> page = new Page<>(pageNo, pageSize);
        IPage<LabBooking> pageList = labBookingService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 通过id查询预约单（含设备明细）
     */
    @Operation(summary = "预约管理-通过id查询（含设备明细）")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        LabBooking labBooking = labBookingService.getById(id);
        if (labBooking == null) {
            return Result.error("未找到对应数据");
        }
        labBooking.setDeviceList(labBookingDeviceService.selectByBookingId(id));
        return Result.OK(labBooking);
    }

    /**
     * 查询预约单的设备明细
     */
    @Operation(summary = "预约管理-查询设备明细")
    @GetMapping(value = "/queryDeviceByBookingId")
    public Result<?> queryDeviceByBookingId(@RequestParam(name = "bookingId") String bookingId) {
        return Result.OK(labBookingDeviceService.selectByBookingId(bookingId));
    }

    /**
     * 时段冲突预检（提交前调用，给用户友好提示）
     */
    @Operation(summary = "预约管理-时段冲突预检")
    @PostMapping(value = "/checkConflict")
    public Result<?> checkConflict(@RequestBody LabBooking labBooking) {
        String conflict = labBookingService.checkConflict(labBooking);
        if (conflict == null) {
            return Result.OK("该时段可用！");
        }
        return Result.error(conflict);
    }

    /**
     * 新增预约（含设备明细）
     */
    @AutoLog(value = "预约管理-新增预约")
    @Operation(summary = "预约管理-新增预约")
    @PostMapping(value = "/add")
    @RequiresPermissions("lab:booking:add")
    public Result<?> add(@RequestBody LabBooking labBooking) {
        labBookingService.saveMain(labBooking, labBooking.getDeviceList());
        return Result.OK("预约申请提交成功，等待管理员审批！");
    }

    /**
     * 编辑预约（含设备明细）
     */
    @AutoLog(value = "预约管理-编辑预约", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "预约管理-编辑预约")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    @RequiresPermissions("lab:booking:edit")
    public Result<?> edit(@RequestBody LabBooking labBooking) {
        LabBooking old = labBookingService.getById(labBooking.getId());
        if (old == null) {
            return Result.error("预约单不存在或已被删除！");
        }
        if (!"0".equals(old.getBookingStatus())) {
            return Result.error("只有【待审核】状态的预约单才允许修改！");
        }
        labBookingService.updateMain(labBooking, labBooking.getDeviceList());
        return Result.OK("编辑成功！");
    }

    /**
     * 审批预约（通过 / 驳回）
     */
    @AutoLog(value = "预约管理-审批", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "预约管理-审批")
    @PostMapping(value = "/audit")
    @RequiresPermissions("lab:booking:audit")
    public Result<?> audit(@RequestParam(name = "id") String id,
                           @RequestParam(name = "bookingStatus") String bookingStatus,
                           @RequestParam(name = "auditRemark", required = false) String auditRemark) {
        labBookingService.audit(id, bookingStatus, auditRemark);
        return Result.OK("1".equals(bookingStatus) ? "审批通过！" : "已驳回！");
    }

    /**
     * 取消预约（申请人自行取消）
     */
    @AutoLog(value = "预约管理-取消预约", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "预约管理-取消预约")
    @PostMapping(value = "/cancel")
    @RequiresPermissions("lab:booking:edit")
    public Result<?> cancel(@RequestParam(name = "id") String id,
                            @RequestParam(name = "remark", required = false) String remark) {
        LabBooking booking = labBookingService.getById(id);
        if (booking == null) {
            return Result.error("预约单不存在或已被删除！");
        }
        if (!"0".equals(booking.getBookingStatus()) && !"1".equals(booking.getBookingStatus())) {
            return Result.error("只有【待审核】或【已通过】的预约单可以取消！");
        }
        booking.setBookingStatus("3");
        if (oConvertUtils.isNotEmpty(remark)) {
            booking.setRemark(remark);
        }
        labBookingService.updateById(booking);
        return Result.OK("已取消预约，该时段已释放！");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "预约管理-删除")
    @Operation(summary = "预约管理-通过id删除")
    @DeleteMapping(value = "/delete")
    @RequiresPermissions("lab:booking:delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        labBookingService.delMain(id);
        return Result.OK("删除成功！");
    }

    /**
     * 批量删除
     */
    @AutoLog(value = "预约管理-批量删除")
    @Operation(summary = "预约管理-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    @RequiresPermissions("lab:booking:delete")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        if (oConvertUtils.isEmpty(ids)) {
            return Result.error("参数为空！");
        }
        labBookingService.delBatchMain(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 导出excel
     */
    @RequestMapping(value = "/exportXls")
    @RequiresPermissions("lab:booking:exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LabBooking labBooking) {
        return super.exportXls(request, labBooking, LabBooking.class, "实验室预约单");
    }

    /**
     * 通过excel导入数据
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    @RequiresPermissions("lab:booking:add")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LabBooking.class);
    }
}
