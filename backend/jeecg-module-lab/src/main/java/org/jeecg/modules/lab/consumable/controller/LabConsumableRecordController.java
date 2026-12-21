package org.jeecg.modules.lab.consumable.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.lab.consumable.entity.LabConsumableRecord;
import org.jeecg.modules.lab.consumable.service.ILabConsumableRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

/**
 * @Description: 耗材出入库流水
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Slf4j
@Tag(name = "耗材出入库流水")
@RestController
@RequestMapping("/lab/consumableRecord")
public class LabConsumableRecordController extends JeecgController<LabConsumableRecord, ILabConsumableRecordService> {

    @Autowired
    private ILabConsumableRecordService labConsumableRecordService;

    /**
     * 分页列表查询（支持按 consumableId / recordType 过滤）
     */
    @Operation(summary = "耗材流水-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "lab/consumable/index")
    public Result<?> queryPageList(LabConsumableRecord labConsumableRecord,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<LabConsumableRecord> queryWrapper = QueryGenerator.initQueryWrapper(labConsumableRecord, req.getParameterMap());
        queryWrapper.orderByDesc("record_time");
        Page<LabConsumableRecord> page = new Page<>(pageNo, pageSize);
        IPage<LabConsumableRecord> pageList = labConsumableRecordService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "耗材流水-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        LabConsumableRecord labConsumableRecord = labConsumableRecordService.getById(id);
        if (labConsumableRecord == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(labConsumableRecord);
    }

    /**
     * 导出excel
     */
    @RequestMapping(value = "/exportXls")
    @RequiresPermissions("lab:consumable:exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LabConsumableRecord labConsumableRecord) {
        return super.exportXls(request, labConsumableRecord, LabConsumableRecord.class, "耗材出入库流水");
    }
}
