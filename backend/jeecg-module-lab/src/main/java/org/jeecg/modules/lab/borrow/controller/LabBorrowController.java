package org.jeecg.modules.lab.borrow.controller;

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
import org.jeecg.modules.lab.borrow.entity.LabBorrow;
import org.jeecg.modules.lab.borrow.service.ILabBorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * @Description: 设备借用管理
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Slf4j
@Tag(name = "设备借用管理")
@RestController
@RequestMapping("/lab/borrow")
public class LabBorrowController extends JeecgController<LabBorrow, ILabBorrowService> {

    @Autowired
    private ILabBorrowService labBorrowService;

    /**
     * 分页列表查询（查询前先刷新一次逾期状态）
     */
    @Operation(summary = "设备借用-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "lab/borrow/index")
    public Result<?> queryPageList(LabBorrow labBorrow,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        // 每次列表查询前刷新逾期单据，保证状态与信用扣分实时
        labBorrowService.refreshOverdue();
        QueryWrapper<LabBorrow> queryWrapper = QueryGenerator.initQueryWrapper(labBorrow, req.getParameterMap());
        queryWrapper.orderByDesc("create_time");
        Page<LabBorrow> page = new Page<>(pageNo, pageSize);
        IPage<LabBorrow> pageList = labBorrowService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 查询所有"借用中"的单据（供看板/前端使用）
     */
    @Operation(summary = "设备借用-查询所有借用中的单据")
    @GetMapping(value = "/listBorrowing")
    public Result<?> listBorrowing() {
        return Result.OK(labBorrowService.listBorrowing());
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "设备借用-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        LabBorrow labBorrow = labBorrowService.getById(id);
        if (labBorrow == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(labBorrow);
    }

    /**
     * 新增借用（校验设备状态 + 自动生成单号 + 状态置借用中）
     */
    @AutoLog(value = "设备借用-新增")
    @Operation(summary = "设备借用-新增借用")
    @PostMapping(value = "/add")
    @RequiresPermissions("lab:borrow:add")
    public Result<?> add(@RequestBody LabBorrow labBorrow) {
        labBorrowService.saveMain(labBorrow);
        return Result.OK("设备借出登记成功！");
    }

    /**
     * 编辑借用
     */
    @AutoLog(value = "设备借用-编辑", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "设备借用-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    @RequiresPermissions("lab:borrow:edit")
    public Result<?> edit(@RequestBody LabBorrow labBorrow) {
        LabBorrow old = labBorrowService.getById(labBorrow.getId());
        if (old == null) {
            return Result.error("借用单不存在或已被删除！");
        }
        if (!"1".equals(old.getBorrowStatus()) && !"3".equals(old.getBorrowStatus())) {
            return Result.error("只有【借用中】或【已逾期】的借用单才允许修改！");
        }
        if (labBorrow.getBorrowTime() != null && labBorrow.getDueTime() != null
                && !labBorrow.getDueTime().after(labBorrow.getBorrowTime())) {
            return Result.error("应归还时间必须晚于借出时间！");
        }
        labBorrowService.updateById(labBorrow);
        return Result.OK("编辑成功！");
    }

    /**
     * 归还验收（更新归还信息 + 联动信用分）
     */
    @AutoLog(value = "设备借用-归还验收", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "设备借用-归还验收")
    @PostMapping(value = "/return")
    @RequiresPermissions("lab:borrow:return")
    public Result<?> returnDevice(@RequestParam(name = "id") String id,
                                  @RequestParam(name = "deviceCondition") String deviceCondition,
                                  @RequestParam(name = "damageRemark", required = false) String damageRemark,
                                  @RequestParam(name = "compensation", required = false) BigDecimal compensation,
                                  @RequestParam(name = "creditDeduct", required = false, defaultValue = "0") Integer creditDeduct,
                                  @RequestParam(name = "returnHandler", required = false) String returnHandler) {
        labBorrowService.returnDevice(id, deviceCondition, damageRemark, compensation, creditDeduct, returnHandler);
        if ("1".equals(deviceCondition)) {
            return Result.OK("归还验收完成，设备完好，已为借用人加信用分！");
        }
        return Result.OK("归还验收完成，已登记损坏赔偿并扣减信用分！");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "设备借用-删除")
    @Operation(summary = "设备借用-通过id删除")
    @DeleteMapping(value = "/delete")
    @RequiresPermissions("lab:borrow:delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        labBorrowService.removeById(id);
        return Result.OK("删除成功！");
    }

    /**
     * 批量删除
     */
    @AutoLog(value = "设备借用-批量删除")
    @Operation(summary = "设备借用-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    @RequiresPermissions("lab:borrow:delete")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        if (oConvertUtils.isEmpty(ids)) {
            return Result.error("参数为空！");
        }
        labBorrowService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 导出excel
     */
    @RequestMapping(value = "/exportXls")
    @RequiresPermissions("lab:borrow:exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LabBorrow labBorrow) {
        return super.exportXls(request, labBorrow, LabBorrow.class, "设备借用单");
    }

    /**
     * 通过excel导入数据
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    @RequiresPermissions("lab:borrow:add")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LabBorrow.class);
    }
}
