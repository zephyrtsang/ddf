package com.yelink.dfs.open.v1.model;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.common.ModelTypeDTO;
import com.yelink.dfs.entity.common.TargetGroupModelDTO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.model.dto.InstanceDTO;
import com.yelink.dfs.open.v1.model.dto.ModelInsertDTO;
import com.yelink.dfs.open.v1.model.dto.ModelPageDTO;
import com.yelink.dfs.open.v1.model.dto.ModelUpdateDTO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author zhuang
 * @description 模型类型数据接口（车间、产线、产线分支、工位）
 * @Date 2021/3/2
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/models")
@Tag(name = "设备设施中心/V1/设备接口/模型类型数据接口")
public class ModelOpenController extends BaseController {

    private ModelService modelService;
    private RedisTemplate redisTemplate;
    private DeviceService deviceService;
    private MessagePushToKafkaService messagePushToKafkaService;

    @PostMapping("/list")
    @Operation(summary = "查询模型列表", description = "查询模型列表")
    public Result<PageResult<ModelEntity>> list(@RequestBody ModelPageDTO dto) {
        return Result.success(modelService.listByPage(dto.getCurrent(), dto.getSize(), dto.getCode(), dto.getName(),
                dto.getPid(), dto.getType(), dto.getPreciselyCode(), dto.getPreciselyName()));
    }

    /**
     * 根据父id查询模型列表
     *
     * @param pid 模型父id
     * @return List<ModelEntity> 模型列表
     */
    @Operation(summary = "根据父id查询模型列表")
    @Parameter(name = "id", description = "模型父id")
    @GetMapping("/type/{id}")
    public Result<List<ModelEntity>> getModelListByPid(@PathVariable("id") Integer pid) {
        return Result.success(modelService.getModelListByPid(pid));
    }

    /**
     * 查询某节点以下的模型树
     * 如须查询全部节点的模型树，则传0
     *
     * @param pid 某节点的父ID
     * @return List<ModelTypeDTO> 模型树结构
     */
    @Operation(summary = "查询某节点以下的模型树,如须查询全部节点的模型树，则传0")
    @Parameter(name = "id", description = "模型父id")
    @GetMapping("/tree/{id}")
    public Result<List<ModelTypeDTO>> getTreeByPid(@PathVariable("id") Integer pid) {
        List<ModelTypeDTO> options = modelService.getTreeByPid(pid);
        return Result.success(options);
    }

    /**
     * 删除设备模型
     *
     * @param id
     * @return
     */
    @Operation(summary = "删除设备模型", description = "返回状态码说明：\n" +
            "5136：该设备模型已绑定设备实例，不可删除")
    @Parameter(name = "id", description = "模型id")
    @DeleteMapping("/device/delete/{id}")
    public Result deleteModel(@PathVariable(value = "id") Integer id) {
        LambdaQueryWrapper<DeviceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceEntity::getModelId, id);
        List<DeviceEntity> list = deviceService.list(wrapper);
        if (!CollectionUtils.isEmpty(list)) {
            throw new ResponseException(RespCodeEnum.MODEL_IS_NOT_DELETE);
        }
        modelService.deleteModel(id);
        return Result.success();
    }

    /**
     * 查询设备模型详细信息
     *
     * @param id 设备id
     * @return
     */
    @Operation(summary = "查询设备模型详细信息")
    @Parameter(name = "id", description = "模型id")
    @GetMapping("/detail/{id}")
    public Result<ModelEntity> getDetailById(@PathVariable(value = "id") Integer id) {
        ModelEntity entity = modelService.getEntityById(id);
        return Result.success(entity);
    }

    /**
     * 新增模型
     *
     * @return
     */
    @Operation(summary = "新增模型", description = "新增模型")
    @PostMapping(value = "/insert")
    public Result insertModel(@RequestBody @Valid ModelInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        ModelEntity modelEntity = JacksonUtil.convertObject(dto, ModelEntity.class);
        if (null != modelEntity.getSeq()) {
            modelService.addSeq(modelEntity.getSeq(), modelEntity.getPid());
        }
        modelEntity.setCreateTime(new Date());
        modelEntity.setUpdateTime(new Date());
        if (StringUtils.isBlank(modelEntity.getCode())) {
            modelEntity.setCode(RandomUtil.randomString(10));
        }
        boolean save = modelService.save(modelEntity);
        //推送消息
        messagePushToKafkaService.pushNewMessage(modelEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MODEL_ADD_MESSAGE);
        return save ? Result.success(modelEntity.getId()) : Result.fail("新增失败");
    }

    /**
     * 编辑模型
     *
     * @return
     */
    @Operation(summary = "编辑模型")
    @PostMapping(value = "/update")
    public Result updateModel(@RequestBody @Valid ModelUpdateDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        ModelEntity modelEntity = JacksonUtil.convertObject(dto, ModelEntity.class);
        modelEntity.setUpdateTime(new Date());
        modelService.updateModel(modelEntity);
        return Result.success();
    }

    /**
     * 删除模型树
     *
     * @param id 模型id
     * @return
     */
    @Operation(summary = "删除模型树", description = "返回状态码说明：\n" +
            "9101：存在关联该模型的数据")
    @Parameters({
            @Parameter(name = "id", description = "模型id")
    })
    @DeleteMapping("/deleteTreeByType")
    public Result deleteTreeByType(@RequestParam(value = "id") Integer id) {
        ModelEntity entity = modelService.getById(id);
        if (entity == null) {
            return Result.success();
        }
        String type = entity.getType();
        modelService.deleteTreeByType(id, type);
        //controller移除缓存，service层未提交事务，移除缓存不生效
//        redisTemplate.delete(RedisKeyPrefix.TARGET_METHOD_LIST);
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.getTargetModelEntity("*")));
        return Result.success();
    }

    /**
     * 添加设备模型
     *
     * @param dto
     * @return
     */
    @Operation(summary = "添加设备模型")
    @PostMapping("/device/insert")
    public Result add(@RequestBody ModelInsertDTO dto) {
        ModelEntity modelEntity = JacksonUtil.convertObject(dto, ModelEntity.class);
        modelEntity.setCreateTime(new Date());
        modelEntity.setUpdateTime(new Date());
        modelService.addDeviceModel(modelEntity);
        return Result.success(modelEntity.getId());
    }

    /**
     * 查询工厂模型实例
     *
     * @return
     */
    @Operation(summary = "查询工厂模型实例")
    @GetMapping("/factory/instance")
    public Result<List<InstanceDTO>> getFactoryModelInstance() {
        List<InstanceDTO> factoryModelInstance = modelService.getFactoryModelInstance();
        return Result.success(factoryModelInstance);
    }

    /**
     * 查询产线模型-工位模型的树结构
     *
     * @param
     * @return
     */
    @Operation(summary = "查询产线模型-工位模型的树结构")
    @GetMapping("/line/fac/model/tree")
    public Result<List<ModelTypeDTO>> getLineFacModelTree() {
        return Result.success(modelService.getLineFacModelTree());
    }

    /**
     * 根据工序ID查询绑定的产线-工位模型树
     *
     * @param
     * @return
     */
    @Operation(summary = "根据工序ID查询绑定的产线-工位模型树")
    @Parameter(name = "procedureId", description = "工序ID")
    @GetMapping("/line/fac/model/tree/{procedureId}")
    public Result<List<ModelTypeDTO>> getLineFacModelTreeByProcedureId(@PathVariable(value = "procedureId") Integer procedureId) {
        return Result.success(modelService.getLineFacModelTreeByProcedureId(procedureId));
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            model.add：新增模型
            model.update：更新模型
            model.delete：删除模型""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增模型", description = "model.add"),
                    @Parameter(name = "更新模型", description = "model.update"),
                    @Parameter(name = "删除模型", description = "model.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<ModelEntity>> message() {
        return KafkaMessageResult.success();
    }


    @Operation(summary = "获取指标组树")
    @GetMapping("/get/target/group/tree/by/pid")
    public Result<List<TargetGroupModelDTO>> getTargetGroupTreeByPid(@RequestParam(value = "id") Integer id, @RequestParam(value = "isFilterView") Boolean isFilterView) {
        return Result.success(modelService.getTargetGroupTreeByPid(id, isFilterView));
    }

}
