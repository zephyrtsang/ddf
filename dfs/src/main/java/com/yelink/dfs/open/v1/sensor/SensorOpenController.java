package com.yelink.dfs.open.v1.sensor;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.common.BaseController;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.sensor.SensorAlarmConfigEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.sensor.SensorProductEntity;
import com.yelink.dfs.open.v1.sensor.dto.SensorCommandDTO;
import com.yelink.dfs.open.v1.sensor.dto.SensorInsertDTO;
import com.yelink.dfs.open.v1.sensor.dto.SensorUpdateDTO;
import com.yelink.dfs.service.sensor.SensorAlarmConfigService;
import com.yelink.dfs.service.sensor.SensorProductService;
import com.yelink.dfs.service.sensor.SensorService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.data.access.SensorIotSetInfo;
import com.yelink.inner.listen.CommandHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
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
 * @description: 采集器添加-设施+采集器
 * @author: shuang
 * @time: 2020/12/10
 */
@Tag(name = "设备设施中心/V1/采集器接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/sensors")
public class SensorOpenController extends BaseController {

    private SensorService sensorService;
    private SensorAlarmConfigService sensorAlarmConfigService;
    private SensorProductService sensorProductService;
    private RedisTemplate redisTemplate;
    private CommandHandler commandHandler;

    /**
     * 添加采集设备
     *
     * @param sensorInsertDTO
     * @return
     */
    @Operation(summary = "添加采集设备", description = "添加采集设备")
    @PostMapping("/add")
    // @OperLog(module = "设备管理", type = OperationType.ADD, desc = "新增了eui为#{eui}的采集设备")
    @OpLog(module = "设备管理",
            opType = OperationType.ADD,
            objectType = "采集设备",
            detail = "新增了eui为#{eui}的采集设备"
    )
    public Result add(@RequestBody SensorInsertDTO sensorInsertDTO) {
        sensorInsertDTO.setCreateTime(new Date());
        sensorInsertDTO.setUpdateTime(sensorInsertDTO.getCreateTime());
        sensorInsertDTO.setSensorTypeName(SensorTypeCodeEnum.getNameByCode(sensorInsertDTO.getSensorType()));
        sensorService.addEntity(JacksonUtil.convertObject(sensorInsertDTO, SensorEntity.class));
        return Result.success(sensorInsertDTO);
    }

    /**
     * 更新采集器信息
     *
     * @param sensorUpdateDTO
     * @return
     */
    @Operation(summary = "更新采集器信息", description = "更新采集器信息")
    @PostMapping("/update")
    // @OperLog(module = "设备管理", type = OperationType.UPDATE, desc = "修改了eui为#{eui}的采集设备")
    @OpLog(module = "设备管理",
            opType = OperationType.UPDATE,
            objectType = "采集设备",
            detail = "修改了eui为#{eui}的采集设备",
            serviceClass = SensorService.class,
            queryMethod = "getByEui",
            idField = "#sensorUpdateDTO.eui"
    )
    public Result update(@RequestBody @PathVariable SensorUpdateDTO sensorUpdateDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        sensorUpdateDTO.setCid(getUserInfo().getCompId());
        sensorUpdateDTO.setUpdateTime(DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT));
        sensorService.updateSensor(JacksonUtil.convertObject(sensorUpdateDTO, SensorEntity.class));
        return Result.success();
    }


    /**
     * 删除设备（删除设备与用户的绑定关系）
     * 如果设备绑定了默认的设施，那么设施一起删除
     * 如果设备绑定的不是默认的设施，只删除设备
     */
    @Parameters({
            @Parameter(name = "eui", description = "采集器eui")
    })
    @Operation(summary = "删除采集设备", description = "删除采集设备")
    @DeleteMapping("/delete")
    // @OperLog(module = "设备管理", type = OperationType.DELETE, desc = "删除了eui为#{eui}的采集设备")
    @OpLog(module = "设备管理",
            opType = OperationType.DELETE,
            objectType = "采集设备",
            detail = "删除了eui为#{eui}的采集设备",
            serviceClass = SensorService.class,
            queryMethod = "getByEui",
            idField = "#eui"
    )
    public Result delete(@RequestParam(value = "eui") String eui) {
        sensorService.deleteByEui(eui);
        return Result.success();
    }

    /**
     * 页条件查询设备列表（默认创建了设施的列表）,设备的详细信息也包含其中
     * <p>
     * range 0-全部 1-除了工位看板、产线看板的其他采集设备 2-工位看板、产线看板
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "size", description = "每页显示条数"),
            @Parameter(name = "current", description = "当前页"),
            @Parameter(name = "eui", description = "采集器eui"),
            @Parameter(name = "name", description = "采集器名称"),
            @Parameter(name = "sensorType", description = "采集器类型"),
    })
    @Operation(summary = "采集设备列表", description = "采集设备列表")
    @GetMapping("/list")
    public Result<PageResult<SensorEntity>> list(@RequestParam(defaultValue = "100", value = "size") int size,
                                                 @RequestParam(defaultValue = "1", value = "current") int current,
                                                 @RequestParam(value = "eui", required = false) String eui,
                                                 @RequestParam(value = "name", required = false) String name,
                                                 @RequestParam(value = "sensorType", required = false) String sensorType) {
        size = size > 100 ? 100 : size;
        return Result.success(sensorService.listByPage(size, current, eui, name, sensorType));
    }

    /**
     * 设置采集器告警阈值
     *
     * @return
     */
    @Operation(summary = "设置采集器告警阈值", description = "设置采集器告警阈值")
    @PostMapping("/update/alarm/config")
    public Result setSensorAlarmConfig(@RequestBody SensorAlarmConfigEntity entity) {
        QueryWrapper<SensorAlarmConfigEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SensorAlarmConfigEntity::getEui, entity.getEui());
        SensorAlarmConfigEntity one = sensorAlarmConfigService.getOne(queryWrapper);
        if (one == null) {
            sensorAlarmConfigService.save(entity);
        } else {
            entity.setId(one.getId());
            sensorAlarmConfigService.updateById(entity);
        }
        return Result.success();
    }

    /**
     * 查询采集器告警阈值
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "eui", description = "采集器eui")
    })
    @Operation(summary = "查询采集器告警阈值", description = "查询采集器告警阈值")
    @GetMapping("/alarm/config")
    public Result<SensorAlarmConfigEntity> getSensorAlarmConfig(@RequestParam(value = "eui") String eui) {
        QueryWrapper<SensorAlarmConfigEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SensorAlarmConfigEntity::getEui, eui);
        return Result.success(sensorAlarmConfigService.getOne(queryWrapper));
    }

    /**
     * 设备类型采集配置列表
     *
     * @return
     */
    @Operation(summary = "设备类型采集配置列表", description = "设备类型采集配置列表")
    @GetMapping("/product/key/list")
    public Result<List<SensorProductEntity>> productKeyList() {
        return Result.success(sensorProductService.list());
    }

    /**
     * 修改设备类型采集配置
     *
     * @param list
     * @return
     */
    @Operation(summary = "修改设备类型采集配置", description = "修改设备类型采集配置")
    @PutMapping("/update/product/key")
    // @OperLog(module = "设备管理", type = OperationType.UPDATE, desc = "修改了ProductKey为#{productKey}的采集设备配置")
    @OpLog(module = "设备管理",
            opType = OperationType.UPDATE,
            objectType = "采集设备",
            detail = "修改了ProductKey为#{productKey}的采集设备",
            serviceClass = SensorService.class
    )
    public Result updateProductKey(@RequestBody List<SensorProductEntity> list) {
        for (SensorProductEntity sensorProductEntity : list) {
            sensorProductEntity.setUpdateTime(new Date());
        }
        redisTemplate.delete(RedisKeyPrefix.PRODUCT_KEY);
        sensorProductService.updateBatchById(list);
        return Result.success();
    }

    /**
     * 查询采集设备详情
     *
     * @author liangyurong
     */
    @Parameters({
            @Parameter(name = "eui", description = "采集设备编号")
    })
    @Operation(summary = "查询采集设备详情", description = "查询采集设备详情")
    @GetMapping("/detail")
    public Result<SensorEntity> getSchemeDetail(@RequestParam(value = "eui") String eui) {
        QueryWrapper<SensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SensorEntity::getEui, eui);
        return Result.success(sensorService.getOne(queryWrapper));
    }

    /**
     * 根据id查询采集设备详情
     */
    @Parameters({
            @Parameter(name = "eui", description = "采集设备id")
    })
    @Operation(summary = "根据id查询采集设备详情", description = "根据id查询采集设备详情")
    @GetMapping("/detail/{id}")
    public Result<SensorEntity> getSchemeDetailById(@PathVariable Integer id) {
        QueryWrapper<SensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SensorEntity::getId, id);
        return Result.success(sensorService.getOne(queryWrapper));
    }

    /**
     * 设备参数设置,命令下发
     *
     * @param sensorCommandDTO
     * @return
     */
    @Operation(summary = "设备参数设置,命令下发", description = "返回状态码说明: \n" +
            "4111: 设备不存在")
    @PostMapping("/command")
    public Result command(@RequestBody @Validated SensorCommandDTO sensorCommandDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        QueryWrapper<SensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().select(SensorEntity::getModelName, SensorEntity::getProductId, SensorEntity::getDeviceId)
                .eq(SensorEntity::getEui, sensorCommandDTO.getEui());
        SensorEntity one = sensorService.getOne(queryWrapper);
        SensorIotSetInfo sensorIotSetInfo = SensorIotSetInfo.builder()
                .modelName(one.getModelName())
                .productId(sensorCommandDTO.getProductId() != null ? sensorCommandDTO.getProductId() : one.getProductId())
                .deviceId(one.getDeviceId())
                .build();

        if (sensorIotSetInfo == null) {
            throw new ResponseException(RespCodeEnum.SENSOR_NOT_EXIST);
        }
        sensorIotSetInfo.setEui(sensorCommandDTO.getEui());
        sensorIotSetInfo.setSetData(sensorCommandDTO.getSetData());
        ResponseData responseData = commandHandler.commandMessage(sensorIotSetInfo);

        Result result = Result.success();
        result.setCode(responseData.getCode());
        result.setMessage(responseData.getMessage());
        result.setData(responseData.getData());
        return result;

    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            sensorEquipment.add：新增采集设备
            sensorEquipment.update：修改采集设备
            sensorEquipment.delete：删除采集设备
            """,
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增采集设备", description = "sensorEquipment.add"),
                    @Parameter(name = "修改采集设备", description = "sensorEquipment.update"),
                    @Parameter(name = "删除采集设备", description = "sensorEquipment.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<SensorEntity>> message() {
        return KafkaMessageResult.success();
    }


}
