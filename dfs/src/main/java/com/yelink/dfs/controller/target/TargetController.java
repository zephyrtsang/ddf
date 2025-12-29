package com.yelink.dfs.controller.target;

import com.alibaba.fastjson.JSONObject;
import com.asyncexcel.core.model.ExcelTask;
import com.asyncexcel.springboot.context.service.IExcelTaskService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.common.collect.Maps;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.Constant;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.common.config.TableColumnDefineEnum;
import com.yelink.dfs.constant.target.TargetModelDataSourceTypeEnum;
import com.yelink.dfs.constant.target.TargetThresholdTriggerTypeEnum;
import com.yelink.dfs.entity.common.TargetGroupModelBatchUpdateDTO;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.sys.dto.DataPageDTO;
import com.yelink.dfs.entity.target.BindEntity;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.entity.target.TargetInstanceCollectEntity;
import com.yelink.dfs.entity.target.TargetMethodEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetThresholdEntity;
import com.yelink.dfs.entity.target.dto.BatchUpdateTargetModelDTO;
import com.yelink.dfs.entity.target.dto.TargetGroupDeleteDTO;
import com.yelink.dfs.entity.target.dto.TargetGroupInsertDTO;
import com.yelink.dfs.entity.target.dto.TargetGroupUpdateDTO;
import com.yelink.dfs.entity.target.dto.TargetImportReqDTO;
import com.yelink.dfs.entity.target.dto.TargetImportResDTO;
import com.yelink.dfs.entity.target.dto.TargetInstanceDTO;
import com.yelink.dfs.entity.target.dto.UpdateTargetThresholdDTO;
import com.yelink.dfs.open.v1.device.dto.IotDeviceFunctionDTO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.excel.DeviceTargetExcelImport;
import com.yelink.dfs.service.impl.target.TargetModelExtendService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.target.TargetDictService;
import com.yelink.dfs.service.target.TargetInstanceCollectService;
import com.yelink.dfs.service.target.TargetMethodService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.TargetModelTagService;
import com.yelink.dfs.service.target.TargetThresholdService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.ExcelTemplateImportUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import com.yelink.metrics.core.constant.enums.TimeDimension;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.CollectionUtils;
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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author yejiarun
 * @description: 各类型绑定指标的所有操作
 * @date 2021/3/1 16:05
 */
@RestController
@RequestMapping("/targets")
@Slf4j
public class TargetController extends BaseController {
    @Resource
    private TargetModelService targetModelService;
    @Resource
    private TargetMethodService targetMethodService;
    @Resource
    private TargetDictService targetDictService;
    @Resource
    private TargetInstanceCollectService collectService;
    @Resource
    private ModelService modelService;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private TargetThresholdService targetThresholdService;
    @Resource
    private DictService dictService;
    @Resource
    private TargetModelTagService targetModelTagService;
    @Resource
    private DeviceTargetExcelImport deviceTargetExcelImport;
    @Resource
    private TargetModelExtendService targetModelExtendService;
    @Resource
    private IExcelTaskService excelTaskService;
    /**
     * 获取自身类型已添加的所有自动指标
     *
     * @param modelId 模型id
     * @return
     */
    @GetMapping("/list/own/{modelId}")
    public ResponseData getOwnTargets(@PathVariable Integer modelId) {
        QueryWrapper<TargetModelEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(TargetModelEntity::getModelId, modelId);
        List<TargetModelEntity> list = targetModelService.list(wrapper);
        targetModelTagService.setTargetTags(list);
        return success(list);
    }

    /**
     * 查询自身类型可以添加的所有指标
     *
     * @param modelId 模型id
     * @return
     */
    @GetMapping("/list/all")
    public ResponseData getAllTargets(@RequestParam(value = "modelId") Integer modelId) {

        if (modelId == null) {
            throw new ResponseException(RespCodeEnum.TARGET_FAIL2CHOOSE);
        }
        ModelEntity modelEntity = modelService.getById(modelId);
        QueryWrapper<TargetDictEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(TargetDictEntity::getModelType, modelEntity.getType());
        List<TargetDictEntity> list = targetDictService.list(wrapper);

        return success(list);
    }

    /**
     * 查询所有指标
     *
     * @return
     */
    @GetMapping("/list")
    public ResponseData getAll(@RequestParam(value = "targetName", required = false) String targetName) {
        LambdaQueryWrapper<TargetModelEntity> queryWrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(queryWrapper, TargetModelEntity::getTargetName, targetName);
        List<TargetModelEntity> list = targetModelService.list(queryWrapper);
        ArrayList<TargetModelEntity> collect = list.stream().collect(Collectors.collectingAndThen(Collectors
                .toCollection(() -> new TreeSet<>(Comparator.comparing(TargetModelEntity::getTargetName))), ArrayList::new));
        return success(collect);
    }

    /**
     * 查询指标所有可以添加的方法
     *
     * @param targetName 指标名称
     * @return
     */
    @GetMapping("/list/method/{targetName}")
    public ResponseData getAllMethods(@PathVariable String targetName) {
        QueryWrapper<TargetMethodEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(TargetMethodEntity::getTargetName, targetName);
        List<TargetMethodEntity> list = targetMethodService.list(wrapper);
        return success(list);
    }


    /**
     * 获取某个指标的详情
     *
     * @param targetModelId
     * @return
     */
    @GetMapping("/detail/{targetModelId}")
    public ResponseData getDetail(@PathVariable Integer targetModelId) {
        TargetModelEntity entity = targetModelService.getEntityById(targetModelId);
        return success(entity);
    }


    /**
     * 添加指标到某个类型上
     *
     * @param entity
     * @return
     */
    @PostMapping("/add")
    // @OperLog(module = "工厂指标", type = OperationType.ADD, desc = "添加了名称为#{targetCnname}的指标")
    @OpLog(module = "工厂指标",
            opType = OperationType.ADD,
            objectId = "#{dictName}#{targetCnname}#{combineTargetName}",
            objectType = "指标",
            detail = "添加了名称为#{dictName}#{targetCnname}#{combineTargetName}的指标"
    )
    public ResponseData addTarget2Model(@RequestBody TargetModelEntity entity) {
        String username = getUsername();
        Date date = new Date();
        entity.setCreateTime(date);
        entity.setUpdateTime(date);
        targetModelService.add(entity, username);
//        redisTemplate.delete(RedisKeyPrefix.TARGET_METHOD_LIST);
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        return success(entity);
    }

    /**
     * 修改某个自动指标
     *
     * @param entity
     * @return
     */
    @PutMapping("/update")
    // @OperLog(module = "工厂指标", type = OperationType.UPDATE, desc = "修改了名称为#{targetCnname}的指标")
    @OpLog(module = "工厂指标",
            opType = OperationType.UPDATE,
            objectId = "#{targetCnname}",
            objectType = "指标",
            detail = "修改了名称为#{targetCnname}的指标",
            serviceClass = TargetModelService.class,
            queryMethod = "getEntityById",
            idField = "#entity.id"
    )
    public ResponseData updateTarget(@RequestBody TargetModelEntity entity) {
        entity.setUpdateTime(new Date());
        targetModelService.updateEntityById(entity);
//        redisTemplate.delete(RedisKeyPrefix.TARGET_METHOD_LIST);
        if (!redisTemplate.hasKey(RedisKeyPrefix.TARGET_METHOD_LIST)) {
            redisTemplate.opsForValue().set(RedisKeyPrefix.TARGET_METHOD_LIST, null, 1, TimeUnit.HOURS);
        }
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        redisTemplate.delete(RedisKeyPrefix.getTargetModelEntity(entity.getTargetName()));
        return success(entity);
    }

    @PutMapping("/batchUpdate")
    public ResponseData batchUpdateTarget(@RequestBody @Validated BatchUpdateTargetModelDTO dto) {

        // 在主线程中获取请求上下文（用于异步方法中记录操作日志）
        com.yelink.oplog.context.RequestContextHelper.RequestContext context =
                com.yelink.oplog.context.RequestContextHelper.getCurrentContext();
        targetModelService.batchUpdate(dto, getUsername(), context);
        return success();
    }

    /**
     * 删除自动指标
     *
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    // @OperLog(module = "工厂指标", type = OperationType.DELETE, desc = "删除了名称为#{targetCnname}的指标")
    @OpLog(module = "工厂指标",
            opType = OperationType.DELETE,
            objectId = "#{targetCnname}",
            objectType = "指标",
            detail = "删除了名称为#{targetCnname}的指标",
            serviceClass = TargetModelService.class,
            idField = "#id"
    )
    public ResponseData deleteTarget(@PathVariable("id") Integer id) {
        TargetModelEntity entity = targetModelService.getById(id);
        targetModelService.removeEntityById(id);
//        redisTemplate.delete(RedisKeyPrefix.TARGET_METHOD_LIST);
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        return success(entity);
    }

    /**
     * 获取某个手动指标的详情
     *
     * @param dictId
     * @return
     */
    @GetMapping("/manual/detail/{dictId}")
    public ResponseData getManualDetail(@PathVariable Integer dictId) {
        DictEntity entity = targetModelService.getManualEntityById(dictId);
        return success(entity);
    }

    /**
     * 修改某个手动指标
     *
     * @param entity
     * @return
     */
    @PutMapping("/manual/update")
    // @OperLog(module = "工厂指标", type = OperationType.UPDATE, desc = "修改了名称为#{name}的指标")
    @OpLog(module = "工厂指标",
            opType = OperationType.UPDATE,
            objectId = "#{name}",
            objectType = "指标",
            detail = "修改了名称为#{name}的指标",
            serviceClass = DictService.class,
            idField = "#entity.id"
    )
    public ResponseData updateManualTarget(@RequestBody DictEntity entity) {
        entity.setUpdateTime(new Date());
        String username = getUsername();
        targetModelService.updateManualEntityById(entity, username);
//        redisTemplate.delete(RedisKeyPrefix.TARGET_METHOD_LIST);
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        return success(entity);
    }

    /**
     * 通过targetModelId删除指标
     *
     * @param targetModelId 模型指标关联id
     * @return
     */
    @DeleteMapping("/remove/{targetModelId}")
    public ResponseData deleteTargetById(@PathVariable Integer targetModelId) {
        TargetModelEntity entity = targetModelService.getById(targetModelId);
        boolean remove = targetModelService.removeById(targetModelId);

        //  指标删除后，指标关联的类型下所有实例个体的采集器绑定信息全部删除
        if (remove) {
            QueryWrapper<TargetInstanceCollectEntity> wrapper = new QueryWrapper<>();
            wrapper.lambda().eq(TargetInstanceCollectEntity::getTargetModelId, targetModelId);
            collectService.remove(wrapper);
//            redisTemplate.delete(RedisKeyPrefix.TARGET_METHOD_LIST);
            redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
            redisTemplate.delete(RedisKeyPrefix.getTargetModelEntity(entity.getTargetName()));
            return success();
        } else {
            return ResponseData.fail(RespCodeEnum.TARGET_DELETE_FAILED);
        }
    }

    /**
     * 个体指标绑定采集器
     *
     * @param entity
     * @return
     */
    @PostMapping("/collect/add")
    public ResponseData bindCollector(@RequestBody TargetInstanceCollectEntity entity) {

        List<TargetInstanceCollectEntity> collectEntities = new ArrayList<>();
        List<BindEntity> bindEntities = entity.getBindEntities();

        for (BindEntity bindEntity : bindEntities) {
            TargetInstanceCollectEntity collectEntity = TargetInstanceCollectEntity.builder()
                    .targetModelId(entity.getTargetModelId())
                    .instanceId(entity.getInstanceId())
                    .modelId(entity.getModelId())

                    .collectId(bindEntity.getCollectId())
                    .collectType(bindEntity.getCollectType())
                    .collectName(bindEntity.getCollectName())
                    .collectCode(bindEntity.getCollectCode())
                    .build();
            collectEntities.add(collectEntity);
        }
        collectService.saveBatch(collectEntities);
        return success();
    }

    /**
     * 查询该个体的指标已绑定的所有采集器
     *
     * @param targetModelId
     * @param instanceId
     * @param modelId
     * @return
     */
    @GetMapping("/collect/list")
    public ResponseData listCollector(@RequestParam(value = "targetModelId") Integer targetModelId,
                                      @RequestParam(value = "instanceId") Integer instanceId,
                                      @RequestParam(value = "modelId") Integer modelId) {
        //1、查出该个体的指标个体关联id
        QueryWrapper<TargetInstanceCollectEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TargetInstanceCollectEntity::getInstanceId, instanceId)
                .eq(TargetInstanceCollectEntity::getTargetModelId, targetModelId)
                .eq(TargetInstanceCollectEntity::getModelId, modelId);
        List<TargetInstanceCollectEntity> collectEntities = collectService.list(queryWrapper);

        return success(collectEntities);
    }

    /**
     * 查询该个体绑定的所有采集器
     *
     * @param instanceId   实例Id
     * @param instanceType 实例类型
     * @return
     */
    @GetMapping("/collect/unbound")
    public ResponseData listAllCollector(@RequestParam(value = "instanceId") Integer instanceId,
                                         @RequestParam(value = "instanceType") String instanceType,
                                         @RequestParam(value = "targetModelId", required = false) Integer targetModelId) {
        TargetModelEntity targetModelEntity = targetModelService.getById(targetModelId);
        String targetName = targetModelEntity.getTargetName();
        List<BindEntity> list = collectService.getAllCollector(instanceType, instanceId, targetName);
        return success(list);
    }

    /**
     * 修改个体指标绑定的采集器
     *
     * @param entity
     * @return
     */
    @PutMapping("/collect/update")
    public ResponseData updateCollector(@RequestBody TargetInstanceCollectEntity entity) {

        // 1、先删除原有的所有绑定关系
        Integer targetModelId = entity.getTargetModelId();
        Integer instanceId = entity.getInstanceId();
        String modelId = entity.getModelId();

        QueryWrapper<TargetInstanceCollectEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(TargetInstanceCollectEntity::getTargetModelId, targetModelId);
        wrapper.lambda().eq(TargetInstanceCollectEntity::getInstanceId, instanceId);
        wrapper.lambda().eq(TargetInstanceCollectEntity::getModelId, modelId);
        collectService.remove(wrapper);


        // 2、在添加修改后的绑定关系
        List<TargetInstanceCollectEntity> collectEntities = new ArrayList<>();
        List<BindEntity> bindEntities = entity.getBindEntities();

        for (BindEntity bindEntity : bindEntities) {
            TargetInstanceCollectEntity collectEntity = TargetInstanceCollectEntity.builder()
                    .targetModelId(targetModelId)
                    .instanceId(instanceId)
                    .modelId(modelId)

                    .collectId(bindEntity.getCollectId())
                    .collectType(bindEntity.getCollectType())
                    .collectName(bindEntity.getCollectName())
                    .collectCode(bindEntity.getCollectCode())
                    .build();
            collectEntities.add(collectEntity);
        }
        collectService.saveBatch(collectEntities);
        return success();
    }

    /**
     * 删除个体指标绑定的采集器
     * 前台没有这个操作，只有整个类型的指标删除后，才会在后台删除绑定关系
     */


    /**
     * 获取各指标的历史记录
     *
     * @param
     * @return
     */
    @GetMapping("/history")
    public ResponseData getHistory(@RequestParam(value = "targetName") String targetName,
                                   @RequestParam(value = "instanceId") Integer instanceId,
                                   @RequestParam(value = "current", defaultValue = "1") Integer current,
                                   @RequestParam(value = "size", defaultValue = "10") Integer size) {
        JSONObject object = targetModelService.getHistory(targetName, instanceId, current, size);
        return success(object);
    }

    /**
     * 设置指标阈值
     *
     * @param updateTargetThresholdDTO
     * @return
     */
    @PostMapping("/set/threshold")
    // @OperLog(module = "工厂指标", type = OperationType.ADD, desc = "设置了模型为#{gid}的指标为#{targetName}的阈值信息")
    @OpLog(module = "工厂指标",
            opType = OperationType.ADD,
            objectType = "指标阈值信息",
            detail = "设置了模型为#{gid}的指标为#{targetName}的阈值信息")
    public ResponseData setThreshold(@RequestBody UpdateTargetThresholdDTO updateTargetThresholdDTO) {
        targetThresholdService.saveOrUpdateEntity(updateTargetThresholdDTO);
        return success(updateTargetThresholdDTO.getThresholdEntities().get(0));
    }

    /**
     * 获取指标阈值信息
     *
     * @param modelType     模型类型
     * @param modelId       模型ID
     * @param targetModelId 指标ID
     * @return
     */
    @GetMapping("/threshold/list")
    public ResponseData getTargetThresholdList(@RequestParam(value = "modelType") String modelType,
                                               @RequestParam(value = "modelId") Integer modelId,
                                               @RequestParam(value = "targetModelId") Integer targetModelId) {
        List<TargetInstanceDTO> list = modelService.getTargetThresholdList(modelType, modelId, targetModelId);
        return success(list);
    }

    /**
     * 获取实例列表
     *
     * @param
     * @return
     */
    @GetMapping("/instance/list")
    public ResponseData getInstanceList(@RequestParam(value = "modelType") String modelType,
                                        @RequestParam(value = "modelId") Integer modelId,
                                        @RequestParam(value = "targetModelId") Integer targetModelId) {
        List<TargetInstanceDTO> list = new ArrayList<>();
        List<TargetInstanceDTO> instanceList = modelService.getInstanceList(modelType, modelId, targetModelId, list);
        return success(instanceList);
    }

    /**
     * 获取单条指标阈值信息
     *
     * @param targetName
     * @return
     */
    @GetMapping("/threshold")
    public ResponseData getTargetThresholdByTargetName(@RequestParam(value = "targetName") String targetName,
                                                       @RequestParam(value = "instanceId", required = false) Integer instanceId,
                                                       @RequestParam(value = "modelType", required = false) String modelType) {
        TargetThresholdEntity targetThresholdEntity = targetThresholdService.lambdaQuery()
                .eq(TargetThresholdEntity::getTargetName, targetName)
                .eq(instanceId != null, TargetThresholdEntity::getInstanceId, instanceId)
                .eq(StringUtils.isNotBlank(modelType), TargetThresholdEntity::getModelType, modelType)
                .last("limit 1").one();
        return success(targetThresholdEntity);
    }

    /**
     * 根据模型id查询IOT所有指标
     *
     * @param modelId 模型id
     * @return
     */
    @GetMapping("/iot/list/{modelId}")
    public ResponseData getIotTargets(@PathVariable Integer modelId) {
        List<IotDeviceFunctionDTO> functionDTOList = targetModelService.getIotTargets(modelId);
        return success(functionDTOList);
    }


    /**
     * 查询自身类型可以导入的所有指标（设备模型、工厂模型）
     *
     * @param modelId 模型id
     * @return
     */
    @GetMapping("/list/all/import")
    public ResponseData getAllImportTargets(@RequestParam(value = "modelId") Integer modelId) {
        TargetImportResDTO dto = targetModelService.getAllImportTargets(modelId);
        return success(dto);
    }

    /**
     * 查询自身类型可以导入的所有指标（指标组模型）
     *
     * @param modelId 模型id
     * @return
     */
    @GetMapping("/group/all/import")
    public ResponseData getTargetGroupImportTargets(@RequestParam(value = "modelId") Integer modelId) {
        TargetImportResDTO dto = targetModelService.getTargetGroupImportTargets(modelId);
        return success(dto);
    }

    /**
     * 导入指标到某个类型上
     *
     * @param dto
     * @return
     */
    @PostMapping("/import")
    public ResponseData importTarget2Model(@RequestBody TargetImportReqDTO dto) {
        String username = getUsername();
        targetModelService.importTarget(dto, username);
//        redisTemplate.delete(RedisKeyPrefix.TARGET_METHOD_LIST);
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        return success();
    }

    /**
     * 获取自身类型已添加的所有手动指标
     *
     * @param modelId 模型id
     * @return
     */
    @GetMapping("/list/own/manual/{modelId}")
    public ResponseData getOwnManualTargets(@PathVariable Integer modelId) {
        List<DictEntity> list = dictService.lambdaQuery().eq(DictEntity::getType, Constant.TARGET_NAME).eq(DictEntity::getDes, modelId.toString()).list();
        return success(list);
    }

    /**
     * 校验指标模型是否存在
     *
     * @param targetNames 指标模型名称集合
     * @return <名称, 是否存在> MAP
     */
    @PostMapping("/model/check/exist")
    public ResponseData checkModelsExist(@RequestBody List<String> targetNames) {
        if (CollectionUtils.isEmpty(targetNames)) {
            return success(Maps.newHashMap());
        }
        List<TargetModelEntity> targetModels = targetModelService.lambdaQuery().in(TargetModelEntity::getTargetName, targetNames).list();
        Set<String> existSet = targetModels.stream().map(TargetModelEntity::getTargetName).collect(Collectors.toSet());
        Map<String, Boolean> result = targetNames.stream().collect(Collectors.toMap(Function.identity(), existSet::contains));
        return success(result);
    }

    /**
     * 新增指标组
     */
    @PostMapping("/add/target_group")
    // @OperLog(module = "系统管理", type = OperationType.ADD, desc = "新增了指标组：#{targetCnname}")
    @OpLog(module = "系统管理",
            opType = OperationType.ADD,
            objectType = "指标组",
            detail = "新增了指标组：#{targetCnname}")
    public ResponseData addTargetGroup(@RequestBody TargetGroupInsertDTO insertDTO) {
        targetModelService.addTargetGroup(insertDTO);
        return success(insertDTO);
    }

    /**
     * 更新指标组
     */
    @PostMapping("/update/target_group")
    // @OperLog(module = "系统管理", type = OperationType.UPDATE, desc = "更新了指标组：#{targetCnname}")
    @OpLog(module = "系统管理",
            opType = OperationType.UPDATE,
            objectType = "指标组",
            detail = "更新了指标组：#{targetCnname}")
    public ResponseData updateTargetGroup(@RequestBody TargetGroupUpdateDTO updateDTO) {
        targetModelService.updateTargetGroup(updateDTO);
        redisTemplate.delete(RedisKeyPrefix.TARGET_METHOD_ + updateDTO.getTargetModelId());
        return success(updateDTO);
    }

    /**
     * 删除指标组
     */
    @PostMapping("/delete/target_group")
    // @OperLog(module = "系统管理", type = OperationType.DELETE, desc = "删除了指标组：#{targetCnname}")
    @OpLog(module = "系统管理",
            opType = OperationType.DELETE,
            objectType = "指标组",
            detail = "删除了指标组：#{targetCnname}")
    public ResponseData deleteTargetGroup(@RequestBody TargetGroupDeleteDTO deleteDTO) {
        targetModelService.deleteTargetGroup(deleteDTO);
        return success(deleteDTO);
    }

    /**
     * 获取指标组数据来源类型枚举
     *
     * @param
     * @return
     */
    @GetMapping("/target_group/data_source_type")
    public ResponseData getTargetGroupDataSourceType() {
        List<CommonType> list = new ArrayList<>();
        TargetModelDataSourceTypeEnum[] values = TargetModelDataSourceTypeEnum.values();
        for (TargetModelDataSourceTypeEnum value : values) {
            CommonType type = new CommonType();
            type.setCode(value.getCode());
            type.setName(value.getName());
            list.add(type);
        }
        return success(list);
    }

    @PostMapping("/device_target/import")
    // @OperLog(module = "系统管理", type = OperationType.ADD, desc = "导入了设备指标")
    @OpLog(module = "系统管理", opType = OperationType.ADD, objectType = "设备指标", detail = "导入了设备指标")
    public ResponseData importDeviceTarget(MultipartFile file) {
        deviceTargetExcelImport.asyncImport(file);
        return success();
    }

    @GetMapping("/device_target/import_progress")
    public ResponseData importDeviceTargetProgress() {
        return success(deviceTargetExcelImport.importProgress());
    }

    @GetMapping("/device_target/import_template")
    public void importDeviceTargetTemplate(HttpServletResponse response) throws IOException {
        byte[] bytes = ExcelUtil.exportDefaultExcel("classpath:template/deviceTargetTemplate.xlsx");
        ExcelTemplateImportUtil.responseToClient(response, bytes, "设备指标导入模板" + Constant.XLSX);
    }

    /**
     * 新增视图指标组
     */
    @PostMapping("/add/target_group/view")
    // @OperLog(module = "系统管理", type = OperationType.ADD, desc = "新增了指标组：#{targetCnname}")
    @OpLog(module = "系统管理",
            opType = OperationType.ADD,
            objectType = "指标组",
            detail = "新增了指标组：#{targetCnname}")
    public ResponseData addTargetGroupView(@RequestBody TargetGroupInsertDTO insertDTO) {
        targetModelService.addTargetGroupView(insertDTO);
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        return success(insertDTO);
    }

    /**
     * 更新视图指标组
     */
    @PostMapping("/update/target_group/view")
    // @OperLog(module = "系统管理", type = OperationType.UPDATE, desc = "更新了指标组：#{targetCnname}")
    @OpLog(module = "系统管理",
            opType = OperationType.UPDATE,
            objectType = "指标组",
            detail = "更新了指标组：#{targetCnname}")
    public ResponseData updateTargetGroupView(@RequestBody TargetGroupUpdateDTO updateDTO) {
        targetModelService.updateTargetGroupView(updateDTO);
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        return success(updateDTO);
    }

    /**
     * 删除视图指标组
     */
    @PostMapping("/delete/target_group/view")
    // @OperLog(module = "系统管理", type = OperationType.DELETE, desc = "删除了指标组：#{targetCnname}")
    @OpLog(module = "系统管理",
            opType = OperationType.UPDATE,
            objectType = "指标组",
            detail = "删除了指标组：#{targetCnname}")
    public ResponseData deleteTargetGroupView(@RequestBody TargetGroupDeleteDTO deleteDTO) {
        targetModelService.deleteTargetGroupView(deleteDTO);
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        return success(deleteDTO);
    }

    /**
     * 批量设置指标组
     */
    @PostMapping("/batch_update/target_group")
    // @OperLog(module = "系统管理", type = OperationType.UPDATE, desc = "批量更新了指标组")
    @OpLog(module = "系统管理",
            opType = OperationType.UPDATE,
            objectType = "指标组",
            detail = "批量更新了指标组：#{targetCnname}")
    public ResponseData batchUpdateTargetGroup(@RequestBody List<TargetGroupModelBatchUpdateDTO> dtos) {
        targetModelService.batchUpdateTargetGroup(dtos);
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        return success();
    }

    @PostMapping("/data/page")
    public ResponseData dataPage(@RequestBody @Valid DataPageDTO dto) {
        return ResponseData.success(targetModelService.dataPage(dto));
    }

    /**
     * 数据预览的导出，最多10000条
     */
    @PostMapping("/data/export")
    public ResponseData dataExport(@RequestBody DataPageDTO dto) {
        TargetModelEntity one = targetModelService.lambdaQuery().eq(TargetModelEntity::getId, dto.getTargetModelId()).one();
        if (one == null) {
            throw new ResponseException("找不到指标模型id：%s".formatted(dto.getTargetModelId()));
        }
        // 构建数据
        ExcelTask task = new ExcelTask();
        task.setType(2);
        task.setStatus(0);
        task.setStartTime(LocalDateTime.now());
        task.setCreateUserCode(getUsername());
        task.setFileName(one.getTargetCnname());
        excelTaskService.save(task);
        targetModelExtendService.asyncExport(dto, task);
        return ResponseData.success(task.getId());
    }

    @GetMapping("data/export/task")
    public ResponseData taskById(@RequestParam Long taskId) {
        ExcelTask task = excelTaskService.getById(taskId);
        if(task == null) {
            throw new ResponseException("找不到导出任务id：%s".formatted(taskId));
        }
        return ResponseData.success(task);
    }

    @GetMapping("/target_group/field_define")
    public ResponseData fieldDefine() {
        return ResponseData.success(CommonType.covertToList(TableColumnDefineEnum.class));
    }

    @GetMapping("/target_group/time_dimension")
    public ResponseData timeDimension() {
        List<CommonType> results = Arrays.stream(TimeDimension.values())
                .filter(e -> e != TimeDimension.NONE)
                .map(e -> CommonType.builder()
                        .code(e.remark)
                        .name(e.name)
                        .build()
                ).collect(Collectors.toList());
        return ResponseData.success(results);
    }

    /**
     * 告警阈值的触发类型枚举
     */
    @GetMapping("/threshold/triggerType")
    public ResponseData triggerType() {
        return success(CommonType.covertToList(TargetThresholdTriggerTypeEnum.class));
    }
}
