package org.jeecg.modules.lab.inspection.controller;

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
import org.jeecg.modules.lab.inspection.entity.LabInspection;
import org.jeecg.modules.lab.inspection.service.ILabInspectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;

/**
 * @Description: 实验室安全巡检管理
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Slf4j
@Tag(name = "实验室安全巡检管理")
@RestController
@RequestMapping("/lab/inspection")
public class LabInspectionController extends JeecgController<LabInspection, ILabInspectionService> {

    @Autowired
    private ILabInspectionService labInspectionService;

    /**
     * 分页列表查询
     */
    @Operation(summary = "安全巡检-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "lab/inspection/index")
    public Result<?> queryPageList(LabInspection labInspection,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<LabInspection> queryWrapper = QueryGenerator.initQueryWrapper(labInspection, req.getParameterMap());
        queryWrapper.orderByDesc("inspect_time");
        Page<LabInspection> page = new Page<>(pageNo, pageSize);
        IPage<LabInspection> pageList = labInspectionService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 通过id查询巡检记录
     */
    @Operation(summary = "安全巡检-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        LabInspection labInspection = labInspectionService.getById(id);
        if (labInspection == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(labInspection);
    }

    /**
     * 新增巡检记录（自动生成巡检单号）
     */
    @AutoLog(value = "安全巡检-新增巡检记录")
    @Operation(summary = "安全巡检-新增巡检记录")
    @PostMapping(value = "/add")
    @RequiresPermissions("lab:inspection:add")
    public Result<?> add(@RequestBody LabInspection labInspection) {
        String inspectionNo = labInspectionService.saveMain(labInspection);
        return Result.OK("巡检记录登记成功，巡检单号：" + inspectionNo + "！");
    }

    /**
     * 编辑巡检记录
     */
    @AutoLog(value = "安全巡检-编辑巡检记录", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "安全巡检-编辑巡检记录")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    @RequiresPermissions("lab:inspection:edit")
    public Result<?> edit(@RequestBody LabInspection labInspection) {
        LabInspection old = labInspectionService.getById(labInspection.getId());
        if (old == null) {
            return Result.error("巡检记录不存在或已被删除！");
        }
        labInspectionService.updateById(labInspection);
        return Result.OK("编辑成功！");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "安全巡检-删除")
    @Operation(summary = "安全巡检-通过id删除")
    @DeleteMapping(value = "/delete")
    @RequiresPermissions("lab:inspection:delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        labInspectionService.removeById(id);
        return Result.OK("删除成功！");
    }

    /**
     * 批量删除
     */
    @AutoLog(value = "安全巡检-批量删除")
    @Operation(summary = "安全巡检-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    @RequiresPermissions("lab:inspection:delete")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        if (oConvertUtils.isEmpty(ids)) {
            return Result.error("参数为空！");
        }
        labInspectionService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 导出excel
     */
    @RequestMapping(value = "/exportXls")
    @RequiresPermissions("lab:inspection:exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LabInspection labInspection) {
        return super.exportXls(request, labInspection, LabInspection.class, "实验室巡检记录");
    }

    /**
     * 通过excel导入数据
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    @RequiresPermissions("lab:inspection:add")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LabInspection.class);
    }
}
