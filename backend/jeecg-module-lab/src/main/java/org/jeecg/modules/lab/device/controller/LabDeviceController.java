package org.jeecg.modules.lab.device.controller;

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
import org.jeecg.modules.lab.device.entity.LabDevice;
import org.jeecg.modules.lab.device.service.ILabDeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;

/**
 * @Description: 设备台账
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Slf4j
@Tag(name = "设备台账")
@RestController
@RequestMapping("/lab/device")
public class LabDeviceController extends JeecgController<LabDevice, ILabDeviceService> {

    @Autowired
    private ILabDeviceService labDeviceService;

    /**
     * 分页列表查询
     */
    @Operation(summary = "设备台账-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "lab/device/index")
    public Result<?> queryPageList(LabDevice labDevice,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<LabDevice> queryWrapper = QueryGenerator.initQueryWrapper(labDevice, req.getParameterMap());
        queryWrapper.orderByAsc("device_code");
        Page<LabDevice> page = new Page<>(pageNo, pageSize);
        IPage<LabDevice> pageList = labDeviceService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 按实验室查询可用设备（预约表单选择设备时使用）
     */
    @Operation(summary = "设备台账-按实验室查询可用设备")
    @GetMapping(value = "/listByRoom")
    public Result<?> listByRoom(@RequestParam(name = "roomId", required = false) String roomId) {
        return Result.OK(labDeviceService.listByRoom(roomId));
    }

    /**
     * 新增
     */
    @AutoLog(value = "设备台账-新增")
    @Operation(summary = "设备台账-新增")
    @PostMapping(value = "/add")
    @RequiresPermissions("lab:device:add")
    public Result<?> add(@RequestBody LabDevice labDevice) {
        String err = checkDeviceCode(labDevice);
        if (err != null) {
            return Result.error(err);
        }
        labDeviceService.save(labDevice);
        return Result.OK("新增成功！");
    }

    /**
     * 编辑
     */
    @AutoLog(value = "设备台账-编辑", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "设备台账-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    @RequiresPermissions("lab:device:edit")
    public Result<?> edit(@RequestBody LabDevice labDevice) {
        String err = checkDeviceCode(labDevice);
        if (err != null) {
            return Result.error(err);
        }
        labDeviceService.updateById(labDevice);
        return Result.OK("编辑成功！");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "设备台账-删除")
    @Operation(summary = "设备台账-通过id删除")
    @DeleteMapping(value = "/delete")
    @RequiresPermissions("lab:device:delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        labDeviceService.removeById(id);
        return Result.OK("删除成功！");
    }

    /**
     * 批量删除
     */
    @AutoLog(value = "设备台账-批量删除")
    @Operation(summary = "设备台账-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    @RequiresPermissions("lab:device:delete")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        if (oConvertUtils.isEmpty(ids)) {
            return Result.error("参数为空！");
        }
        labDeviceService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "设备台账-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        LabDevice labDevice = labDeviceService.getById(id);
        if (labDevice == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(labDevice);
    }

    /**
     * 导出excel
     */
    @RequestMapping(value = "/exportXls")
    @RequiresPermissions("lab:device:exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LabDevice labDevice) {
        return super.exportXls(request, labDevice, LabDevice.class, "设备台账");
    }

    /**
     * 通过excel导入数据
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    @RequiresPermissions("lab:device:add")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LabDevice.class);
    }

    /**
     * 设备编号唯一性校验
     */
    private String checkDeviceCode(LabDevice labDevice) {
        if (oConvertUtils.isEmpty(labDevice.getDeviceCode())) {
            return "设备编号不能为空！";
        }
        QueryWrapper<LabDevice> wrapper = new QueryWrapper<>();
        wrapper.eq("device_code", labDevice.getDeviceCode());
        if (oConvertUtils.isNotEmpty(labDevice.getId())) {
            wrapper.ne("id", labDevice.getId());
        }
        if (labDeviceService.count(wrapper) > 0) {
            return "设备编号【" + labDevice.getDeviceCode() + "】已存在！";
        }
        return null;
    }
}
