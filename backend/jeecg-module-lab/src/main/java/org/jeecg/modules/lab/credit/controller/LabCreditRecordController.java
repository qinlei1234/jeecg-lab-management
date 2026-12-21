package org.jeecg.modules.lab.credit.controller;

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
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.lab.credit.entity.LabCreditRecord;
import org.jeecg.modules.lab.credit.service.ILabCreditRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 用户信用分与违规记录
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
@Slf4j
@Tag(name = "用户信用分")
@RestController
@RequestMapping("/lab/credit")
public class LabCreditRecordController extends JeecgController<LabCreditRecord, ILabCreditRecordService> {

    @Autowired
    private ILabCreditRecordService labCreditRecordService;

    /**
     * 分页列表查询
     */
    @Operation(summary = "信用记录-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "lab/credit/index")
    public Result<?> queryPageList(LabCreditRecord labCreditRecord,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<LabCreditRecord> queryWrapper = QueryGenerator.initQueryWrapper(labCreditRecord, req.getParameterMap());
        queryWrapper.orderByDesc("record_time");
        Page<LabCreditRecord> page = new Page<>(pageNo, pageSize);
        IPage<LabCreditRecord> pageList = labCreditRecordService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 查询某用户当前信用分与等级
     */
    @Operation(summary = "信用记录-查询用户当前信用分")
    @GetMapping(value = "/score")
    public Result<?> score(@RequestParam(name = "userId") String userId,
                           @RequestParam(name = "userName", required = false) String userName) {
        int score = labCreditRecordService.getScore(userId);
        Map<String, Object> data = new HashMap<>(4);
        data.put("userId", userId);
        data.put("userName", userName);
        data.put("score", score);
        data.put("level", labCreditRecordService.getScoreLevel(score));
        return Result.OK(data);
    }

    /**
     * 用户信用分排行（升序，用于识别信用风险用户）
     */
    @Operation(summary = "信用记录-用户信用分排行")
    @GetMapping(value = "/ranking")
    public Result<?> ranking() {
        return Result.OK(labCreditRecordService.scoreRanking());
    }

    /**
     * 新增（人工调整信用分）
     */
    @AutoLog(value = "信用记录-新增")
    @Operation(summary = "信用记录-新增")
    @PostMapping(value = "/add")
    @RequiresPermissions("lab:credit:add")
    public Result<?> add(@RequestBody LabCreditRecord labCreditRecord) {
        if (oConvertUtils.isEmpty(labCreditRecord.getUserName())) {
            return Result.error("用户姓名不能为空！");
        }
        if (labCreditRecord.getChangeScore() == null) {
            return Result.error("分值变动不能为空！");
        }
        // 统一走 addCredit，保证分值口径与 score_after 计算一致
        labCreditRecordService.addCredit(labCreditRecord.getUserId(), labCreditRecord.getUserName(),
                labCreditRecord.getChangeScore(), labCreditRecord.getBizType(),
                labCreditRecord.getBizId(), labCreditRecord.getReason());
        return Result.OK("新增成功！");
    }

    /**
     * 编辑
     */
    @AutoLog(value = "信用记录-编辑")
    @Operation(summary = "信用记录-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    @RequiresPermissions("lab:credit:add")
    public Result<?> edit(@RequestBody LabCreditRecord labCreditRecord) {
        labCreditRecordService.updateById(labCreditRecord);
        return Result.OK("编辑成功！");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "信用记录-删除")
    @Operation(summary = "信用记录-通过id删除")
    @DeleteMapping(value = "/delete")
    @RequiresPermissions("lab:credit:delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        labCreditRecordService.removeById(id);
        return Result.OK("删除成功！");
    }

    /**
     * 批量删除
     */
    @AutoLog(value = "信用记录-批量删除")
    @Operation(summary = "信用记录-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    @RequiresPermissions("lab:credit:delete")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        if (oConvertUtils.isEmpty(ids)) {
            return Result.error("参数为空！");
        }
        labCreditRecordService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "信用记录-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        LabCreditRecord record = labCreditRecordService.getById(id);
        if (record == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(record);
    }

    /**
     * 导出excel
     */
    @RequestMapping(value = "/exportXls")
    @RequiresPermissions("lab:credit:exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LabCreditRecord labCreditRecord) {
        return super.exportXls(request, labCreditRecord, LabCreditRecord.class, "用户信用分记录");
    }

    /**
     * 通过excel导入数据
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    @RequiresPermissions("lab:credit:add")
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LabCreditRecord.class);
    }
}
