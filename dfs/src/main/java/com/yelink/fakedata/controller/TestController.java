package com.yelink.fakedata.controller;

import cn.hutool.core.bean.BeanUtil;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.target.JingzhiVectorEnum;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.dto.ProductFlowCodeEndDTO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.event.ProductFlowCodeEndEvent;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.common.TargetThresholdCommonService;
import com.yelink.dfs.service.impl.metrics.MetricsTableConfigInitializer;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.MethodStrategyContext;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.work.calendar.WorkCalendarService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.fakedata.service.TestService;
import com.yelink.metrics.core.MetricsConfigInitializer;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.springframework.context.ApplicationContext;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * @description: 告警信息接口
 * @author: yejiarun
 * @time: 2020/12/10
 */
@Slf4j
@RestController
@RequestMapping("/v1/open/fake")
public class TestController extends BaseController {
    @Resource
    private TestService testService;
    @Resource
    private MethodStrategyContext methodStrategyContext;

    @Resource
    private ProductFlowCodeRecordService productFlowCodeRecordService;
    @Resource
    private ApplicationContext applicationContext;
    @Resource
    private WorkCalendarService workCalendarService;
    @Resource
    private CapacityService capacityService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private TargetModelService targetModelService;
    @Resource
    private MetricsTableConfigInitializer metricsTableConfigInitializer;
    @Resource
    private TargetThresholdCommonService targetThresholdCommonService;
    @Resource
    private MetricsConfigInitializer metricsConfigInitializer;
    /**
     *
     * @param count
     * @return
     */
    @GetMapping("/counter/report")
    public ResponseData counterReport(@RequestParam(value = "count") Integer count) {
        testService.counterReport(count);
        return success();
    }

    @GetMapping("/targetMethod")
    public ResponseData target(@RequestParam(value = "method") String method) {
        methodStrategyContext.deal(
                TargetModelEntity.builder()
                        .methodName(method)
                        .build()
        );
        return success();
    }
    @GetMapping("/targetModel")
    public ResponseData targetModel(@RequestParam Integer targetModelId) {
        methodStrategyContext.deal(targetModelService.getById(targetModelId));
        return ResponseData.success();
    }

    @GetMapping("/deviceProgress")
    public Result<?> test(@RequestParam Integer id) {
        ProductFlowCodeRecordEntity flowCode = productFlowCodeRecordService.getById(id);
        applicationContext.publishEvent(new ProductFlowCodeEndEvent(this, BeanUtil.copyProperties(flowCode, ProductFlowCodeEndDTO.class)));
        return Result.success();
    }

    @PostMapping("/calendar")
    public ResponseData calendar(@RequestParam Integer instanceId, @RequestParam String modelType, @RequestParam Date recordTime) {
        return ResponseData.success(workCalendarService.getCalendarByTime(instanceId, modelType, recordTime));
    }

    @PostMapping("/capacity")
    public ResponseData calendar(@RequestBody List<String> numbers) {
        List<WorkOrderEntity> list = CollectionUtils.isEmpty(numbers)? Collections.emptyList() : workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, numbers).list();
        return ResponseData.success(capacityService.getWorkOrderListCapacity(list));
    }
    @PostMapping("/workOrderNumberTheoryHourMap")
    public ResponseData workOrderNumberTheoryHourMap(@RequestBody List<String> numbers) {
        return ResponseData.success(workOrderService.workOrderNumberTheoryHourMap(numbers));
    }

    @PostMapping("/pushNewMessage")
    public ResponseData pushNewMessage() {
        messagePushToKafkaService.pushNewMessage("XSDD20240816003", Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.BACK_APPLIED_SHIPMENT_QUANTITY);
        return ResponseData.success();
    }


    @PostMapping("/tableConfig")
    public ResponseData tableConfig() {
        metricsTableConfigInitializer.supplementMetricsTableConfig(MetricsTableConfigInitializer.TARGET_CLASSES);
        metricsTableConfigInitializer.supplementMetricsTableConfigColumn(MetricsTableConfigInitializer.TARGET_CLASSES);
        return ResponseData.success();
    }

    @GetMapping("/threshold")
    public ResponseData threshold(@RequestParam String targetModelId, @RequestParam Integer deviceId, @RequestParam Double value) {
        TargetModelEntity targetModel = targetModelService.getById(targetModelId);
        targetThresholdCommonService.judgeThreshold(targetModel, value, deviceId, null);
        return ResponseData.success();
    }
    @GetMapping("/test")
    public ResponseData test(@RequestParam String migrationName) throws Exception {
        BaseJavaMigration o = (BaseJavaMigration)Class.forName(migrationName).newInstance();
        o.migrate(null);
        return ResponseData.success();
    }
    @GetMapping("/test2")
    public ResponseData test2() {
        metricsConfigInitializer.run(null);
        return ResponseData.success();
    }
    @PostMapping("/test3")
    public ResponseData test3(@RequestBody List<JingzhiVectorEnum> vectors) {
        for (JingzhiVectorEnum vector : vectors) {
            targetModelService.aiVector(vector);
        }
        return ResponseData.success();
    }
}
