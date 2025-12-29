package com.yelink.dfs.open.v1.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.controller.target.AutomaticAcquisitionController;
import com.yelink.dfs.entity.common.TargetGroupModelDTO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceStateDailyEntity;
import com.yelink.dfs.mapper.metrics.ViewMapper;
import com.yelink.dfs.metrics.service.CommonMetricsService;
import com.yelink.dfs.open.v1.metrics.dto.DeviceStateDailySelectDTO;
import com.yelink.dfs.open.v1.metrics.dto.MetricsListSelectDTO;
import com.yelink.dfs.open.v1.metrics.dto.TableDefinition;
import com.yelink.dfs.open.v1.metrics.dto.TargetGroupCreateDTO;
import com.yelink.dfs.open.v1.metrics.dto.TargetGroupViewInsertDTO;
import com.yelink.dfs.open.v1.metrics.dto.View;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.impl.target.SdkMethodServiceImpl;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.target.TargetAlarmService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.metrics.MetricsDeviceStateDailyService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.metrics.api.dto.MetricsUpsertDTO;
import com.yelink.metrics.api.dto.TriggerCallbackDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;


/**
 * @Description: 指标体系对外接口
 * @Author: zengzhengfu
 * @Date: 2024/6/12
 */
@Slf4j
@RestController
@RequestMapping("/v1/open/metrics")
@Tag(name = "指标中心/V1/指标额外接口")
public class MetricsOpenController extends BaseController {

    @Autowired
    private ViewMapper viewMapper;
    @Autowired
    private MetricsDeviceStateDailyService metricsDeviceStateDailyService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private TargetModelService targetModelService;
    @Autowired
    private AutomaticAcquisitionController automaticAcquisitionController;
    @Autowired
    private ModelService modelService;
    @Autowired
    private TargetAlarmService targetAlarmService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private CommonMetricsService commonMetricsService;

    @Autowired
    private SdkMethodServiceImpl sdkMethodService;

    @PostMapping("/table/definition")
    @Operation(summary = "表格及视图建表语句", description = "表格及视图建表语句", hidden = true)
    public Result<List<TableDefinition>> getTableDefinition() {

        //表格定义
        List<TableDefinition> tablesDefinitions = viewMapper.getTables();
        for (TableDefinition table : tablesDefinitions) {
            Map<String, String> definition = viewMapper.getDefinition(table.getDefinition() + "." + table.getTableName());
            table.setDefinition(definition.get("Create Table"));
        }

        //视图定义
        List<View> views = viewMapper.getViews();
        for (View view : views) {
            String[] definitionSplit = view.getViewDefinition().split(" from ");
            String wholeTableName = definitionSplit[1].replace("`", "");
            String[] tableNameSplit = wholeTableName.split("\\.");
            String tableName = tableNameSplit[1];
            Map<String, String> definition = viewMapper.getDefinition(wholeTableName);
            String createTable = definition.get("Create Table");
            createTable = createTable.replace(tableName, view.getTableName());
            tablesDefinitions.add(TableDefinition.builder().tableName(view.getTableName()).definition(createTable).build());
        }

        return Result.success(tablesDefinitions);
    }

    @PostMapping("/device/state_daily")
    @Operation(summary = "设备每日状态持续时长", description = "设备每日状态持续时长")
    public Result<PageResult<MetricsDeviceStateDailyEntity>> getDeviceStateDaily(@RequestBody DeviceStateDailySelectDTO dto) {
        Integer deviceId = dto.getDeviceId();
        if (dto.getDeviceId() == null && StringUtils.isNotBlank(dto.getDeviceCode())) {
            DeviceEntity byDeviceCode = deviceService.getByDeviceCode(dto.getDeviceCode());
            if (byDeviceCode == null) {
                throw new ResponseException(RespCodeEnum.NOT_EXIST_DEVICE);
            }
            deviceId = byDeviceCode.getDeviceId();
        }
        dto.setDeviceId(deviceId);
        Page<MetricsDeviceStateDailyEntity> page = metricsDeviceStateDailyService.getPage(dto);
        return Result.success(page);
    }

    /**
     * 批量新增视图指标组
     */
    @PostMapping("/batch_add/target_group/view")
    @Operation(summary = "批量新增视图指标组", description = "批量新增视图指标组")
    public Result addTargetGroupView(@RequestBody List<TargetGroupViewInsertDTO> insertDTOS) {
        targetModelService.batchAddTargetGroupView(insertDTOS);
        return Result.success();
    }

    /**
     * 批量新增Sql指标组
     */
    @PostMapping("/batch_add/target_group/sql")
    @Operation(summary = "批量新增Sql指标组", description = "批量新增Sql指标组")
    public Result addTargetGroupSql(@RequestBody List<TargetGroupCreateDTO> dtos) {
        targetModelService.batchAddTargetGroupSql(dtos);
        return Result.success();
    }

    /**
     * 删除指标组指标组
     */
    @DeleteMapping("/target_group/delete")
    @Operation(summary = "删除指标组", description = "删除指标组")
    @Parameter(name = "targetModelId", description = "指标组id", required = true)
    public Result<?> delete(@RequestParam("targetModelId") Integer targetModelId) {
        targetModelService.deleteTargetGroup(targetModelId);
        return Result.success();
    }

    /**
     * 删除指标组指标组
     */
    @DeleteMapping("/target_group/delete2")
    @Operation(summary = "删除指标组2", description = "删除指标组2")
    @Parameters({
            @Parameter(name = "modelId", description = "模型id", required = true),
            @Parameter(name = "targetName", description = "指标名", required = true)
    })
    public Result<?> delete2(@RequestParam("modelId") Integer modelId, @RequestParam("targetName") String targetName) {
        targetModelService.deleteTargetGroup2(modelId, targetName);
        return Result.success();
    }

    @Operation(summary = "设备数采")
    @PostMapping("/device/automatic_acquisition")
    public Result<PageResult<IndicatorEntityDTO>> getDeviceAutomaticAcquisition(@RequestBody MetricsListSelectDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        String targetName = dto.getTargetName();
        DeviceEntity device = deviceService.getByDeviceCode(dto.getDeviceCode());
        if (device == null) {
            throw new ResponseException(RespCodeEnum.DEVICE_NOT_FOUND);
        }
        Integer current = dto.getCurrent();
        Integer size = dto.getSize();
        String startDate = dto.getStartDate();
        String endDate = dto.getEndDate();
        String workOrderNumber = dto.getWorkOrderNumber();
        ResponseData history = automaticAcquisitionController.getHistory(targetName, null, device.getDeviceId(), current, size, startDate, endDate, workOrderNumber, null);
        Page<IndicatorEntityDTO> data = (Page<IndicatorEntityDTO>) history.getData();
        return Result.success(data);
    }


    /**
     * 获取指标组树
     */
    @PostMapping("/target_group/tree")
    @Operation(summary = "获取指标组树", description = "获取指标组树")
    public Result<List<TargetGroupModelDTO>> targetGroupTree() {
        return Result.success(modelService.targetGroupTree());
    }

    /**
     * sdk触发回调
     */
    @PostMapping("/target_group/trigger_callback")
    @Operation(summary = "sdk触发回调")
    public Result<?> triggerCallback(@RequestBody TriggerCallbackDTO o) {
        targetModelService.triggerCallback(o);
        return Result.success();
    }

    /**
     * 量新增/更新 表字段
     *
     * @param dto 入参
     * @return 结果
     */
    @PostMapping("/refresh_metrics")
    public Result<?> refreshMetrics(@RequestBody MetricsUpsertDTO dto) {
        targetModelService.refreshMetrics(dto);
        return Result.success();
    }

    @GetMapping("/getDaily")
    public Result<?> getDaily() {
        return Result.success(sdkMethodService.getDailyVO());
    }

    @GetMapping("/getWeekly")
    public Result<?> getWeekly() {
        return Result.success(sdkMethodService.getWeeklyVO());
    }

    @GetMapping("/getMonthly")
    public Result<?> getMonthly() {
        return Result.success(sdkMethodService.getMonthlyVO());
    }

    @PostMapping("/getCommonMaterialEntitys")
    public Result<?> getCommonMaterialEntitys(@RequestBody List<String> materialCodes) {
        return Result.success(commonMetricsService.getCommonMaterialEntitys(materialCodes));
    }
}



