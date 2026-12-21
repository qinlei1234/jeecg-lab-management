package org.jeecg.modules.lab.consumable.controller;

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
import org.jeecg.modules.lab.consumable.entity.LabConsumable;
import org.jeecg.modules.lab.consumable.service.ILabConsumableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;

/**
 * @Description: 耗材台账
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Slf4j
@Tag(name = "耗材台账")
@RestController
@RequestMapping("/lab/consumable")
public class LabConsumableController extends JeecgController<LabConsumable, ILabConsumableService> {

    @Autowired
    private ILabConsumableService labConsumableService;

    /**
     * 分页列表查询
     */
    @Operation(summary = "耗材台账-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "lab/consumable/index")
    public Result<?> queryPageList(LabConsumable labConsumable,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<LabConsumable> queryWrapper = QueryGenerator.initQueryWrapper(labConsumable, req.getParameterMap());
        queryWrapper.orderByAsc("consumable_code");
        Page<LabConsumable> page = new Page<>(pageNo, pageSize);
        IPage<LabConsumable> pageList = labConsumableService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 下拉选择用的耗材列表（仅在库状态）
     */
    @Operation(summary = "耗材台账-查询在库耗材（下拉用）")
    @GetMapping(value = "/listAll")
    public Result<?> listAll() {
        return Result.OK(labConsumableService.listEnabled());
    }

    /**
     * 新增
     */
    @AutoLog(value = "耗材台账-新增")
    @Operation(summary = "耗材台账-新增")
    @PostMapping(value = "/add")
    @RequiresPermissions("lab:consumable:add")
    public Result<?> add(@RequestBody LabConsumable labConsumable) {
        // 编号唯一性校验
        String err = checkConsumableCode(labConsumable);
        if (err != null) {
            return Result.error(err);
        }
        labConsumableService.save(labConsumable);
        return Result.OK("新增成功！");
    }

    /**
     * 编辑
     */
    @AutoLog(value = "耗材台账-编辑", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "耗材台账-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    @RequiresPermissions("lab:consumable:edit")
    public Result<?> edit(@RequestBody LabConsumable labConsumable) {
        String err = checkConsumableCode(labConsumable);
        if (err != null) {
            return Result.error(err);
        }
        // 库存只能通过「入库 / 领用」变更：编辑时忽略前端回传的库存值，避免覆盖并发库存变更
        labConsumable.setStockNum(null);
        labConsumableService.updateById(labConsumable);
        return Result.OK("编辑成功！");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "耗材台账-删除")
    @Operation(summary = "耗材台账-通过id删除")
    @DeleteMapping(value = "/delete")
    @RequiresPermissions("lab:consumable:delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        labConsumableService.removeById(id);
        return Result.OK("删除成功！");
    }

    /**
     * 批量删除
     */
    @AutoLog(value = "耗材台账-批量删除")
    @Operation(summary = "耗材台账-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    @RequiresPermissions("lab:consumable:delete")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        if (oConvertUtils.isEmpty(ids)) {
            return Result.error("参数为空！");
        }
        labConsumableService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "耗材台账-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        LabConsumable labConsumable = labConsumableService.getById(id);
        if (labConsumable == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(labConsumable);
    }

    /**
     * 入库：增加库存并写入流水
     */
    @AutoLog(value = "耗材台账-入库")
    @Operation(summary = "耗材台账-入库")
    @PostMapping(value = "/in")
    @RequiresPermissions("lab:consumable:in")
    public Result<?> stockIn(@RequestParam(name = "consumableId") String consumableId,
                             @RequestParam(name = "num") Integer num,
                             @RequestParam(name = "handlerName") String handlerName,
                             @RequestParam(name = "remark", required = false) String remark) {
        String tip = labConsumableService.stockIn(consumableId, num, handlerName, remark);
        if (tip != null) {
            return Result.OK(tip);
        }
        return Result.OK("入库成功！");
    }

    /**
     * 领用：校验并扣减库存，写入流水
     */
    @AutoLog(value = "耗材台账-领用")
    @Operation(summary = "耗材台账-领用")
    @PostMapping(value = "/out")
    @RequiresPermissions("lab:consumable:out")
    public Result<?> stockOut(@RequestParam(name = "consumableId") String consumableId,
                              @RequestParam(name = "num") Integer num,
                              @RequestParam(name = "handlerName") String handlerName,
                              @RequestParam(name = "roomId", required = false) String roomId,
                              @RequestParam(name = "remark", required = false) String remark) {
        String tip = labConsumableService.stockOut(consumableId, num, handlerName, roomId, remark);
        if (tip != null) {
            return Result.OK(tip);
        }
        return Result.OK("领用成功！");
    }

    /**
     * 低库存预警：查询当前库存小于安全库存的耗材
     */
    @Operation(summary = "耗材台账-低库存预警列表")
    @GetMapping(value = "/lowStock")
    public Result<?> lowStock() {
        return Result.OK(labConsumableService.listLowStock());
    }

    /**
     * 导出excel
     */
    @RequestMapping(value = "/exportXls")
    @RequiresPermissions("lab:consumable:exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LabConsumable labConsumable) {
        return super.exportXls(request, labConsumable, LabConsumable.class, "耗材台账");
    }

    /**
     * 通过excel导入数据
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    @RequiresPermissions("lab:consumable:add")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LabConsumable.class);
    }

    /**
     * 耗材编号唯一性校验（同名校验，编辑时排除自身）
     */
    private String checkConsumableCode(LabConsumable labConsumable) {
        if (oConvertUtils.isEmpty(labConsumable.getConsumableCode())) {
            return "耗材编号不能为空！";
        }
        if (oConvertUtils.isEmpty(labConsumable.getConsumableName())) {
            return "耗材名称不能为空！";
        }
        QueryWrapper<LabConsumable> wrapper = new QueryWrapper<>();
        wrapper.eq("consumable_code", labConsumable.getConsumableCode());
        if (oConvertUtils.isNotEmpty(labConsumable.getId())) {
            wrapper.ne("id", labConsumable.getId());
        }
        if (labConsumableService.count(wrapper) > 0) {
            return "耗材编号【" + labConsumable.getConsumableCode() + "】已存在！";
        }
        return null;
    }
}
