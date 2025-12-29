package com.yelink.dfs.open.v1.device;

import cn.hutool.core.bean.BeanUtil;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.device.DeviceTypeEnum;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.open.v1.device.dto.DeviceBindDTO;
import com.yelink.dfs.open.v1.device.dto.DeviceCountDTO;
import com.yelink.dfs.open.v1.device.dto.DeviceDTO;
import com.yelink.dfs.entity.device.dto.DeviceSelectDTO;
import com.yelink.dfs.open.v1.device.dto.DeviceInsertDTO;
import com.yelink.dfs.open.v1.device.dto.DeviceOeeDTO;
import com.yelink.dfs.open.v1.device.dto.DeviceUpdateDTO;
import com.yelink.dfs.open.v1.device.dto.IotDeviceFunctionDTO;
import com.yelink.dfs.open.v1.device.vo.DeviceCountVO;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.target.record.RecordDeviceOeeService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.dto.DeviceReqDTO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.vo.DeviceStateCountVO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.inner.constant.iot.IotConstant;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;


/**
 * @Description: 查询设备相关工单信息
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Tag(name = "设备设施中心/V1/设备接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/devices")
public class DeviceOpenController extends BaseController {

    private DeviceService deviceService;
    private RecordDeviceOeeService recordDeviceOeeService;


    /**
     * 设备列表
     *
     * @return
     */
    @Operation(summary = "设备列表", description = "设备列表")
    @PostMapping("/list")
    public Result<PageResult<DeviceEntity>> list(@RequestBody DeviceDTO dto) {
        return Result.success(deviceService.deviceOpenList(dto));
    }

    /**
     * 获取设备列表
     */
    @Operation(summary = "设备列表（按 DeviceSelectDTO 查询）", description = "查询条件可以包含以下条件\n" +
            "当前页: current\n" +
            "每页显示条数: size\n")
    @PostMapping("/list/by/page")
    public Result<PageResult<DeviceEntity>> listBySelect(@RequestBody DeviceSelectDTO selectDTO) {
        Page<DeviceEntity> page = deviceService.listByPage(selectDTO);
        return Result.success(page);
    }

    /**
     * 根据设备查询工单、作业工单、产量、物料
     *
     * @return
     */
    /*@Operation(summary = "根据设备查询工单、作业工单、产量、物料", description = "根据设备查询工单、作业工单、产量、物料")
    @PostMapping("/orders")
    public Result<DeviceOrdersRespDTO> list(@RequestBody DeviceOrdersDTO deviceOrdersDTO) {
        return Result.success(deviceService.getWorkOrderInfo(deviceOrdersDTO.getDeviceId(), deviceOrdersDTO.getStartDate(), deviceOrdersDTO.getEndDate()));
    }*/

    /**
     * 设备oee、时间效率、性能效率
     *
     * @return
     */
    @Operation(summary = "设备oee、时间效率、性能效率", description = "设备oee、时间效率、性能效率")
    @PostMapping("/oee")
    public Result<List<MetricsDeviceOeeEntity>> deviceOee(@RequestBody DeviceOeeDTO deviceOeeDTO) {
        return Result.success(recordDeviceOeeService.deviceOee(deviceOeeDTO));
    }

    /**
     * 添加设备
     *
     * @param deviceInsertDTO 设备实体
     * @return
     * @throws Exception
     */
    @Operation(summary = "添加设备", description = "添加设备")
    @PostMapping("/insert")
    public Result add(@RequestBody @Validated DeviceInsertDTO deviceInsertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        deviceInsertDTO.setCreateTime(new Date());
        deviceInsertDTO.setStateUpdateTime(deviceInsertDTO.getCreateTime());
        deviceInsertDTO.setState(DevicesStateEnum.RUNNING.getCode());
        deviceInsertDTO.setTypeName(DeviceTypeEnum.getNameByCode(deviceInsertDTO.getTypeCode()));
        DeviceEntity deviceEntity = deviceService.saveEntity(JacksonUtil.convertObject(deviceInsertDTO, DeviceEntity.class));
        deviceService.bindSensor(deviceInsertDTO.getEuis(), deviceEntity.getDeviceId());
        return Result.success(deviceEntity);
    }

    /**
     * 修改设备
     *
     * @param deviceUpdateDTO
     * @return
     * @throws Exception
     */
    @Operation(summary = "修改设备", description = "修改设备")
    @PutMapping("/update")
    public Result update(@RequestBody @Validated DeviceUpdateDTO deviceUpdateDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        deviceUpdateDTO.setUpdateTime(DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT));
        deviceService.updateEntity(JacksonUtil.convertObject(deviceUpdateDTO, DeviceEntity.class));
        return Result.success();
    }

    /**
     * 删除设备
     *
     * @param id 设备id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "设备id")
    })
    @Operation(summary = "删除设备", description = "删除设备")
    @DeleteMapping("/delete/{id}")
    public Result remove(@PathVariable(value = "id") Integer id) {
        deviceService.delete(id);
        return Result.success();
    }

    /**
     * 通过id查询设备详细信息
     *
     * @param id 设备id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "设备id")
    })
    @Operation(summary = "查询详细设备信息", description = "查询详细设备信息")
    @GetMapping("/detail/{id}")
    public Result<DeviceEntity> getDetailById(@PathVariable(value = "id") Integer id) {
        return Result.success(deviceService.getEntityById(id));
    }


    /**
     * 绑定采集器
     *
     * @return
     */
    @PostMapping("/bind/sensor")
    @Operation(summary = "设备绑定采集器", description = "设备绑定采集器")
    public Result bingSensor(@RequestBody DeviceBindDTO dto) {
        deviceService.openBindSensor(dto.getDeviceId(), dto.getEuis());
        return Result.success();
    }

    /**
     * 解绑采集器
     *
     * @return
     */
    @PostMapping("/unbind/sensor")
    @Operation(summary = "设备解绑采集器", description = "设备解绑采集器")
    public Result unBingSensor(@RequestBody DeviceBindDTO dto) {
        deviceService.openUnBindSensor(dto.getDeviceId(), dto.getEuis());
        return Result.success();
    }

    /**
     * 查询设备属性列表
     *
     * @param deviceCode
     * @return
     */
    @Parameters({
            @Parameter(name = "deviceCode", description = "设备编号")
    })
    @Operation(summary = "查询设备属性列表", description = "查询设备采集器所属产品的属性列表")
    @GetMapping("/attribute/list")
    public Result<List<IotDeviceFunctionDTO>> getProductAttributeList(@RequestParam(value = "deviceCode") String deviceCode) {
        Integer functionType = IotConstant.FUNCTION_TYPE_ATTRIBUTES;
        return Result.success(deviceService.getIotProductList(functionType, deviceCode, null));
    }

    /**
     * 查询设备事件列表
     *
     * @param deviceCode
     * @return
     */
    @Parameters({
            @Parameter(name = "deviceCode", description = "设备编号")
    })
    @Operation(summary = "查询设备事件列表", description = "查询设备采集器所属产品的事件列表")
    @GetMapping("/event/list")
    public Result<List<IotDeviceFunctionDTO>> getProductEventList(@RequestParam(value = "deviceCode") String deviceCode) {
        Integer functionType = IotConstant.FUNCTION_TYPE_EVENTS;
        return Result.success(deviceService.getIotProductList(functionType, deviceCode, null));
    }

    /**
     * 获取设备详情
     *
     * @param deviceCode
     * @return
     */
    @Parameter(name = "deviceCode", required = true, description = "设备编码")
    @Operation(summary = "获取设备详情")
    @GetMapping("/detail/by/code")
    public Result getDetailByCode(@RequestParam(value = "deviceCode") String deviceCode) {
        DeviceEntity entity = deviceService.getByDeviceCode(deviceCode);
        return Result.success(entity);
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            productionEquipment.add：新增设备
            productionEquipment.update：修改设备
            productionEquipment.delete：删除设备
            """,
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增设备", description = "productionEquipment.add"),
                    @Parameter(name = "修改设备", description = "productionEquipment.update"),
                    @Parameter(name = "删除设备", description = "productionEquipment.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<DeviceEntity>> message() {
        return KafkaMessageResult.success();
    }


    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_value_chain_state
            kafka消息method参数说明：
            productionEquipment.statusChange：设备状态变更
            """,
            parameters = {
                    @Parameter(name = "topic", description = "event_value_chain_state"),
                    @Parameter(name = "设备状态变更", description = "productionEquipment.statusChange")
            })
    @GetMapping("/kafka/message/state")
    public KafkaMessageResult<NewMessageEntity<DeviceEntity>> messageState() {
        return KafkaMessageResult.success();
    }

    @PostMapping("/count")
    @Operation(summary = "设备数量统计")
    public Result<DeviceCountVO> deviceCount(@RequestBody DeviceCountDTO dto) {
        DeviceStateCountVO deviceCount = deviceService.getDeviceStateCount(BeanUtil.toBean(dto, DeviceReqDTO.class));
        return Result.success(deviceCount, DeviceCountVO.class);
    }
}
