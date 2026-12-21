package org.jeecg.modules.lab.hazard.controller;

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
import org.jeecg.modules.lab.hazard.entity.LabHazard;
import org.jeecg.modules.lab.hazard.service.ILabHazardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;

/**
 * @Description: 实验室隐患整改管理（登记 → 整改 → 复查销号闭环）
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Slf4j
@Tag(name = "实验室隐患整改管理")
@RestController
@RequestMapping("/lab/hazard")
public class LabHazardController extends JeecgController<LabHazard, ILabHazardService> {

    @Autowired
    private ILabHazardService labHazardService;

    /**
     * 分页列表查询（查询前先刷新逾期标记）
     */
    @Operation(summary = "隐患整改-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "lab/hazard/index")
    public Result<?> queryPageList(LabHazard labHazard,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        // 每次查询前刷新一次逾期标记，保证列表展示的逾期状态实时准确
        labHazardService.refreshOverdue();
        QueryWrapper<LabHazard> queryWrapper = QueryGenerator.initQueryWrapper(labHazard, req.getParameterMap());
        queryWrapper.orderByDesc("create_time");
        Page<LabHazard> page = new Page<>(pageNo, pageSize);
        IPage<LabHazard> pageList = labHazardService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 通过id查询隐患
     */
    @Operation(summary = "隐患整改-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        LabHazard labHazard = labHazardService.getById(id);
        if (labHazard == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(labHazard);
    }

    /**
     * 查询所有未销号隐患（按等级降序、期限升序）
     */
    @Operation(summary = "隐患整改-未销号隐患列表")
    @GetMapping(value = "/pending")
    public Result<?> pending() {
        return Result.OK(labHazardService.listPending());
    }

    /**
     * 登记隐患（自动生成隐患编号，状态默认待整改）
     */
    @AutoLog(value = "隐患整改-登记隐患")
    @Operation(summary = "隐患整改-登记隐患")
    @PostMapping(value = "/add")
    @RequiresPermissions("lab:hazard:add")
    public Result<?> add(@RequestBody LabHazard labHazard) {
        String hazardNo = labHazardService.saveMain(labHazard);
        return Result.OK("隐患登记成功，隐患编号：" + hazardNo + "！");
    }

    /**
     * 编辑隐患
     */
    @AutoLog(value = "隐患整改-编辑隐患", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "隐患整改-编辑隐患")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    @RequiresPermissions("lab:hazard:edit")
    public Result<?> edit(@RequestBody LabHazard labHazard) {
        LabHazard old = labHazardService.getById(labHazard.getId());
        if (old == null) {
            return Result.error("隐患记录不存在或已被删除！");
        }
        labHazardService.updateById(labHazard);
        return Result.OK("编辑成功！");
    }

    /**
     * 闭环核心接口：提交整改（待整改/整改中 → 待复查）
     */
    @AutoLog(value = "隐患整改-提交整改", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "隐患整改-提交整改")
    @PostMapping(value = "/rectify")
    @RequiresPermissions("lab:hazard:rectify")
    public Result<?> rectify(@RequestParam(name = "id") String id,
                             @RequestParam(name = "rectifyDesc") String rectifyDesc) {
        labHazardService.rectify(id, rectifyDesc);
        return Result.OK("整改已提交，等待复查销号！");
    }

    /**
     * 闭环核心接口：复查销号（待复查 → 已销号 / 退回整改中）
     */
    @AutoLog(value = "隐患整改-复查销号", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "隐患整改-复查销号")
    @PostMapping(value = "/review")
    @RequiresPermissions("lab:hazard:review")
    public Result<?> review(@RequestParam(name = "id") String id,
                            @RequestParam(name = "reviewResult") String reviewResult,
                            @RequestParam(name = "reviewRemark", required = false) String reviewRemark) {
        labHazardService.review(id, reviewResult, reviewRemark);
        return Result.OK("1".equals(reviewResult) ? "复查通过，隐患已销号！" : "复查不通过，已退回整改！");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "隐患整改-删除")
    @Operation(summary = "隐患整改-通过id删除")
    @DeleteMapping(value = "/delete")
    @RequiresPermissions("lab:hazard:delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        labHazardService.removeById(id);
        return Result.OK("删除成功！");
    }

    /**
     * 批量删除
     */
    @AutoLog(value = "隐患整改-批量删除")
    @Operation(summary = "隐患整改-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    @RequiresPermissions("lab:hazard:delete")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        if (oConvertUtils.isEmpty(ids)) {
            return Result.error("参数为空！");
        }
        labHazardService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 导出excel
     */
    @RequestMapping(value = "/exportXls")
    @RequiresPermissions("lab:hazard:exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LabHazard labHazard) {
        return super.exportXls(request, labHazard, LabHazard.class, "实验室隐患整改");
    }

    /**
     * 通过excel导入数据
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    @RequiresPermissions("lab:hazard:add")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LabHazard.class);
    }
}
