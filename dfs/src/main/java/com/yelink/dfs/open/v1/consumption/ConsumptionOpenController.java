package com.yelink.dfs.open.v1.consumption;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.energy.manage.DeviceEnergyConsumptionEntity;
import com.yelink.dfs.open.v1.device.dto.DeviceConsumptionDTO;
import com.yelink.dfs.open.v1.device.dto.DeviceConsumptionRangeDTO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.energy.manage.DeviceEnergyConsumptionService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;


/**
 * @Description: 能耗对外接口
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/consumptions")
@Tag(name = "指标中心/V1/能耗接口")
public class ConsumptionOpenController extends BaseController {

    private DeviceEnergyConsumptionService deviceEnergyConsumptionService;
    private DictService dictService;


    /**
     * 设备每日能耗
     *
     * @return
     */
    @PostMapping()
    @Operation(summary = "设备每日能耗", description = "设备每日能耗")
    public Result<DeviceEnergyConsumptionEntity> deviceConsumption(@RequestBody DeviceConsumptionDTO deviceConsumptionDTO) {

        if (StringUtils.isAllBlank(deviceConsumptionDTO.getDeviceCode(), deviceConsumptionDTO.getDeviceName())) {
            throw new ResponseException("设备编号、设备名称不能同时为空");
        }
        if (deviceConsumptionDTO.getTime() == null) {
            deviceConsumptionDTO.setTime(dictService.getRecordDate(new Date()));
        }

        return Result.success(deviceEnergyConsumptionService.getByDeviceCodeAndName(deviceConsumptionDTO));
    }

    /**
     * 按时间段查询设备能耗总和
     *
     * @return
     */
    @PostMapping("/range")
    @Operation(summary = "按时间段查询设备能耗总和", description = "按时间段查询设备能耗总和")
    public Result<DeviceEnergyConsumptionEntity> deviceConsumptionByTimeRange(@RequestBody DeviceConsumptionRangeDTO deviceConsumptionRangeDTO) {

        if (StringUtils.isAllBlank(deviceConsumptionRangeDTO.getDeviceCode(), deviceConsumptionRangeDTO.getDeviceName())) {
            throw new ResponseException("设备编号、设备名称不能同时为空");
        }
        if (deviceConsumptionRangeDTO.getStartTime() == null || deviceConsumptionRangeDTO.getEndTime() == null) {
            throw new ResponseException("时间段不能为空");
        }

        return Result.success(deviceEnergyConsumptionService.getByDeviceCodeByTimeRange(deviceConsumptionRangeDTO));
    }

}
