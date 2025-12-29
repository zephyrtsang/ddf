package com.yelink.dfs.controller.order;

import cn.hutool.core.util.RandomUtil;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.order.WorkOrderPlanEntity;
import com.yelink.dfs.service.order.WorkOrderPlanService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.ExcelTemplateImportUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.oplog.constant.OperationType;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Date;

/**
 * 生产计划控制器
 *
 * @author auto
 * @Date 2024-12-09
 */
@Slf4j
@RestController
@RequestMapping("/work/order/plan")
public class WorkOrderPlanController extends BaseController {
    @Resource
    private WorkOrderPlanService workOrderPlanService;
    @Resource
    private RedisTemplate redisTemplate;

    /**
     * 新增生产计划
     *
     * @param entity 生产计划实体
     * @return ResponseData
     */
    @PostMapping("/insert")
    @OpLog(module = "工单管理",
            opType = OperationType.ADD,
            objectId = "#{workOrderNumber}",
            objectType = "生产计划",
            detail = "新增了工单号为#{workOrderNumber}的生产计划",
            serviceClass = WorkOrderPlanService.class)
    public ResponseData add(@RequestBody WorkOrderPlanEntity entity) {
        if (entity.getTime().before(new Date())) {
            throw new ResponseException("计划时间要大于等于今天");
        }
        Boolean result = workOrderPlanService.addPlan(entity);
        if (result) {
            return success(entity.getId());
        }
        return fail();
    }

    /**
     * 修改生产计划
     *
     * @param entity 生产计划实体
     * @return ResponseData
     */
    @PutMapping("/update")
    @OpLog(module = "工单管理",
            opType = OperationType.UPDATE,
            objectId = "#{workOrderNumber}",
            objectType = "生产计划",
            detail = "更新了工单号为#{workOrderNumber}的生产计划",
            serviceClass = WorkOrderPlanService.class)
    public ResponseData edit(@RequestBody WorkOrderPlanEntity entity) {
        Boolean result = workOrderPlanService.editPlan(entity);
        if (result) {
            return success();
        }
        return fail();
    }

    /**
     * 删除生产计划
     *
     * @param id 计划id
     * @return ResponseData
     */
    @DeleteMapping("/delete/{id}")
    @OpLog(module = "工单管理",
            opType = OperationType.DELETE,
            objectId = "#{id}",
            objectType = "生产计划",
            detail = "删除了计划id为#{id}的生产计划",
            serviceClass = WorkOrderPlanService.class)
    public ResponseData remove(@PathVariable(value = "id") Integer id) {
        Boolean result = workOrderPlanService.deletePlan(id);
        if (result) {
            return success();
        }
        return fail();
    }

    /**
     * 生产工单日计划导入模板下载（日期为动态列）
     */
    @GetMapping("/daily/template/download")
    public void downloadDailyTemplate(@RequestParam(required = false) LocalDate startDate,
                                      @RequestParam(required = false) LocalDate endDate,
                                      HttpServletResponse response) throws java.io.IOException {
        byte[] bytes = workOrderPlanService.downloadDailyPlanTemplate(startDate, endDate);
        ExcelTemplateImportUtil.responseToClient(response, bytes, "生产工单日计划模板" + Constant.XLSX);
    }

    /**
     * 导入生产工单日计划
     */
    @PostMapping("/daily/template/import")
    public ResponseData importDailyTemplate(MultipartFile file) throws IOException {
        // 1、判断导入文件的合法性
        ExcelUtil.checkImportExcelFile(file);
        // 2、判断sheet数量是否为1
        ExcelUtil.checkSheetCount(file, 1);
        String importProgressKey = RedisKeyPrefix.WORK_ORDER_DAILY_PLAN_IMPORT_PROGRESS + DateUtil.format(new Date(), DateUtil.yyyyMMddHHmmss_FORMAT) + "_" + RandomUtil.randomString(2);
        workOrderPlanService.execDailyImportTask(file.getOriginalFilename(), file.getInputStream(), getUsername(), importProgressKey);
        return success(importProgressKey);
    }

    /**
     * 查询生产工单日计划导入进度
     */
    @GetMapping("/daily/template/progress")
    public ResponseData getDailyPlanImportProgress(@RequestParam(value = "key") String key) {
        Object obj = redisTemplate.opsForValue().get(key);
        return ResponseData.success(obj);
    }
}

