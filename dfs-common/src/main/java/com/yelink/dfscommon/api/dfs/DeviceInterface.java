package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.DeviceReqDTO;
import com.yelink.dfscommon.dto.ElectronicRackDTO;
import com.yelink.dfscommon.dto.TimePeriodEnergyConsumptionDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.ParseException;
import java.util.List;

/**
 * @author xiong
 * @description: 调用dfs工单统一接口
 * @time 2021/7/9 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface DeviceInterface {

    /**
     * 获取设备entity
     *
     * @param deviceCode
     * @return
     */
    @RequestMapping("/devices/one/code")
    ResponseData getDeviceSimpleEntity(@RequestParam(value = "deviceCode") String deviceCode);

    /**
     * 获取设备entity
     *
     * @param deviceId
     * @return
     */
    @RequestMapping("/devices/one/id")
    ResponseData getDeviceSimpleEntityById(@RequestParam(value = "deviceId") Integer deviceId);

    /**
     * 通过编号获取设备列表
     *
     * @param deviceCodes
     * @return
     */
    @RequestMapping("/device/list/code")
    ResponseData getDevicesByCodes(@RequestBody List<String> deviceCodes);

    /**
     * 获取设备模型详细信息
     *
     * @param id
     * @return
     */
    @RequestMapping("/device/type/detail")
    ResponseData getDevicesTypeById(@RequestParam(value = "id") Integer id);


    /**
     * 获取设备模型列表
     *
     * @return
     */
    @RequestMapping(value = "/device/model/list", method = RequestMethod.GET)
    ResponseData getDeviceModels();

    /**
     * modelId获取设备列表
     *
     * @param modelId
     * @return
     */
    @RequestMapping(value = "/device/list/by/model", method = RequestMethod.GET)
    ResponseData getListByModelId(@RequestParam(value = "gid", required = false) Integer modelId);

    @RequestMapping(value = "/device/list/by/models", method = RequestMethod.GET)
    ResponseData getListByModelIds(@RequestParam List<Integer> modelIds);

    /**
     * (inner)modelId获取设备列表
     *
     * @param modelId
     * @return
     */
    @RequestMapping(value = "/inner/device/list/by/model", method = RequestMethod.GET)
    ResponseData innerGetListByModelId(@RequestParam(value = "modelId") Integer modelId);

    /**
     * 设备停机列表
     *
     * @param lineId
     * @return
     */
    @RequestMapping(value = "/inner/device/stop/list", method = RequestMethod.GET)
    ResponseData getTodayDeviceStopList(@RequestParam(value = "lineId") Integer lineId);

    /**
     * 设备oee
     *
     * @param gid
     * @param startDate
     * @param endDate
     * @return
     */
    @RequestMapping(value = "/inner/get/device/oee/info", method = RequestMethod.GET)
    ResponseData getDeviceOeeInfo(@RequestParam(value = "gid") Integer gid,
                                  @RequestParam(value = "startDate", required = false) String startDate,
                                  @RequestParam(value = "endDate", required = false) String endDate) throws ParseException;

    /**
     * 设备时间效率
     *
     * @param gid
     * @param startDate
     * @param endDate
     * @return
     */
    @RequestMapping(value = "/inner/get/device/time/efficiency/info", method = RequestMethod.GET)
    ResponseData getDeviceTimeEfficiencyInfo(@RequestParam(value = "gid") Integer gid,
                                             @RequestParam(value = "startDate", required = false) String startDate,
                                             @RequestParam(value = "endDate", required = false) String endDate) throws ParseException;


    /**
     * 设备合格率
     *
     * @param gid
     * @param startDate
     * @param endDate
     * @return
     */
    @RequestMapping(value = "/inner/get/device/yield/info", method = RequestMethod.GET)
    ResponseData getDeviceYieldInfo(@RequestParam(value = "gid") Integer gid,
                                    @RequestParam(value = "startDate", required = false) String startDate,
                                    @RequestParam(value = "endDate", required = false) String endDate) throws ParseException;


    /**
     * 获取性能效率
     *
     * @param gid       产线组即车间
     * @param startDate 时段统计,开始时间 yyyy-MM-dd
     * @param endDate   时段统计,结束时间 yyyy-MM-dd
     * @return ResponseData
     */
    @GetMapping("/inner/device/energyConsumption")
    ResponseData getPerformanceEfficiency(@RequestParam Integer gid,
                                          @RequestParam(value = "startDate", required = false) String startDate,
                                          @RequestParam(value = "endDate", required = false) String endDate) throws ParseException;

    /**
     * 设备能耗信息
     *
     * @param gid       产线组即车间
     * @param startDate 时段统计,开始时间 yyyy-MM-dd
     * @param endDate   时段统计,结束时间 yyyy-MM-dd
     * @return ResponseData
     */
    @GetMapping("/inner/device/getEnergyConsumption")
    ResponseData getEnergyConsumption(@RequestParam Integer gid,
                                      @RequestParam(value = "startDate", required = false) String startDate,
                                      @RequestParam(value = "endDate", required = false) String endDate);


    /**
     * 设备总数、运行中、待机中、已停机、维修中  计算得到=》合格率、设备开机率、设备故障率
     *
     * @param gridId
     * @return
     */
    @RequestMapping("/inner/grid/device/state/analysis")
    ResponseData deviceStateAnalysis(@RequestParam Integer gridId);

    /**
     * 获取设备entity
     *
     * @param deviceCode
     * @return
     */
    @RequestMapping("/inner/devices/code")
    ResponseData getDeviceByCode(@RequestParam(value = "deviceCode") String deviceCode);

    /**
     * 更新设备的维修态
     *
     * @param deviceCode
     * @param maintenanceState
     * @return
     */
    @RequestMapping("/inner/devices/update/maintenanceState")
    ResponseData updateMaintenanceState(@RequestParam(value = "deviceCode") String deviceCode, @RequestParam(value = "maintenanceState") Boolean maintenanceState);

    /**
     * 设备总数、运行中、待机中、已停机、维修中
     *
     * @param dto
     * @return
     */
    @RequestMapping("/inner/device/state/count")
    ResponseData getDeviceStateCount(@RequestBody DeviceReqDTO dto);

    /**
     * 获取设备列表
     *
     * @param dto
     * @return
     */
    @RequestMapping(value = "/inner/device/page")
    ResponseData getDevicePage(@RequestBody DeviceReqDTO dto);

    /**
     * 获取设备oee列表
     *
     * @param dto
     * @return
     * @throws ParseException
     */
    @RequestMapping(value = "/inner/device/oee/list")
    ResponseData getDeviceOeeList(@RequestBody DeviceReqDTO dto);

    /**
     * 获取设备各状态时长
     *
     * @param dto
     * @return
     */
    @RequestMapping(value = "/inner/device/state/time")
    ResponseData getTodayDeviceStateTime(@RequestBody DeviceReqDTO dto);

    /**
     * 获取设备指标
     *
     * @param dto
     * @return
     */
    @RequestMapping(value = "/inner/device/target/list")
    ResponseData getDeviceTargetList(@RequestBody DeviceReqDTO dto);

    /**
     * 查询车间这段时间内设备的每天按时段能耗记录
     *
     * @param dto
     * @return
     */
    @PostMapping("/inner/device/listDeviceTimePeriodEnergyConsumption")
    ResponseData listDeviceTimePeriodEnergyConsumption(@RequestBody TimePeriodEnergyConsumptionDTO dto);

    /**
     * 获取设备各状态时长列表
     *
     * @param dto
     * @return
     */
    @RequestMapping(value = "/inner/device/state/time/list")
    ResponseData getDeviceStateTimeList(@RequestBody DeviceReqDTO dto);

    /**
     * 获取设备工作时间(分钟)
     *
     * @param dto
     * @return
     */
    @RequestMapping(value = "/inner/device/work/duration")
    ResponseData getDeviceWorkDuration(@RequestBody DeviceReqDTO dto);

    /**
     * 获取指定日期的班次用电量
     *
     * @param dateList
     * @param deviceIdList
     * @return
     */
    @RequestMapping(value = "/inner/device/shift/energy/consumption")
    ResponseData getShiftEnergyConsumption(@RequestParam List<Long> dateList, @RequestParam List<Integer> deviceIdList);

    /**
     * 获取指定日期的班次用气量
     *
     * @param dateList
     * @param deviceIdList
     * @return
     */
    @RequestMapping(value = "/inner/device/shift/gas/consumption")
    ResponseData getShiftGasConsumption(@RequestParam List<Long> dateList, @RequestParam List<Integer> deviceIdList);

    /**
     * 电子料架电灯逻辑
     *
     * @param electronicRackDTO
     * @return
     */
    @RequestMapping(value = "/inner/device/send/command")
    ResponseData sendCommand(@RequestBody ElectronicRackDTO electronicRackDTO);

    /**
     * 电子料架电灯逻辑
     *
     * @param ids
     * @return
     */
    @RequestMapping(value = "/inner/device/list/by/ids")
    ResponseData listByIds(@RequestParam(value = "ids", required = false) List<Integer> ids);

    /**
     * 通过编号获取设备列表
     *
     * @param deviceCodes
     * @return
     */
    @RequestMapping("/inner/device/list/code")
    ResponseData getInnerDevicesByCodes(@RequestBody List<String> deviceCodes);
    /**
     * 获取设备运行状态记录和统计：运行、待机、停机、空闲
     * @param deviceId
     * @return
     */
    @RequestMapping("/inner/device/work/state")
    ResponseData getDeviceWorkState(@RequestParam(required = false) Integer deviceId);

    /**
     * 通过采集器的eui获取设备列表
     * @param eui eui标识
     * @return 设备列表
     */
    @RequestMapping("/inner/device-list/by-eui")
    ResponseData getDevicesByEui(@RequestParam String eui);


    /**
     * 根据模型编码查询设备组列表
     * @param modelCode
     * @return 设备列表
     */
    @RequestMapping("/inner/device/groups/list/by/model/code")
    ResponseData listByModelCode(@RequestParam(value = "modelCode") String modelCode);

    /**
     * 根据设备区域查设备列表
     * @param place 设备区域
     * @return 列表
     */
    @RequestMapping("/inner/device/list/place")
    ResponseData listByPlace(@RequestParam(value = "place") String place);
}
