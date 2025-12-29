package com.yelink.dfs.open.v1.sensor;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.sensor.SensorRecordDocument;
import com.yelink.dfs.open.v1.sensor.dto.SensorRecordDTO;
import com.yelink.dfs.service.sensor.SensorRecordService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description: Sensor查询分页查询数据(对接宝安信通院展示历史数据)
 * @Author: SQ
 * @Date: 2022/1/26 15:32
 * @Version:1.0
 */
@Tag(name = "设备设施中心/V1/采集器上报记录接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/sensors")
public class SensorRecordOpenController {

    private SensorRecordService sensorRecordService;

    /**
     * 分页查询设备上报数据：由于数据量非常大，所以进行分页条件：每页大小和页数是必须传的，防止一次将所有数据查出，造成内存溢出
     *
     * @param size
     * @param current
     * @param eui
     * @param messageCode
     * @param startTime
     * @param endTime
     * @return
     */
    @Parameters({
            @Parameter(name = "size", description = "每页显示条数", required = true),
            @Parameter(name = "current", description = "当前页", required = true),
            @Parameter(name = "eui", description = "采集器eui"),
            @Parameter(name = "deviceCodes", description = "设备编号(多个逗号拼接)"),
            @Parameter(name = "messageCode", description = "事件码"),
            @Parameter(name = "startTime", description = "开始时间"),
            @Parameter(name = "endTime", description = "结束时间")
    })
    @Operation(summary = "查询设备采集器记录的历史数据", description = "查询设备采集器记录的历史数据")
    @GetMapping("/records")
    public Result<PageResult<SensorRecordDTO>> list(@RequestParam(defaultValue = "100", value = "size") Integer size,
                                                    @RequestParam(defaultValue = "1", value = "current") Integer current,
                                                    @RequestParam(value = "eui", required = false) String eui,
                                                    @RequestParam(value = "deviceCodes", required = false) String deviceCodes,
                                                    @RequestParam(value = "messageCode", required = false) String messageCode,
                                                    @RequestParam(value = "startTime", required = false) String startTime,
                                                    @RequestParam(value = "endTime", required = false) String endTime) {
        Page<SensorRecordDocument> page = sensorRecordService.listByPage(size, current, eui, messageCode, startTime, endTime, deviceCodes);
        return Result.success(JacksonUtil.convertPage(page, SensorRecordDTO.class));
    }

    /**
     * 获取设备采集器最新记录
     *
     * @param eui
     * @return
     */
    @Parameters({
            @Parameter(name = "eui", description = "采集器eui")
    })
    @Operation(summary = "获取设备采集器最新记录", description = "获取设备采集器最新记录")
    @GetMapping("/latest/records")
    public Result<SensorRecordDocument> latestRecord(@RequestParam(value = "eui", required = false) String eui) {
        SensorRecordDocument recordEntity = sensorRecordService.getLatestRecordByRedis(eui);
        return Result.success(recordEntity);
    }

    /**
     * 根据设备编号查询采集器最新记录
     *
     * @param deviceCode
     * @return
     */
    @Parameters({
            @Parameter(name = "deviceCode", description = "设备编号")
    })
    @Operation(summary = "根据设备编号查询采集器最新记录", description = "根据设备编号查询采集器最新记录")
    @GetMapping("/latest/records/by/deviceCode")
    public Result<List<SensorRecordDocument>> latestRecordByDeviceCode(@RequestParam(value = "deviceCode", required = false) String deviceCode) {
        List<SensorRecordDocument> list = sensorRecordService.getLatestRecordByDeviceCode(deviceCode);
        return Result.success(list);
    }
}
