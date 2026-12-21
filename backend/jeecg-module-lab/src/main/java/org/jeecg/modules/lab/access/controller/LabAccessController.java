package org.jeecg.modules.lab.access.controller;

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
import org.jeecg.modules.lab.access.entity.LabAccess;
import org.jeecg.modules.lab.access.service.ILabAccessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;

/**
 * @Description: 实验室安全准入资格
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Slf4j
@Tag(name = "实验室安全准入资格")
@RestController
@RequestMapping("/lab/access")
public class LabAccessController extends JeecgController<LabAccess, ILabAccessService> {

    @Autowired
    private ILabAccessService labAccessService;

    /**
     * 分页列表查询
     */
    @Operation(summary = "准入资格-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "lab/access/index")
    public Result<?> queryPageList(LabAccess labAccess,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        // 查询前先刷新一遍过期资格，保证列表状态与真实有效期一致
        labAccessService.refreshExpired();
        QueryWrapper<LabAccess> queryWrapper = QueryGenerator.initQueryWrapper(labAccess, req.getParameterMap());
        queryWrapper.orderByDesc("create_time");
        Page<LabAccess> page = new Page<>(pageNo, pageSize);
        IPage<LabAccess> pageList = labAccessService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 准入校验：判断用户是否具备指定实验室的准入资格
     */
    @Operation(summary = "准入资格-准入校验")
    @GetMapping(value = "/check")
    public Result<?> check(@RequestParam(name = "userId") String userId,
                           @RequestParam(name = "roomId", required = false) String roomId) {
        if (oConvertUtils.isEmpty(userId)) {
            return Result.OK("用户ID不能为空", false);
        }
        // 自动刷新过期资格，保证校验依据准确
        labAccessService.refreshExpired();
        boolean hasAccess = labAccessService.checkAccess(userId, roomId);
        if (hasAccess) {
            return Result.OK("具备该实验室安全准入资格", true);
        }
        return Result.OK(describeRejectReason(userId, roomId), false);
    }

    /**
     * 即将到期资格：返回 30 天内到期的有效资格列表
     */
    @Operation(summary = "准入资格-即将到期资格")
    @GetMapping(value = "/expiring")
    public Result<?> expiring() {
        return Result.OK(labAccessService.listExpiring());
    }

    /**
     * 新增
     */
    @AutoLog(value = "准入资格-新增")
    @Operation(summary = "准入资格-新增")
    @PostMapping(value = "/add")
    @RequiresPermissions("lab:access:add")
    public Result<?> add(@RequestBody LabAccess labAccess) {
        labAccessService.saveMain(labAccess);
        return Result.OK("新增成功！");
    }

    /**
     * 编辑
     */
    @AutoLog(value = "准入资格-编辑", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "准入资格-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    @RequiresPermissions("lab:access:edit")
    public Result<?> edit(@RequestBody LabAccess labAccess) {
        if (oConvertUtils.isEmpty(labAccess.getId())) {
            return Result.error("主键ID不能为空！");
        }
        labAccessService.saveMain(labAccess);
        return Result.OK("编辑成功！");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "准入资格-删除")
    @Operation(summary = "准入资格-通过id删除")
    @DeleteMapping(value = "/delete")
    @RequiresPermissions("lab:access:delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        labAccessService.removeById(id);
        return Result.OK("删除成功！");
    }

    /**
     * 批量删除
     */
    @AutoLog(value = "准入资格-批量删除")
    @Operation(summary = "准入资格-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    @RequiresPermissions("lab:access:delete")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        if (oConvertUtils.isEmpty(ids)) {
            return Result.error("参数为空！");
        }
        labAccessService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "准入资格-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        LabAccess labAccess = labAccessService.getById(id);
        if (labAccess == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(labAccess);
    }

    /**
     * 导出excel
     */
    @RequestMapping(value = "/exportXls")
    @RequiresPermissions("lab:access:exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LabAccess labAccess) {
        return super.exportXls(request, labAccess, LabAccess.class, "实验室安全准入资格");
    }

    /**
     * 通过excel导入数据
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    @RequiresPermissions("lab:access:add")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LabAccess.class);
    }

    /**
     * 生成准入校验不通过的原因说明（仅用于提示，不改变校验结果）
     */
    private String describeRejectReason(String userId, String roomId) {
        QueryWrapper<LabAccess> historyWrapper = new QueryWrapper<>();
        historyWrapper.eq("user_id", userId);
        if (labAccessService.count(historyWrapper) == 0) {
            return "未参加安全考试，暂无准入资格";
        }
        QueryWrapper<LabAccess> validWrapper = new QueryWrapper<>();
        validWrapper.eq("user_id", userId);
        validWrapper.eq("access_status", "1");
        if (labAccessService.count(validWrapper) == 0) {
            return "资格已过期或已失效，请重新参加安全考试";
        }
        QueryWrapper<LabAccess> roomWrapper = new QueryWrapper<>();
        roomWrapper.eq("user_id", userId);
        roomWrapper.eq("access_status", "1");
        roomWrapper.eq("room_id", roomId);
        if (labAccessService.count(roomWrapper) == 0) {
            return "未获得该实验室的准入资格";
        }
        return "准入等级不足";
    }
}
