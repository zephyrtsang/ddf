package com.yelink.dfs.service.impl.model;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.beust.jcommander.internal.Maps;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.model.FacilitiesTypeEnum;
import com.yelink.dfs.constant.model.ProductionLineStateEnum;
import com.yelink.dfs.constant.product.MaterialMatchingEnum;
import com.yelink.dfs.constant.user.RoleCodeConstant;
import com.yelink.dfs.constant.user.RoleEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.common.OrderChangeLogEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.manufacture.dto.ProductionLineImportDTO;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.FacSensorEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.model.LineEmployeeEntity;
import com.yelink.dfs.entity.model.LineFileEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.model.WorkCenterLineRelevanceEntity;
import com.yelink.dfs.entity.model.dto.ExcelLineDTO;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderLineRelevanceEntity;
import com.yelink.dfs.entity.statistics.WorkOrderStateDTO;
import com.yelink.dfs.entity.target.record.dto.WorkOrderReportDTO;
import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.dto.UserSelectDTO;
import com.yelink.dfs.mapper.common.OrderChangeLogMapper;
import com.yelink.dfs.mapper.manufacture.ProductionLineMapper;
import com.yelink.dfs.mapper.model.FacSensorMapper;
import com.yelink.dfs.mapper.model.FacilitiesMapper;
import com.yelink.dfs.mapper.model.GridMapper;
import com.yelink.dfs.mapper.order.WorkOrderLineRelevanceMapper;
import com.yelink.dfs.mapper.user.SysPermissionMapper;
import com.yelink.dfs.mapper.user.SysRoleMapper;
import com.yelink.dfscommon.constant.dfs.EnabledEnum;
import com.yelink.dfs.open.v1.model.dto.ProductionLinePageDTO;
import com.yelink.dfs.open.v2.common.constant.BatchOperationErrorType;
import com.yelink.dfs.open.v2.common.util.BatchOperationResultBuilder;
import com.yelink.dfs.open.v2.model.dto.ProductionLineBatchInsertDTO;
import com.yelink.dfs.open.v2.model.dto.ProductionLineBatchUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.ProductionLineDeleteDTO;
import com.yelink.dfs.open.v2.model.dto.ProductionLineDetailQueryDTO;
import com.yelink.dfs.open.v2.model.dto.ProductionLineInsertOrUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.ProductionLineQueryDTO;
import com.yelink.dfs.open.v2.model.dto.ProductionLineUpdateDTO;
import com.yelink.dfs.open.v2.model.vo.ProductionLineBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.ProductionLineBatchInsertResultVO;
import com.yelink.dfs.open.v2.model.vo.ProductionLineBatchUpdateResultVO;
import com.yelink.dfs.open.v2.model.vo.ProductionLineListVO;
import com.yelink.dfs.open.v2.model.vo.ProductionLineSyncResultVO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.LineEmployeeService;
import com.yelink.dfs.service.model.LineFileService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.model.WorkCenterLineRelevanceService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.IsolationService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.record.ReportCountService;
import com.yelink.dfs.service.user.SysRoleService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.NetworkStatusEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.dto.dfs.ReportDTO;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.FieldUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:15
 */
@Slf4j
@Service
public class ProductionLineServiceImpl extends ServiceImpl<ProductionLineMapper, ProductionLineEntity> implements ProductionLineService {
    @Resource
    private GridService gridService;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private GridMapper gridMapper;
    @Resource
    private FacilitiesMapper facilitiesMapper;
    @Resource
    private FacSensorMapper facSensorMapper;
    @Resource
    private ModelService modelService;
    @Lazy
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private SysPermissionMapper sysPermissionMapper;
    @Resource
    private SysUserService userService;
    @Resource
    private SysRoleMapper sysRoleMapper;
    @Resource
    private SysRoleService roleService;
    @Resource
    private LineFileService lineFileService;
    @Resource
    private UploadService uploadService;
    @Resource
    private ReportCountService reportCountService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private FacilitiesService facilitiesService;
    @Resource
    private OrderChangeLogMapper orderChangeLogMapper;
    @Resource
    private WorkCenterService workCenterService;
    @Resource
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private IsolationService isolationService;
    @Resource
    private AreaService areaService;
    @Resource
    private WorkCenterLineRelevanceService workCenterLineRelevanceService;
    @Resource
    private ImportProgressService importProgressService;
    @Resource
    private ImportDataRecordService importDataRecordService;
    @Resource
    private LineEmployeeService lineEmployeeService;
    @Resource
    private UserAuthenService userAuthenService;
    @Resource
    private WorkOrderLineRelevanceMapper workOrderlineRelevanceMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(ProductionLineEntity entity) {
        //查询名字是否重复
        if (nameExist(entity.getName())) {
            throw new ResponseException(RespCodeEnum.NAME_EXIST);
        }
        //状态初始化为闲置
        entity.setState(ProductionLineStateEnum.UNUSED.getCode());
        entity.setCreateDate(new Date());
        entity.setActive(true);
        entity.setUpdateDate(entity.getCreateDate());
        save(entity);
        if (entity.getWorkCenterId() != null) {
            redisTemplate.delete(RedisKeyPrefix.getWorkCenterDetail(entity.getWorkCenterId()));
        }
    }


    private boolean nameExist(String name) {
        QueryWrapper<ProductionLineEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProductionLineEntity::getName, name);
        return this.count(queryWrapper) > 0;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductionLineEntity deleteLine(Integer id) {
        ProductionLineEntity entity = getById(id);
        //工单相关
        List<WorkOrderStateDTO> allWorkOrderByLine = workOrderService.getAllWorkOrderByLine(entity.getProductionLineCode());
        if (CollectionUtils.isNotEmpty(allWorkOrderByLine)) {
            throw new ResponseException(RespCodeEnum.LINE_BIND_WORK_ORDER);
        }
        Long count2 = workOrderlineRelevanceMapper.selectCount(Wrappers.lambdaQuery(WorkOrderLineRelevanceEntity.class).eq(WorkOrderLineRelevanceEntity::getLineId, id));
        if (count2 > 0) {
            throw new ResponseException("已成为工单'关联资源'，无法删除");
        }

        // 解绑工作中心
        List<WorkCenterLineRelevanceEntity> list = workCenterLineRelevanceService.lambdaQuery().eq(WorkCenterLineRelevanceEntity::getLineId, id).list();
        workCenterLineRelevanceService.lambdaUpdate().eq(WorkCenterLineRelevanceEntity::getLineId, id).remove();

        // 级联删除工位
        List<FacilitiesEntity> facilities = facilitiesService.lambdaQuery().eq(FacilitiesEntity::getProductionLineId, id)
                .ne(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.PRODUCTION_LINE.getCode()).list();
        for (FacilitiesEntity facility : facilities) {
            facilitiesService.deleteFac(facility.getFid());
        }

        //判断 存在工位的生产线不能删除
        QueryWrapper<FacilitiesEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FacilitiesEntity::getProductionLineId, id);
        queryWrapper.lambda().ne(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.PRODUCTION_LINE.getCode());
        if (facilitiesMapper.selectCount(queryWrapper) > 0) {
            throw new ResponseException(RespCodeEnum.FACILITIES_BINDED);
        }

        // 产线删除时，删除角色已经绑定的该产线
        sysRoleMapper.removeRoleBindLineByLineId(id);
        // 删除产线
        this.removeById(id);
        // 推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.PRODUCTION_LINE_DELETE_MESSAGE);

        //查询出默认产线设施
        QueryWrapper<FacilitiesEntity> queryWrapper2 = new QueryWrapper<>();
        queryWrapper2.lambda().eq(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.PRODUCTION_LINE.getCode())
                .eq(FacilitiesEntity::getProductionLineId, id);
        FacilitiesEntity facilitiesEntity = facilitiesMapper.selectOne(queryWrapper2);
        if (facilitiesEntity != null) {
            facilitiesMapper.deleteById(facilitiesEntity.getFid());
            //删除默认设施的关联关系
            QueryWrapper<FacSensorEntity> queryWrapper3 = new QueryWrapper<>();
            queryWrapper3.lambda().eq(FacSensorEntity::getFid, facilitiesEntity.getFid());
            facSensorMapper.delete(queryWrapper3);
        }

        //删除产线的附件
        removeFile(entity);
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.INSTANCE_TREE + "*"));
        List<Integer> collect = list.stream().map(WorkCenterLineRelevanceEntity::getWorkCenterId).collect(Collectors.toList());
        if (entity.getWorkCenterId() != null) {
            collect.add(entity.getWorkCenterId());
        }
        for (Integer workCenterId : collect) {
            redisTemplate.delete(RedisKeyPrefix.getWorkCenterDetail(workCenterId));
        }
        // 删除产线绑定的员工信息
        lineEmployeeService.lambdaUpdate().eq(LineEmployeeEntity::getProductionLineCode, entity.getProductionLineCode()).remove();
        return entity;
    }

    @Override
    public Page<ProductionLineEntity> list(ProductionLinePageDTO dto) {
        QueryWrapper<ProductionLineEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<ProductionLineEntity> lambda = queryWrapper.lambda();
        WrapperUtil.like(lambda, ProductionLineEntity::getName, dto.getName());
        WrapperUtil.like(lambda, ProductionLineEntity::getProductionLineCode, dto.getCode());
        WrapperUtil.eq(lambda, ProductionLineEntity::getProductionLineCode, dto.getFullCode());
        WrapperUtil.eq(lambda, ProductionLineEntity::getActive, true);
        if (StringUtils.isNotEmpty(dto.getModelName())) {
            LambdaQueryWrapper<ModelEntity> modelQW = new LambdaQueryWrapper<>();
            modelQW.like(ModelEntity::getName, dto.getModelName());
            modelQW.eq(ModelEntity::getType, ModelEnum.LINE.getType());
            List<ModelEntity> modelEntities = modelService.list(modelQW);
            List<Integer> modelIds = modelEntities.stream().map(ModelEntity::getId).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(modelIds)) {
                lambda.in(ProductionLineEntity::getModelId, modelIds);
            } else {
                lambda.isNull(ProductionLineEntity::getModelId);
            }
        }
        if (StringUtils.isNotEmpty(dto.getWorkCenterName()) || dto.getWorkCenterId() != null) {
            LambdaQueryWrapper<WorkCenterEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.like(StringUtils.isNotEmpty(dto.getWorkCenterName()), WorkCenterEntity::getName, dto.getWorkCenterName());
            lambdaQueryWrapper.eq(dto.getWorkCenterId() != null, WorkCenterEntity::getId, dto.getWorkCenterId());
            List<WorkCenterEntity> workCenterEntityList = workCenterService.list(lambdaQueryWrapper);
            if (CollectionUtils.isNotEmpty(workCenterEntityList)) {
                lambda.in(ProductionLineEntity::getWorkCenterId, workCenterEntityList.stream().map(WorkCenterEntity::getId).collect(Collectors.toList()));
            } else {
                lambda.isNull(ProductionLineEntity::getWorkCenterId);
            }
        }
        Page<ProductionLineEntity> page;
        //默认按名称排序
        modelService.sortByName(lambda, ColumnUtil.getField(ProductionLineEntity::getName));
        if (dto.getCurrent() == null || dto.getSize() == null) {
            //查询全部产线
            List<ProductionLineEntity> list = list(lambda);
            page = new Page<>(1, list.size(), list.size());
            page.setRecords(list);
        } else {
            page = page(new Page<>(dto.getCurrent(), dto.getSize()), lambda);
        }
        List<ProductionLineEntity> records = page.getRecords();
        showName(records, new ArrayList<>());

        return page;
    }

    /**
     * 展示相关名称
     *
     * @param records
     */
    @Override
    public void showName(List<ProductionLineEntity> records, List<String> queryAddition) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        List<String> usernameList = new ArrayList<>();
        Map<Integer, String> workCenterNameMap = new HashMap<>();
        Map<Integer, String> modelNameMap = new HashMap<>();
        Map<Integer, String> gridNameMap = new HashMap<>();
        Map<Integer, List<LineFileEntity>> fileMap = new HashMap<>();
        Map<String, List<String>> employeeNames = new HashMap<>();
        Map<Integer, List<String>> producingWorkOrderMap = new HashMap<>();
        List<String> lineCodes = records.stream().map(ProductionLineEntity::getProductionLineCode).collect(Collectors.toList());
        //产线附件列表
        if (CollectionUtils.isNotEmpty(queryAddition) && queryAddition.contains("lineFileUrlList")) {
            List<Integer> lineIds = records.stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
            fileMap = lineFileService.lambdaQuery().in(LineFileEntity::getProductionLineId, lineIds).list().stream()
                    .collect(Collectors.groupingBy(LineFileEntity::getProductionLineId));
        }
        // 员工列表
        if (CollectionUtils.isNotEmpty(queryAddition) && queryAddition.contains("employeeList")) {
            employeeNames = lineEmployeeService.lambdaQuery()
                    .in(LineEmployeeEntity::getProductionLineCode, lineCodes)
                    .list().stream().collect(Collectors.groupingBy(
                            LineEmployeeEntity::getProductionLineCode,
                            Collectors.mapping(LineEmployeeEntity::getUserName, Collectors.toList())
                    ));
        }
        //是否查询投产工单
        if (CollectionUtils.isNotEmpty(queryAddition) && queryAddition.contains("producingWorkOrderList")) {
            List<Integer> lineIds = records.stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
            WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService = SpringUtil.getBean(WorkOrderBasicUnitRelationService.class);
            producingWorkOrderMap = workOrderBasicUnitRelationService.lambdaQuery()
                    .in(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, lineIds)
                    .eq(WorkOrderBasicUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.LINE.getCode())
                    .in(WorkOrderBasicUnitRelationEntity::getIsProducing, true).list()
                    .stream().collect(Collectors.groupingBy(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, Collectors.mapping(
                            WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, Collectors.toList())));
        }
        List<Integer> workCenterIds = records.stream().map(ProductionLineEntity::getWorkCenterId).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(workCenterIds)) {
            workCenterNameMap = workCenterService.lambdaQuery().in(WorkCenterEntity::getId, workCenterIds)
                    .list().stream()
                    .collect(Collectors.toMap(WorkCenterEntity::getId, WorkCenterEntity::getName));
        }
        // 模型名称
        List<Integer> modelIds = records.stream().map(ProductionLineEntity::getModelId).collect(Collectors.toList());
        modelNameMap = modelService.lambdaQuery().in(ModelEntity::getId, modelIds).list().stream()
                .collect(Collectors.toMap(ModelEntity::getId, ModelEntity::getName));
        // 车间名称
        List<Integer> gids = records.stream().map(ProductionLineEntity::getGid).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(gids)) {
            gridNameMap = gridService.lambdaQuery().in(GridEntity::getGid, gids).list().stream()
                    .collect(Collectors.toMap(GridEntity::getGid, GridEntity::getGname));
        }
        for (ProductionLineEntity entity : records) {
            usernameList.add(entity.getMagName());
            entity.setGname(Objects.nonNull(entity.getGid()) ? gridNameMap.get(entity.getGid()) : null);
            entity.setModelName(modelNameMap.get(entity.getModelId()));
            entity.setWorkCenterName(Objects.nonNull(entity.getWorkCenterId()) ? workCenterNameMap.get(entity.getWorkCenterId()) : null);
            entity.setMaterialCheckTypeName(MaterialMatchingEnum.getNameByType(entity.getMaterialCheckType()));
            entity.setNetworkStatusName(NetworkStatusEnum.getNameByCode(entity.getNetworkStatus()));
            entity.setEmployeeName(employeeNames.get(entity.getProductionLineCode()));
            entity.setLineFileUrlList(fileMap.get(entity.getProductionLineId()));
            entity.setProducingWorkOrderList(producingWorkOrderMap.get(entity.getProductionLineId()));
        }
        setUserInfo(usernameList, records);
    }

    @Override
    public Map<Integer, String> selectNameByLineIds(Collection<Integer> lineIds) {
        List<ProductionLineEntity> list = CollUtil.isNotEmpty(lineIds) ?
                lambdaQuery().select(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName).in(ProductionLineEntity::getProductionLineId, lineIds).list()
                : Collections.emptyList();
        return list.stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName));
    }

    private void setUserInfo(List<String> usernameList, List<ProductionLineEntity> records) {
        if (CollectionUtils.isNotEmpty(usernameList)) {
            String[] usernames = usernameList.toArray(new String[0]);
            List<SysUserEntity> sysUserEntities = sysUserService.selectByUsernames(usernames);
            Map<String, SysUserEntity> userCollect = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, entity -> entity));
            for (ProductionLineEntity entity : records) {
                SysUserEntity userEntity = userCollect.get(entity.getMagName());
                if (userEntity != null) {
                    entity.setMagName(userEntity.getUsername());
                    entity.setMagPhone(userEntity.getMobile());
                    entity.setMagNickname(userEntity.getNickname());
                }
            }
        }
    }

    @Override
    public Page<ProductionLineEntity> lineByGid(Integer gid, Integer current, Integer size) {
        QueryWrapper<ProductionLineEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<ProductionLineEntity> lambda = queryWrapper.lambda();
        WrapperUtil.eq(lambda, ProductionLineEntity::getGid, gid);
        return this.page(new Page<>(current, size), queryWrapper);
    }

    @Override
    public List<ProductionLineEntity> listLineByGid(Integer gid) {
        return this.lambdaQuery()
                .select(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName)
                .eq(!ObjectUtils.isEmpty(gid), ProductionLineEntity::getGid, gid)
                .list();
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEntity(ProductionLineEntity entity) {
        ProductionLineEntity old = this.getById(entity);
        if (old.getWorkCenterId() != null && !old.getWorkCenterId().equals(entity.getWorkCenterId())) {
            //如果已关联工单则不允许更换工作中心
            LambdaQueryWrapper<WorkOrderEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(WorkOrderEntity::getLineId, old.getProductionLineId());
            Long count = workOrderService.count(lambdaQueryWrapper);
            if (count > 0) {
                throw new ResponseException(RespCodeEnum.WORK_CENTER_IS_NOT_UPDATE);
            }
        }
        // 填充厂区aid
        if (Objects.nonNull(entity.getGid())) {
            GridEntity byId = gridService.getById(entity.getGid());
            entity.setAid(byId.getAid());
            //如果车间变了需要将制造单元下的工位和设备全刷掉
            if (!entity.getGid().equals(old.getGid())) {
                facilitiesService.lambdaUpdate().eq(FacilitiesEntity::getProductionLineId, entity.getProductionLineId())
                        .set(FacilitiesEntity::getGid, entity.getGid()).update();
                deviceService.lambdaUpdate().eq(DeviceEntity::getProductionLineId, entity.getProductionLineId())
                        .set(DeviceEntity::getGid, entity.getGid()).update();
            }
        }
        //产线更新操作
        lambdaUpdate()
                .eq(ProductionLineEntity::getProductionLineId, entity.getProductionLineId())
                .set(ProductionLineEntity::getProductionLineCode, entity.getProductionLineCode())
                .set(ProductionLineEntity::getAid, entity.getAid())
                .set(ProductionLineEntity::getGid, entity.getGid())
                .set(ProductionLineEntity::getWorkCenterId, entity.getWorkCenterId())
                .set(ProductionLineEntity::getModelId, entity.getModelId())
                .set(ProductionLineEntity::getFid, entity.getFid())
                .set(ProductionLineEntity::getName, entity.getName())
                .set(ProductionLineEntity::getPlace, entity.getPlace())
                .set(ProductionLineEntity::getMagName, entity.getMagName())
                .set(ProductionLineEntity::getMagNickname, entity.getMagNickname())
                .set(ProductionLineEntity::getMagPhone, entity.getMagPhone())
                .set(ProductionLineEntity::getIsCalOee, entity.getIsCalOee())
                .set(ProductionLineEntity::getIsCalBeat, entity.getIsCalBeat())
                .set(ProductionLineEntity::getUpdateDate, entity.getUpdateDate())
                .set(ProductionLineEntity::getUpdateBy, entity.getUpdateBy())
                .update();
        if (!updateById(entity)) {
            throw new ResponseException(RespCodeEnum.OPERATION_FAILED);
        }
        //添加数据到关联表中
        saveFile(entity);
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.INSTANCE_TREE + "*"));
        if (entity.getWorkCenterId() != null) {
            redisTemplate.delete(RedisKeyPrefix.getWorkCenterDetail(entity.getWorkCenterId()));
        }

        // 绑定员工信息
        bindEmployee(entity, entity.getUpdateBy());
        // 推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.PRODUCTION_LINE_UPDATE_MESSAGE);
    }

    /**
     * 上传附件
     *
     * @param productionLineEntity
     * @throws Exception
     */
    private void saveFile(ProductionLineEntity productionLineEntity) {
        Integer productionLineId = productionLineEntity.getProductionLineId();
        List<LineFileEntity> lineFileUrlList = productionLineEntity.getLineFileUrlList();
        //新增
        if (CollectionUtils.isNotEmpty(lineFileUrlList)) {
            //删除附件并删除绑定关系
            removeFile(productionLineEntity);
            //保存工单附件
            for (LineFileEntity lineFileEntity : lineFileUrlList) {
                lineFileEntity.setProductionLineId(productionLineId);
                lineFileEntity.setUploadFileTime(new Date());
                lineFileService.save(lineFileEntity);
                //标记上传文件
                uploadService.markUploadFile(lineFileEntity.getFile(), lineFileEntity);
            }
        }

    }

    /**
     * 删除附件并删除绑定关系
     *
     * @param productionLineEntity
     */
    private void removeFile(ProductionLineEntity productionLineEntity) {
        LambdaQueryWrapper<LineFileEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LineFileEntity::getProductionLineId, productionLineEntity.getProductionLineId());
        List<LineFileEntity> lineFileEntityList = lineFileService.list(wrapper);
        if (lineFileEntityList.size() > 0) {
            for (LineFileEntity lineFileEntity : lineFileEntityList) {
                //标记废弃文件
                uploadService.markUnusedFile(lineFileEntity.getFile());
            }
            // 删除工序关联的附件
            lineFileService.remove(wrapper);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addEntity(ProductionLineEntity entity, String username) {
        if (StringUtils.isBlank(entity.getProductionLineCode())) {
            entity.setProductionLineCode(RandomUtil.randomString(10));
        }
        boolean existCode = this.lambdaQuery().eq(ProductionLineEntity::getProductionLineCode, entity.getProductionLineCode()).exists();
        if (existCode) {
            throw new ResponseException(RespCodeEnum.LINE_CODE_REPEAT);
        }
        boolean existName = this.lambdaQuery().eq(ProductionLineEntity::getName, entity.getName()).exists();
        if (existName) {
            throw new ResponseException(RespCodeEnum.LINE_NAME_REPEAT);
        }
        // 填充厂区aid
        if (Objects.nonNull(entity.getGid())) {
            GridEntity byId = gridService.getById(entity.getGid());
            entity.setAid(byId.getAid());
            AreaEntity areaEntity = areaService.getById(entity.getAid());
            entity.setMaterialCheckType(areaEntity.getMaterialCheckType());
        }

        save(entity);
        // 推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.PRODUCTION_LINE_ADD_MESSAGE);

        // 权限配置:如果角色为管理员，则添加产线时同时新增查询该产线的权限
        if (RoleCodeConstant.ADMIN.equals(username)) {
            sysPermissionMapper.insertUserLine(entity.getProductionLineId(), RoleEnum.ADMIN.getCode());
            // 同时新增系统管理员的产线权限
            SysRoleEntity sysRoleEntity = roleService.lambdaQuery().eq(SysRoleEntity::getRoleCode, Constant.ONCALL_CODE).one();
            if (sysRoleEntity != null) {
                sysPermissionMapper.insertUserLine(entity.getProductionLineId(), sysRoleEntity.getId());
            }
        }
        // 绑定员工
        bindEmployee(entity, username);

        // 需要新增一个产线设施，2.0.0隐藏不再创建
        //addLineDefalutFac(entity);
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.INSTANCE_TREE + "*"));
    }

    /**
     * 绑定员工
     */
    private void bindEmployee(ProductionLineEntity entity, String username) {
        lineEmployeeService.lambdaUpdate().eq(LineEmployeeEntity::getProductionLineCode, entity.getProductionLineCode()).remove();
        if (CollectionUtils.isNotEmpty(entity.getEmployeeName())) {
            List<LineEmployeeEntity> lineEmployeeEntities = entity.getEmployeeName().stream().map(
                    name -> LineEmployeeEntity.builder()
                            .userName(name)
                            .productionLineCode(entity.getProductionLineCode())
                            .lineId(entity.getProductionLineId())
                            .createTime(new Date())
                            .createBy(username)
                            .build()).collect(Collectors.toList());
            lineEmployeeService.saveBatch(lineEmployeeEntities);
        }
    }


    @Override
    public ProductionLineEntity detail(Integer id) {
        ProductionLineEntity entity = getById(id);
        entity.setNetworkStatusName(NetworkStatusEnum.getNameByCode(entity.getNetworkStatus()));
        entity.setMaterialCheckTypeName(MaterialMatchingEnum.getNameByType(entity.getMaterialCheckType()));
        //查询负责人信息
        SysUserEntity sysUserEntity = sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, entity.getMagName()).one();
        entity.setMagName(sysUserEntity.getUsername());
        entity.setMagNickname(sysUserEntity.getNickname());
        entity.setMagPhone(sysUserEntity.getMobile());
        //产线附件列表
        List<LineFileEntity> lineFileEntityList = lineFileService.getEntityByProductionLineId(entity.getProductionLineId());
        if (CollectionUtils.isNotEmpty(lineFileEntityList)) {
            entity.setLineFileUrlList(lineFileEntityList);
        }
        entity.setWorkCenterName(workCenterService.getNameById(entity.getWorkCenterId()));
        entity.setModelName(modelService.getModelNameById(entity.getModelId()));
        List<String> employeeNames = lineEmployeeService.lambdaQuery().eq(LineEmployeeEntity::getProductionLineCode, entity.getProductionLineCode())
                .list().stream()
                .map(LineEmployeeEntity::getUserName)
                .collect(Collectors.toList());
        entity.setEmployeeName(employeeNames);
        //获取绑定员工中文名
        if (CollectionUtils.isNotEmpty(employeeNames)) {
            List<String> employeeNickNames = userService.lambdaQuery().in(SysUserEntity::getUsername, employeeNames)
                    .list().stream()
                    .map(SysUserEntity::getNickname)
                    .collect(Collectors.toList());
            entity.setEmployeeNickname(employeeNickNames);
        }
        if (entity.getGid() != null) {
            GridEntity gridEntity = gridMapper.selectById(entity.getGid());
            entity.setGname(gridEntity == null ? null : gridEntity.getGname());
        }
        return entity;
    }

    @Override
    public ProductionLineEntity getEntityByLineName(String lineName) {
        LambdaQueryWrapper<ProductionLineEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper, ProductionLineEntity::getName, lineName);
        return this.getOne(wrapper);
    }

    @Override
    public ProductionLineEntity getEntityByLineCode(String lineCode) {
        LambdaQueryWrapper<ProductionLineEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper, ProductionLineEntity::getProductionLineCode, lineCode);
        return this.getOne(wrapper);
    }

    @Override
    public List<ProductionLineEntity> getLineList(String gridCodes) {
        String[] gridCodeArray = gridCodes.split(",");
        ArrayList<Integer> gids = new ArrayList<>();
        for (String gridCode : gridCodeArray) {
            GridEntity gridEntity = gridService.getDetailByCode(gridCode);
            Integer gid = gridEntity.getGid();
            gids.add(gid);
        }
        QueryWrapper<ProductionLineEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().in(ProductionLineEntity::getGid, gids);
        return list(wrapper);
    }

    /**
     * 点击工单完成时选择新增工单
     *
     * @param workOrderEntity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOrderNew(WorkOrderEntity workOrderEntity) {
        //插入工单
        workOrderService.add(workOrderEntity);
    }

    /**
     * 通过产线编号获取产线列表
     *
     * @param lineCodes
     * @return
     */
    @Override
    public List<ProductionLineEntity> listByCodes(List<String> lineCodes) {
        if (CollectionUtils.isEmpty(lineCodes)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<ProductionLineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ProductionLineEntity::getProductionLineCode, lineCodes);
        return list(wrapper);
    }


    @Override
    public ProductionLineEntity getLineEntityByFid(Integer fid) {
        FacilitiesEntity entity = facilitiesMapper.selectById(fid);
        return getById(entity.getProductionLineId());
    }

    @Override
    public WorkOrderEntity reportAction(ReportDTO dto) {
        String workOrder = dto.getWorkOrder();
        Integer action = dto.getAction();
        String username = StringUtils.isBlank(dto.getUsername()) ? userAuthenService.getUsername() : dto.getUsername();
        dto.setUsername(username);
        Integer completeType = dto.getCompleteType();
        reportCountService.dealReportCountRecord(workOrder, dto);
        WorkOrderEntity entity = workOrderService.getWorkOrderByNumber(workOrder);
        if (!Constant.END.equals(action) && entity.getState().equals(WorkOrderStateEnum.FINISHED.getCode())) {
            throw new ResponseException(RespCodeEnum.DFS_DO_NOT_CHANGE_WORK_ORDER_STATE_BECAUSE_WORK_ORDER_IS_COMPLETED);
        }
        // 添加工单操作记录
        addOrderChangeLog(username, action, completeType, workOrder);
        return entity;
    }

    /**
     * 添加工单操作记录
     */
    private void addOrderChangeLog(String username, Integer action, Integer completeType, String workOrder) {
        String nickname = null;
        if (StringUtils.isNotBlank(username)) {
            SysUserEntity userEntity = userService.selectByUsername(username);
            nickname = userEntity == null ? null : userEntity.getNickname();
        }
        Date now = new Date();
        String state = null;
        if (action.equals(Constant.START)) {
            state = WorkOrderStateEnum.INVESTMENT.getName();
        }
        if (action.equals(Constant.END)) {
            state = WorkOrderStateEnum.FINISHED.getName();
        }
        if (action.equals(Constant.PAUSE)) {
            state = WorkOrderStateEnum.HANG_UP.getName();
        }
        //换线导致完工
        if (action.equals(Constant.END) && Constant.REPORT_CHANGE_LINE_FINISH.equals(completeType)) {
            orderChangeLogMapper.insert(OrderChangeLogEntity.builder()
                    .nickname(nickname)
                    .username(username)
                    .orderNumber(workOrder)
                    .model("工单管理")
                    .title(Constant.WORKORDER_LINE_CHANGE)
                    .des("工单状态变更为: " + state)
                    .createTime(now)
                    .build());
        } else {
            orderChangeLogMapper.insert(OrderChangeLogEntity.builder()
                    .nickname(nickname)
                    .username(username)
                    .orderNumber(workOrder)
                    .model("工单管理")
                    .title(Constant.WORKORDER_STATUS_CHANGE)
                    .des("工单状态变更为: " + state)
                    .createTime(now)
                    .build());
        }
    }

    @Override
    public List<DeviceEntity> getWorkOrderDeviceList(String workOrder) {
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrder);
        if (workOrderEntity != null) {
            // 产线 -> 工位 -> 设备
            LambdaQueryWrapper<ProductionLineEntity> productionLineQW = new LambdaQueryWrapper<>();
            productionLineQW.eq(ProductionLineEntity::getProductionLineId, workOrderEntity.getLineId());
            ProductionLineEntity productionLineEntity = this.getOne(productionLineQW);
            if (productionLineEntity != null) {
                LambdaQueryWrapper<FacilitiesEntity> facilitiesQW = new LambdaQueryWrapper<>();
                facilitiesQW.eq(FacilitiesEntity::getProductionLineId, productionLineEntity.getProductionLineId());
                List<FacilitiesEntity> facilitiesEntities = facilitiesService.list(facilitiesQW);
                List<Integer> fids = facilitiesEntities.stream().map(FacilitiesEntity::getFid).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(fids)) {
                    return null;
                }
                LambdaQueryWrapper<DeviceEntity> deviceQW = new LambdaQueryWrapper<>();
                deviceQW.in(DeviceEntity::getFid, fids);
                return deviceService.list(deviceQW);
            }
        }
        return null;
    }

    @Override
    public Page<ProductionLineEntity> listForLineReport(Integer workCenterId, String name, String code, String modelName, Boolean isOperation, String workCenterType, Integer currentPage, Integer size, String username) {
        Page<ProductionLineEntity> page = new Page<>();
        // 获取数据隔离产线id列表
        List<Integer> isolationLineIds = isolationService.getIsolationLineIds(username);

        LambdaQueryWrapper<ProductionLineEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank(name), ProductionLineEntity::getName, name);
        queryWrapper.like(StringUtils.isNotBlank(code), ProductionLineEntity::getProductionLineCode, code);
        WrapperUtil.eq(queryWrapper, ProductionLineEntity::getWorkCenterId, workCenterId);
        if (CollectionUtils.isEmpty(isolationLineIds)) {
            return page;
        }
        queryWrapper.in(ProductionLineEntity::getProductionLineId, isolationLineIds);
        List<ProductionLineEntity> listTemp = this.list(queryWrapper);
        List<ProductionLineEntity> list = new ArrayList<>();
        for (ProductionLineEntity productionLineEntity : listTemp) {
            productionLineEntity.setModelName(modelService.getModelNameById(productionLineEntity.getModelId()));
//            //作业工单及工作中心类型过滤
//            WorkCenterEntity workCenterEntity = workCenterService.getById(productionLineEntity.getWorkCenterId());
//            if (workCenterEntity == null) {
//                continue;
//            } else if (isOperation != null && workCenterEntity.getIsOperation().equals(isOperation)) {
//                continue;
//            } else if (StringUtils.isNotBlank(workCenterType) && !workCenterType.equals(workCenterEntity.getType())) {
//                continue;
//            }
            list.add(productionLineEntity);
        }
        List<ProductionLineEntity> collect = list.stream().sorted(Comparator.comparing(ProductionLineEntity::getModelName).thenComparing(ProductionLineEntity::getName)).collect(Collectors.toList());
        if (currentPage != null && size != null) {
            page.setRecords(collect).setCurrent(currentPage).setSize(size);
        } else {
            page.setRecords(collect).setTotal(list.size()).setCurrent(1).setSize(list.size());
        }
        return page;
    }

    /**
     * 通过WorkCenterId集查询产线
     *
     * @param workCenterId
     * @return
     */
    @Override
    public List<ProductionLineEntity> listByWorkCenterId(Integer workCenterId) {
        LambdaQueryWrapper<ProductionLineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductionLineEntity::getWorkCenterId, workCenterId);
        return list(wrapper);
    }

    @Override
    public List<ProductionLineEntity> getByWorkCenter(Integer workCenterId) {
        return this.lambdaQuery().eq(ProductionLineEntity::getWorkCenterId, workCenterId).list();
    }

    @Override
    @Async
    public void hangOccupiedWorkOrder(WorkOrderReportDTO workOrderReportDTO, String username) {
        for (String workOrder : workOrderReportDTO.getWorkOrderNumbers()) {
            ReportDTO build = ReportDTO.builder().workOrder(workOrder).action(workOrderReportDTO.getAction()).username(username).build();
            this.reportAction(build);
        }
    }

    @Override
    public List<SysUserEntity> getLineEmployees(String productLineCode) {
        List<String> employeeNames = lineEmployeeService.lambdaQuery().eq(LineEmployeeEntity::getProductionLineCode, productLineCode)
                .list().stream()
                .map(LineEmployeeEntity::getUserName)
                .collect(Collectors.toList());
        // 如果为空，则查出所有启用的用户
        if (CollectionUtils.isEmpty(employeeNames)) {
            Page<SysUserEntity> page = userService.selectList(UserSelectDTO
                    .builder().current(1).size(Integer.MAX_VALUE)
                    .userState(EnabledEnum.ENABLE.getCode())
                    .build());
            return page.getRecords();
        }
        return userService.lambdaQuery().eq(SysUserEntity::getEnabled, EnabledEnum.ENABLE.getCode())
                .in(SysUserEntity::getUsername, employeeNames).list();
    }

    @Async
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sycImportData(String fileName, InputStream inputStream, String operationUsername, String importProgressKey) {
        final String lockKey = RedisKeyPrefix.PRODUCTION_LINE_IMPORT_LOCK;
        importProgressKey = RedisKeyPrefix.PRODUCTION_LINE_IMPORT_PROGRESS;
        //初始化锁 + 进度
        importProgressService.initLockProgress(lockKey, importProgressKey);
        try {
            //1、读取excel第二个sheet,从第3行开始读的数据
//            List<ProductionLineImportDTO> totalImportRecords = EasyExcelUtil.read(inputStream, ProductionLineImportDTO.class, 1, 2);
            List<ProductionLineImportDTO> totalImportRecords = EasyExcelUtil.dynamicColumnRead(inputStream, ProductionLineImportDTO.class, 1, 2);
            //2、校验数据
            List<ProductionLineImportDTO> canImportRecords = verifyFormat(totalImportRecords);

            //3、验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(totalImportRecords, ProductionLineImportDTO.class, operationUsername);
            //4、保存导入记录
            int countPass = CollectionUtils.isEmpty(totalImportRecords) ? 0 : (int) totalImportRecords.stream().filter(ProductionLineImportDTO::getVerifyPass).count();
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(ImportTypeEnum.PRODUCTION_LINE_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.PRODUCTION_LINE_IMPORT.getTypeName())
                    .createBy(operationUsername)
                    .createTime(new Date())
                    .failNumber(totalImportRecords.size() - countPass)
                    .successNumber(countPass)
                    .importTime(new Date())
                    .logUrl(importUrl)
                    .operator(operationUsername).build());
            //5、保存数据
            int successCount = 0, failCount = totalImportRecords.size() - canImportRecords.size();
            // 新增
            for (ProductionLineImportDTO insertImport : canImportRecords) {
                this.addEntity(parseToSave(insertImport), operationUsername);
                successCount++;
                importProgressService.updateProgress(importProgressKey, false, totalImportRecords.size(), successCount, failCount, fileName);
            }
            // 完成
            importProgressService.updateProgress(importProgressKey, importUrl, true, totalImportRecords.size(), successCount, failCount);
        } catch (Exception e) {
            importProgressService.importProgressException(importProgressKey, e);
            log.warn("excel导入数据错误", e);
        } finally {
            // 释放锁
            IOUtils.closeQuietly(inputStream);
            importProgressService.releaseLock(lockKey);
        }
    }

    private ProductionLineEntity parseToSave(ProductionLineImportDTO insertImport) {
        return ProductionLineEntity.builder()
                .productionLineCode(insertImport.getProductionLineCode())
                .name(insertImport.getProductionLineName())
                .gid(insertImport.getGid())
                .workCenterId(insertImport.getWorkCenterId())
                .modelId(insertImport.getModelId())
                .place(insertImport.getPlace())
                .magName(insertImport.getMagName())
                .magNickname(insertImport.getMagNickname())
                .magPhone(insertImport.getMagPhone())
                .isCalOee(insertImport.getIsCalOee())
                .isCalBeat(insertImport.getIsCalBeat())
                .networkStatus(insertImport.getNetworkStatus())
                .createDate(Objects.nonNull(insertImport.getCreateTime()) ? insertImport.getCreateTime() : new Date())
                .build();
    }

    private List<ProductionLineImportDTO> verifyFormat(List<ProductionLineImportDTO> imports) {
        log.info("校验制造单元导入数据：{}", JSONObject.toJSONString(imports));
        // 产线模型列表
        List<ModelEntity> lineModels = modelService.getListByType(ModelEnum.LINE);

        List<ProductionLineImportDTO> canImports = new ArrayList<>();
        boolean canImport;
        StringBuilder importResult;
        for (ProductionLineImportDTO importDTO : imports) {
            importResult = new StringBuilder();
            canImport = true;
            // 制造单元类型
            if (StringUtils.isBlank(importDTO.getModelName())) {
                importResult.append("制造单元类型不能为空；");
                canImport = false;
            } else {
                List<ModelEntity> models = lineModels.stream().filter(res -> importDTO.getModelName().equals(res.getName())).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(models)) {
                    importResult.append("制造单元类型必须在系统中存在；");
                    canImport = false;
                } else {
                    importDTO.setModelId(models.get(0).getId());
                }
            }
            // 工作中心
            if (StringUtils.isNotBlank(importDTO.getWorkCenterName())) {
                WorkCenterEntity workCenter = workCenterService.getCenterByName(importDTO.getWorkCenterName());
                if (Objects.isNull(workCenter)) {
                    importResult.append("工作中心必须在系统中存在；");
                    canImport = false;
                } else {
                    if (!WorkCenterTypeEnum.LINE.getCode().equals(workCenter.getType())) {
                        importResult.append("工作中心的生产基本单元必须是制造单元；");
                        canImport = false;
                    } else {
                        importDTO.setWorkCenterId(workCenter.getId());
                    }
                }
            }
            //所属车间
            if (StringUtils.isNotBlank(importDTO.getGname())) {
                GridEntity grid = gridService.lambdaQuery()
                        .eq(GridEntity::getGname, importDTO.getGname())
                        .last("limit 1").one();
                if (Objects.isNull(grid)) {
                    importResult.append("车间必须在系统中存在；");
                    canImport = false;
                } else {
                    importDTO.setGid(grid.getGid());
                }
            }
            //制造单元编号、制造单元名称
            if (StringUtils.isBlank(importDTO.getProductionLineCode())) {
                importDTO.setProductionLineCode(RandomUtil.randomString(10));
//                importResult.append("制造单元编号不能为空；");
//                canImport = false;
            } else {
                ProductionLineEntity productionLine = this.getEntityByLineCode(importDTO.getProductionLineCode());
                if (Objects.nonNull(productionLine)) {
                    importResult.append("制造单元编号已存在；");
                    canImport = false;
                }
            }
            if (StringUtils.isBlank(importDTO.getProductionLineName())) {
                importResult.append("制造单元名称不能为空；");
                canImport = false;
            } else {
                ProductionLineEntity productionLine = this.getEntityByLineName(importDTO.getProductionLineName());
                if (Objects.nonNull(productionLine)) {
                    importResult.append("制造单元名称已存在；");
                    canImport = false;
                }
            }
            // 负责人
            if (StringUtils.isBlank(importDTO.getMagNickname())) {
                importResult.append("负责人不能为空；");
                canImport = false;
            } else {
                SysUserEntity mag = sysUserService.lambdaQuery()
                        .eq(SysUserEntity::getNickname, importDTO.getMagNickname())
                        .last("limit 1").one();
                if (Objects.isNull(mag)) {
                    importResult.append("负责人必须在系统中存在；");
                    canImport = false;
                } else {
                    importDTO.setMagName(mag.getUsername());
                    importDTO.setMagPhone(mag.getMobile());
                }
            }
            //控制校验级别
            if (StringUtils.isNotBlank(importDTO.getNetworkStatusName())) {
                Integer networkStatus = NetworkStatusEnum.getCodeByName(importDTO.getNetworkStatusName());
                if (Objects.isNull(networkStatus)) {
                    importResult.append("控制校验级别只能是: 强、弱；");
                    canImport = false;
                } else {
                    importDTO.setNetworkStatus(networkStatus);
                }
            }
            // 是否计算oee
            importDTO.setIsCalOee(StringUtils.isNotBlank(importDTO.getIsCalOeeStr()) && Constant.TRUE.equals(importDTO.getIsCalOeeStr()));
            importDTO.setIsCalBeat(StringUtils.isNotBlank(importDTO.getIsCalBeatStr()) && Constant.TRUE.equals(importDTO.getIsCalBeatStr()));

            importDTO.setVerifyPass(canImport);
            if (Boolean.TRUE.equals(importDTO.getVerifyPass())) {
                canImports.add(importDTO);
                importDTO.setImportResult("数据校验通过");
            } else {
                importDTO.setImportResult(importResult.toString());
            }
        }
        return canImports;
    }

    @Override
    public ImportProgressDTO importProgress() {
        return importProgressService.importProgress(RedisKeyPrefix.PRODUCTION_LINE_IMPORT_PROGRESS);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExcelLogVO importData(MultipartFile file) {
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
//            List<ExcelLineDTO> excels = EasyExcelUtil.read(file.getInputStream(), ExcelLineDTO.class, 0, 1);
            List<ExcelLineDTO> excels = EasyExcelUtil.dynamicColumnRead(file.getInputStream(), ExcelLineDTO.class, 0, 1);
            ExcelLogVO vo = ExcelLogVO.init();
            // 转换成系统已有的
            List<ProductionLineImportDTO> totalImportRecords = JacksonUtil.convertArray(excels, ProductionLineImportDTO.class);
            // 数据校验
            verifyFormat(totalImportRecords);

            String username = userAuthenService.getUsername();
            for (int i = 0; i < totalImportRecords.size(); i++) {
                ProductionLineImportDTO dto = totalImportRecords.get(i);
                if (dto.getVerifyPass()) {
                    this.addEntity(parseToSave(dto), username);
                    vo.addSuccess();
                } else {
                    dto.setImportResult(dto.getImportResult());
                    vo.appendErr("第" + (i + 1) + "个记录异常, msg:" + dto.getImportResult() + ";\n");
                    vo.addFail();
                }
            }
            vo.setImportData(totalImportRecords);
            return vo;
        } catch (IOException e) {
            throw new ResponseException(String.format("excel导入数据错误: %s", e.getMessage()));
        } finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    @Override
    public Map<Integer, String> getIdNameMap(Collection<Integer> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Maps.newHashMap();
        }
        List<ProductionLineEntity> lines = listByIds(ids);
        return lines.stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName));
    }

    @Override
    public Page<ProductionLineListVO> getList2(ProductionLineQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<ProductionLineEntity> page = this.baseMapper.getList(sql, dto.getPage());
        showName(page.getRecords(), dto.getQueryAddition());
        return JacksonUtil.convertPage(page, ProductionLineListVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsertProductionLine(ProductionLineEntity entity) {
        Date now = new Date();
        entity.setUpdateDate(entity.getUpdateDate() == null ? now : entity.getUpdateDate());
        entity.setCreateDate(entity.getCreateDate() == null ? now : entity.getCreateDate());

        ProductionLineEntity existingEntity = this.lambdaQuery()
                .eq(ProductionLineEntity::getProductionLineCode, entity.getProductionLineCode())
                .one();
        if (existingEntity == null) {
            // 新增制造单元
            this.save(entity);
        } else {
            // 更新制造单元
            entity.setProductionLineId(existingEntity.getProductionLineId());
            this.updateById(entity);
        }
    }

    @Override
    public ProductionLineListVO detailV2(ProductionLineDetailQueryDTO dto) {
        // 参数校验：编码和ID至少有一个不为空
        if (StringUtils.isBlank(dto.getProductionLineCode()) && dto.getProductionLineId() == null) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL.fmtDes("制造单元编码和ID至少需要提供一个"));
        }

        ProductionLineEntity entity = null;

        // 优先使用编码查询
        if (StringUtils.isNotBlank(dto.getProductionLineCode())) {
            entity = this.lambdaQuery()
                    .eq(ProductionLineEntity::getProductionLineCode, dto.getProductionLineCode())
                    .one();
        }
        // 编码为空时使用ID查询
        else if (dto.getProductionLineId() != null) {
            entity = this.lambdaQuery()
                    .eq(ProductionLineEntity::getProductionLineId, dto.getProductionLineId())
                    .one();
        }

        if (entity == null) {
            throw new ResponseException(RespCodeEnum.DFS_PRODUCTION_LINE_NOT_FOUND);
        }

        // 使用与列表查询相同的逻辑，获取完整的详情信息
        List<ProductionLineEntity> entities = Collections.singletonList(entity);

        // 显示附加信息
        showName(entities, dto.getQueryAddition());

        return JacksonUtil.convertObject(entity, ProductionLineListVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductionLineSyncResultVO syncProductionLines(List<ProductionLineInsertOrUpdateDTO> dtos) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<ProductionLineSyncResultVO.ProductionLineSyncFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        List<String> insertedCodes = new ArrayList<>();
        List<String> updatedCodes = new ArrayList<>();

        // 批量查询已存在的制造单元，使用Map避免重复查询
        List<String> allProductionLineCodes = dtos.stream()
                .map(ProductionLineInsertOrUpdateDTO::getProductionLineCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        Map<String, ProductionLineEntity> existingProductionLinesMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(allProductionLineCodes)) {
            existingProductionLinesMap = this.lambdaQuery()
                    .in(ProductionLineEntity::getProductionLineCode, allProductionLineCodes)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(ProductionLineEntity::getProductionLineCode, entity -> entity));
        }

        // 批量查询车间信息，避免重复查询
        List<String> gridNames = dtos.stream()
                .map(ProductionLineInsertOrUpdateDTO::getGridName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, GridEntity> gridMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(gridNames)) {
            gridMap = gridService.lambdaQuery()
                    .in(GridEntity::getGname, gridNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(GridEntity::getGname, entity -> entity));
        }

        // 批量查询模型信息，避免重复查询
        List<String> modelNames = dtos.stream()
                .map(ProductionLineInsertOrUpdateDTO::getModelName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, ModelEntity> modelMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(modelNames)) {
            modelMap = modelService.lambdaQuery()
                    .eq(ModelEntity::getType, ModelEnum.LINE.getType())
                    .in(ModelEntity::getName, modelNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(ModelEntity::getName, entity -> entity));
        }

        // 批量查询用户信息，避免重复查询
        List<String> userNames = dtos.stream()
                .map(ProductionLineInsertOrUpdateDTO::getMagName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, SysUserEntity> userMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(userNames)) {
            userMap = sysUserService.lambdaQuery()
                    .in(SysUserEntity::getUsername, userNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(SysUserEntity::getUsername, entity -> entity));
        }

        // 批量查询员工信息，避免重复查询
        List<String> employeeNames = dtos.stream()
                .filter(dto -> !CollectionUtils.isEmpty(dto.getEmployeeName()))
                .flatMap(dto -> dto.getEmployeeName().stream())
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, SysUserEntity> employeeMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(employeeNames)) {
            employeeMap = sysUserService.lambdaQuery()
                    .in(SysUserEntity::getUsername, employeeNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(SysUserEntity::getUsername, entity -> entity));
        }

        for (ProductionLineInsertOrUpdateDTO dto : dtos) {
            String productionLineCode = StringUtils.isNotBlank(dto.getProductionLineCode()) ? dto.getProductionLineCode() : "未知编码";
            try {
                // 转换DTO为实体（使用批量查询的Map数据）
                ProductionLineEntity entity = convertDtoToEntityWithMaps(dto, gridMap, modelMap, userMap, employeeMap);

                // 检查制造单元是否已存在（使用批量查询结果）
                boolean isInsert = !existingProductionLinesMap.containsKey(entity.getProductionLineCode());

                // 调用已有的upsert方法
                upsertProductionLine(entity);

                // 记录成功的操作类型
                if (isInsert) {
                    insertedCodes.add(entity.getProductionLineCode());
                } else {
                    updatedCodes.add(entity.getProductionLineCode());
                }

                resultBuilder.addSuccess(entity.getProductionLineCode());
            } catch (Exception e) {
                log.error("同步制造单元失败，制造单元编码：{}, 错误：{}", productionLineCode, e.getMessage(), e);
                resultBuilder.addFailure(ProductionLineSyncResultVO.ProductionLineSyncFailureVO.builder()
                        .productionLineCode(productionLineCode)
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(e instanceof ResponseException ? ((ResponseException) e).getCode() : RespCodeEnum.DFS_PRODUCTION_LINE_SYNC_ERROR.getMsgCode())
                        .build());
            }
        }
        // 构建结果
        ProductionLineSyncResultVO result = JacksonUtil.convertObject(resultBuilder, ProductionLineSyncResultVO.class);
        result.setInsertedCodes(insertedCodes);
        result.setUpdatedCodes(updatedCodes);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductionLineBatchInsertResultVO batchInsertProductionLines(ProductionLineBatchInsertDTO dto) {
        List<ProductionLineInsertOrUpdateDTO> productionLines = dto.getProductionLines();
        // 使用工具类构建结果
        BatchOperationResultBuilder<ProductionLineBatchInsertResultVO.ProductionLineBatchInsertFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的制造单元，使用Map避免重复查询
        List<String> allProductionLineCodes = productionLines.stream()
                .map(ProductionLineInsertOrUpdateDTO::getProductionLineCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        Map<String, ProductionLineEntity> existingProductionLinesMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(allProductionLineCodes)) {
            existingProductionLinesMap = this.lambdaQuery()
                    .in(ProductionLineEntity::getProductionLineCode, allProductionLineCodes)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(ProductionLineEntity::getProductionLineCode, entity -> entity));
        }

        // 批量查询车间信息，避免重复查询
        List<String> gridNames = productionLines.stream()
                .map(ProductionLineInsertOrUpdateDTO::getGridName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, GridEntity> gridMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(gridNames)) {
            gridMap = gridService.lambdaQuery()
                    .in(GridEntity::getGname, gridNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(GridEntity::getGname, entity -> entity));
        }

        // 批量查询模型信息，避免重复查询
        List<String> modelNames = productionLines.stream()
                .map(ProductionLineInsertOrUpdateDTO::getModelName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, ModelEntity> modelMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(modelNames)) {
            modelMap = modelService.lambdaQuery()
                    .eq(ModelEntity::getType, ModelEnum.LINE.getType())
                    .in(ModelEntity::getName, modelNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(ModelEntity::getName, entity -> entity));
        }

        // 批量查询用户信息，避免重复查询
        List<String> userNames = productionLines.stream()
                .map(ProductionLineInsertOrUpdateDTO::getMagName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, SysUserEntity> userMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(userNames)) {
            userMap = sysUserService.lambdaQuery()
                    .in(SysUserEntity::getUsername, userNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(SysUserEntity::getUsername, entity -> entity));
        }

        // 批量查询员工信息，避免重复查询
        List<String> employeeNames = productionLines.stream()
                .filter(line -> !CollectionUtils.isEmpty(line.getEmployeeName()))
                .flatMap(line -> line.getEmployeeName().stream())
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, SysUserEntity> employeeMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(employeeNames)) {
            employeeMap = sysUserService.lambdaQuery()
                    .in(SysUserEntity::getUsername, employeeNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(SysUserEntity::getUsername, entity -> entity));
        }

        // 第一阶段：验证所有数据并转换为实体
        List<ProductionLineEntity> validEntities = new ArrayList<>();
        for (ProductionLineInsertOrUpdateDTO productionLineDto : productionLines) {
            String productionLineCode = StringUtils.isNotBlank(productionLineDto.getProductionLineCode()) ? productionLineDto.getProductionLineCode() : "未知编码";
            try {
                // 使用批量查询的Map数据进行转换
                ProductionLineEntity entity = convertDtoToEntityWithMaps(productionLineDto, gridMap, modelMap, userMap, employeeMap);

                // 对于批量新增，需要额外检查是否已存在
                if (existingProductionLinesMap.containsKey(entity.getProductionLineCode())) {
                    resultBuilder.addFailure(ProductionLineBatchInsertResultVO.ProductionLineBatchInsertFailureVO.builder()
                            .productionLineCode(entity.getProductionLineCode())
                            .failureReason(RespCodeEnum.DFS_PRODUCTION_LINE_ALREADY_EXISTS.getMsgDes())
                            .errorType(BatchOperationErrorType.DATA_ALREADY_EXISTS)
                            .errorCode(RespCodeEnum.DFS_PRODUCTION_LINE_ALREADY_EXISTS.getMsgCode())
                            .build());
                    continue;
                }

                validEntities.add(entity);
                resultBuilder.addSuccess(entity.getProductionLineCode());

            } catch (Exception e) {
                log.error("批量新增制造单元验证失败，制造单元编码：{}, 错误：{}", productionLineCode, e.getMessage(), e);
                resultBuilder.addFailure(ProductionLineBatchInsertResultVO.ProductionLineBatchInsertFailureVO.builder()
                        .productionLineCode(productionLineCode)
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(e instanceof ResponseException ? ((ResponseException) e).getCode() : RespCodeEnum.DFS_PRODUCTION_LINE_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            ProductionLineBatchInsertResultVO result = JacksonUtil.convertObject(resultBuilder, ProductionLineBatchInsertResultVO.class);
            throw new BatchOperationException("批量新增制造单元操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有操作
        String username = userAuthenService.getUsername();
        for (ProductionLineEntity entity : validEntities) {
            try {
                // 调用已有的addEntity方法，确保业务逻辑完整性
                addEntity(entity, username);
            } catch (Exception e) {
                log.error("批量新增制造单元执行失败，制造单元编码：{}, 错误：{}", entity.getProductionLineCode(), e.getMessage(), e);
                // 执行阶段出现异常，直接抛出触发回滚
                throw new BatchOperationException("批量新增制造单元执行失败，制造单元编码：" + entity.getProductionLineCode() + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, ProductionLineBatchInsertResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductionLineBatchUpdateResultVO batchUpdateProductionLines(ProductionLineBatchUpdateDTO dto) {
        List<ProductionLineUpdateDTO> productionLines = dto.getProductionLines();
        // 使用工具类构建结果
        BatchOperationResultBuilder<ProductionLineBatchUpdateResultVO.ProductionLineBatchUpdateFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的制造单元
        List<String> allProductionLineCodes = productionLines.stream()
                .map(ProductionLineUpdateDTO::getProductionLineCode)
                .distinct()
                .collect(Collectors.toList());
        Map<String, ProductionLineEntity> existingProductionLinesMap = this.lambdaQuery()
                .in(ProductionLineEntity::getProductionLineCode, allProductionLineCodes)
                .list()
                .stream()
                .collect(Collectors.toMap(ProductionLineEntity::getProductionLineCode, entity -> entity));

        // 第一阶段：验证所有数据
        List<ProductionLineEntity> validEntities = new ArrayList<>();
        for (ProductionLineUpdateDTO productionLineDto : productionLines) {
            try {
                // 检查制造单元是否存在（使用批量查询结果）
                ProductionLineEntity existingEntity = existingProductionLinesMap.get(productionLineDto.getProductionLineCode());
                if (existingEntity == null) {
                    // 制造单元不存在，添加到失败列表
                    resultBuilder.addFailure(ProductionLineBatchUpdateResultVO.ProductionLineBatchUpdateFailureVO.builder()
                            .productionLineCode(productionLineDto.getProductionLineCode())
                            .failureReason(RespCodeEnum.DFS_PRODUCTION_LINE_NOT_FOUND.getMsgDes())
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .errorCode(RespCodeEnum.DFS_PRODUCTION_LINE_NOT_FOUND.getMsgCode())
                            .build());
                    continue;
                }

                // 验证必填字段
                if (StringUtils.isBlank(productionLineDto.getProductionLineCode())) {
                    resultBuilder.addFailure(ProductionLineBatchUpdateResultVO.ProductionLineBatchUpdateFailureVO.builder()
                            .productionLineCode(productionLineDto.getProductionLineCode())
                            .failureReason(RespCodeEnum.DFS_PRODUCTION_LINE_CODE_REQUIRED.getMsgDes())
                            .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                            .errorCode(RespCodeEnum.DFS_PRODUCTION_LINE_CODE_REQUIRED.getMsgCode())
                            .build());
                    continue;
                }

                // 转换DTO为实体，正确映射字段名
                ProductionLineEntity entity = JacksonUtil.convertObject(productionLineDto, ProductionLineEntity.class);
                entity.setProductionLineId(existingEntity.getProductionLineId()); // 设置主键
                // 数据库字段是name，而不是productionLineName
                if (StringUtils.isNotBlank(productionLineDto.getProductionLineName())) {
                    entity.setName(productionLineDto.getProductionLineName());
                }
                FieldUtil.copyValueTo(existingEntity, entity);
                validEntities.add(entity);
                resultBuilder.addSuccess(productionLineDto.getProductionLineCode());

            } catch (Exception e) {
                log.error("批量更新制造单元验证失败，制造单元编码：{}, 错误：{}", productionLineDto.getProductionLineCode(), e.getMessage(), e);
                resultBuilder.addFailure(ProductionLineBatchUpdateResultVO.ProductionLineBatchUpdateFailureVO.builder()
                        .productionLineCode(productionLineDto.getProductionLineCode())
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(RespCodeEnum.DFS_PRODUCTION_LINE_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            ProductionLineBatchUpdateResultVO result = JacksonUtil.convertObject(resultBuilder, ProductionLineBatchUpdateResultVO.class);
            throw new BatchOperationException("批量更新制造单元操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有操作
        for (ProductionLineEntity entity : validEntities) {
            try {
                // 调用已有的updateEntity方法，确保业务逻辑完整性
                updateEntity(entity);
            } catch (Exception e) {
                log.error("批量更新制造单元执行失败，制造单元编码：{}, 错误：{}", entity.getProductionLineCode(), e.getMessage(), e);
                // 执行阶段出现异常，直接抛出触发回滚
                throw new BatchOperationException("批量更新制造单元执行失败，制造单元编码：" + entity.getProductionLineCode() + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, ProductionLineBatchUpdateResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductionLineBatchDeleteResultVO batchDeleteProductionLines(ProductionLineDeleteDTO dto) {
        if (CollectionUtils.isEmpty(dto.getProductionLineCodes())) {
            throw new ResponseException(RespCodeEnum.PARAM_EXCEPTION);
        }
        List<String> productionLineCodes = dto.getProductionLineCodes();
        // 使用工具类构建结果
        BatchOperationResultBuilder<ProductionLineBatchDeleteResultVO.ProductionLineBatchDeleteFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的制造单元
        Map<String, ProductionLineEntity> existingProductionLinesMap = this.lambdaQuery()
                .in(ProductionLineEntity::getProductionLineCode, productionLineCodes)
                .list().stream()
                .collect(Collectors.toMap(ProductionLineEntity::getProductionLineCode, entity -> entity));

        // 验证阶段
        for (String productionLineCode : productionLineCodes) {
            try {
                ProductionLineEntity existingEntity = existingProductionLinesMap.get(productionLineCode);
                if (existingEntity == null) {
                    resultBuilder.addFailure(ProductionLineBatchDeleteResultVO.ProductionLineBatchDeleteFailureVO.builder()
                            .productionLineCode(productionLineCode)
                            .failureReason(RespCodeEnum.DFS_PRODUCTION_LINE_NOT_FOUND.getMsgDes())
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .errorCode(RespCodeEnum.DFS_PRODUCTION_LINE_NOT_FOUND.getMsgCode())
                            .build());
                    continue;
                }

                // 验证制造单元状态是否允许删除（可以根据业务需求添加更多校验）
                if (existingEntity.getState() != null && existingEntity.getState() == 1) {
                    resultBuilder.addFailure(ProductionLineBatchDeleteResultVO.ProductionLineBatchDeleteFailureVO.builder()
                            .productionLineCode(productionLineCode)
                            .failureReason(RespCodeEnum.DFS_PRODUCTION_LINE_STATE_INVALID.getMsgDes())
                            .errorType(BatchOperationErrorType.INVALID_STATE)
                            .errorCode(RespCodeEnum.DFS_PRODUCTION_LINE_STATE_INVALID.getMsgCode())
                            .build());
                    continue;
                }

                resultBuilder.addSuccess(productionLineCode);

            } catch (Exception e) {
                log.error("批量删除制造单元验证失败，制造单元编码：{}, 错误：{}", productionLineCode, e.getMessage(), e);
                resultBuilder.addFailure(ProductionLineBatchDeleteResultVO.ProductionLineBatchDeleteFailureVO.builder()
                        .productionLineCode(productionLineCode)
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(RespCodeEnum.DFS_PRODUCTION_LINE_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            ProductionLineBatchDeleteResultVO result = JacksonUtil.convertObject(resultBuilder, ProductionLineBatchDeleteResultVO.class);
            throw new BatchOperationException("批量删除制造单元操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 执行删除操作
        for (String productionLineCode : resultBuilder.getSuccessCodes()) {
            try {
                ProductionLineEntity existingEntity = existingProductionLinesMap.get(productionLineCode);
                // 调用已有的deleteLine方法，确保业务逻辑完整性
                deleteLine(existingEntity.getProductionLineId());
            } catch (Exception e) {
                log.error("批量删除制造单元执行失败，制造单元编码：{}, 错误：{}", productionLineCode, e.getMessage(), e);
                // 执行阶段出现异常，直接抛出触发回滚
                throw new BatchOperationException("批量删除制造单元执行失败，制造单元编码：" + productionLineCode + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, ProductionLineBatchDeleteResultVO.class);
    }

    /**
     * 将DTO转换为实体并进行数据校验和关联（使用批量查询的Map数据）
     *
     * @param dto         制造单元DTO
     * @param gridMap     车间Map
     * @param modelMap    模型Map
     * @param userMap     用户Map
     * @param employeeMap 员工Map
     */
    private ProductionLineEntity convertDtoToEntityWithMaps(ProductionLineInsertOrUpdateDTO dto,
                                                            Map<String, GridEntity> gridMap,
                                                            Map<String, ModelEntity> modelMap,
                                                            Map<String, SysUserEntity> userMap,
                                                            Map<String, SysUserEntity> employeeMap) {
        // 1. 校验车间名称并获取相关信息（如果提供了车间名称）
        GridEntity grid = null;
        if (StringUtils.isNotBlank(dto.getGridName())) {
            grid = gridMap.get(dto.getGridName());
            if (grid == null) {
                throw new ResponseException("车间名称不存在：" + dto.getGridName());
            }
        }

        // 2. 校验制造单元类型名称并获取模型信息
        ModelEntity model = modelMap.get(dto.getModelName());
        if (model == null) {
            throw new ResponseException("制造单元类型名称不存在：" + dto.getModelName());
        }

        // 3. 校验管理员账号并获取用户信息
        SysUserEntity user = userMap.get(dto.getMagName());
        if (user == null) {
            throw new ResponseException("管理员账号不存在：" + dto.getMagName());
        }

        // 4. 校验绑定的员工账号（如果提供了员工列表）
        if (!CollectionUtils.isEmpty(dto.getEmployeeName())) {
            List<String> notFoundEmployees = dto.getEmployeeName().stream()
                    .filter(empName -> !employeeMap.containsKey(empName))
                    .collect(Collectors.toList());

            if (!notFoundEmployees.isEmpty()) {
                throw new ResponseException("员工账号不存在：" + String.join(", ", notFoundEmployees));
            }
        }

        // 5. 处理编码生成和校验
        String productionLineCode = dto.getProductionLineCode();
        if (StringUtils.isBlank(productionLineCode)) {
            // 编码为空，自动生成UUID
            productionLineCode = UUID.randomUUID().toString().replace("-", "");
        }

        // 6. 构建实体
        ProductionLineEntity entity = ProductionLineEntity.builder()
                .name(dto.getProductionLineName())  // 数据库字段是name
                .productionLineCode(productionLineCode)
                .gid(grid != null ? grid.getGid() : null)
                .aid(grid != null ? grid.getAid() : null)
                .modelId(model.getId())
                .place(dto.getPlace())
                .magName(dto.getMagName())
                .magNickname(user.getNickname())
                .magPhone(user.getMobile())
                .createDate(dto.getCreateTime() != null ? dto.getCreateTime() : new Date())
                .updateDate(dto.getUpdateTime() != null ? dto.getUpdateTime() : new Date())
                .createBy(dto.getCreateBy())
                .updateBy(dto.getUpdateBy())
                .state(ProductionLineStateEnum.UNUSED.getCode())
                .active(true)
                .employeeName(dto.getEmployeeName())
                .build();

        return entity;
    }
}



