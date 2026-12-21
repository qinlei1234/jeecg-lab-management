package org.jeecg.modules.lab.room.controller;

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
import org.jeecg.modules.lab.room.entity.LabRoom;
import org.jeecg.modules.lab.room.service.ILabRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;

/**
 * @Description: 实验室台账
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Slf4j
@Tag(name = "实验室台账")
@RestController
@RequestMapping("/lab/room")
public class LabRoomController extends JeecgController<LabRoom, ILabRoomService> {

    @Autowired
    private ILabRoomService labRoomService;

    /**
     * 分页列表查询
     */
    @Operation(summary = "实验室台账-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "lab/room/index")
    public Result<?> queryPageList(LabRoom labRoom,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<LabRoom> queryWrapper = QueryGenerator.initQueryWrapper(labRoom, req.getParameterMap());
        queryWrapper.orderByAsc("room_code");
        Page<LabRoom> page = new Page<>(pageNo, pageSize);
        IPage<LabRoom> pageList = labRoomService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 下拉选择用的实验室列表（仅启用状态）
     */
    @Operation(summary = "实验室台账-查询启用实验室（下拉用）")
    @GetMapping(value = "/listAll")
    public Result<?> listAll() {
        return Result.OK(labRoomService.listEnabled());
    }

    /**
     * 新增
     */
    @AutoLog(value = "实验室台账-新增")
    @Operation(summary = "实验室台账-新增")
    @PostMapping(value = "/add")
    @RequiresPermissions("lab:room:add")
    public Result<?> add(@RequestBody LabRoom labRoom) {
        // 编号唯一性校验
        LambdaCheckResult check = checkRoomCode(labRoom);
        if (!check.pass) {
            return Result.error(check.message);
        }
        labRoomService.save(labRoom);
        return Result.OK("新增成功！");
    }

    /**
     * 编辑
     */
    @AutoLog(value = "实验室台账-编辑", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "实验室台账-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    @RequiresPermissions("lab:room:edit")
    public Result<?> edit(@RequestBody LabRoom labRoom) {
        LambdaCheckResult check = checkRoomCode(labRoom);
        if (!check.pass) {
            return Result.error(check.message);
        }
        labRoomService.updateById(labRoom);
        return Result.OK("编辑成功！");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "实验室台账-删除")
    @Operation(summary = "实验室台账-通过id删除")
    @DeleteMapping(value = "/delete")
    @RequiresPermissions("lab:room:delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        labRoomService.removeById(id);
        return Result.OK("删除成功！");
    }

    /**
     * 批量删除
     */
    @AutoLog(value = "实验室台账-批量删除")
    @Operation(summary = "实验室台账-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    @RequiresPermissions("lab:room:delete")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        if (oConvertUtils.isEmpty(ids)) {
            return Result.error("参数为空！");
        }
        labRoomService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "实验室台账-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        LabRoom labRoom = labRoomService.getById(id);
        if (labRoom == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(labRoom);
    }

    /**
     * 导出excel
     */
    @RequestMapping(value = "/exportXls")
    @RequiresPermissions("lab:room:exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LabRoom labRoom) {
        return super.exportXls(request, labRoom, LabRoom.class, "实验室台账");
    }

    /**
     * 通过excel导入数据
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    @RequiresPermissions("lab:room:add")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LabRoom.class);
    }

    /**
     * 实验室编号唯一性校验（同名校验，编辑时排除自身）
     */
    private LambdaCheckResult checkRoomCode(LabRoom labRoom) {
        if (oConvertUtils.isEmpty(labRoom.getRoomCode())) {
            return new LambdaCheckResult(false, "实验室编号不能为空！");
        }
        QueryWrapper<LabRoom> wrapper = new QueryWrapper<>();
        wrapper.eq("room_code", labRoom.getRoomCode());
        if (oConvertUtils.isNotEmpty(labRoom.getId())) {
            wrapper.ne("id", labRoom.getId());
        }
        if (labRoomService.count(wrapper) > 0) {
            return new LambdaCheckResult(false, "实验室编号【" + labRoom.getRoomCode() + "】已存在！");
        }
        return new LambdaCheckResult(true, null);
    }

    /**
     * 简易校验结果内部类
     */
    private static class LambdaCheckResult {
        private final boolean pass;
        private final String message;

        LambdaCheckResult(boolean pass, String message) {
            this.pass = pass;
            this.message = message;
        }
    }
}
