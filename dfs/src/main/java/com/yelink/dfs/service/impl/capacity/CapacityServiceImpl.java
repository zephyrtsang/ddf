package com.yelink.dfs.service.impl.capacity;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.capacity.CapacityEntity;
import com.yelink.dfs.entity.capacity.DefaultCapacityEntity;
import com.yelink.dfs.entity.capacity.dto.CapacityExcelDTO;
import com.yelink.dfs.entity.capacity.dto.CapacityGetDTO;
import com.yelink.dfs.entity.capacity.dto.CapacityImportDTO;
import com.yelink.dfs.entity.capacity.dto.CapacitySelectDTO;
import com.yelink.dfs.entity.capacity.dto.DefaultCapacityDTO;
import com.yelink.dfs.entity.capacity.dto.DefaultCapacityUpdateDTO;
import com.yelink.dfs.entity.capacity.dto.ProductionResourceDTO;
import com.yelink.dfs.entity.capacity.vo.CapacityVO;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderDeviceRelevanceEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderLineRelevanceEntity;
import com.yelink.dfs.entity.order.WorkOrderTeamRelevanceEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.mapper.capacity.CapacityMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.capacity.DefaultCapacityService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderDeviceRelevanceService;
import com.yelink.dfs.service.order.WorkOrderExtendService;
import com.yelink.dfs.service.order.WorkOrderLineRelevanceService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.order.WorkOrderTeamRelevanceService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfs.service.user.TeamTypeDefService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.cache.RedisCache;
import com.yelink.dfscommon.constant.CapacityUnitEnum;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.UploadFileCodeEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.ExcelTemplateSetDTO;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.entity.dfs.TeamTypeDefEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.PathUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-18 16:12
 */
@Service
@Slf4j
public class CapacityServiceImpl extends ServiceImpl<CapacityMapper, CapacityEntity> implements CapacityService {
    @Resource
    private ProductionLineService lineService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private MaterialService materialService;
    @Resource
    private WorkOrderExtendService workOrderExtendService;
    @Resource
    private WorkOrderBasicUnitRelationService basicUnitRelationService;
    @Resource
    private DictService dictService;
    @Resource
    private ModelService modelService;
    @Resource
    private UploadService uploadService;
    @Resource
    private ImportProgressService importProgressService;
    @Resource
    private ImportDataRecordService importDataRecordService;
    @Resource
    protected MessagePushToKafkaService messagePushToKafkaService;
    private final static String STANDARD_CAPACITY_NAME = "每月标准产能";
    private final static String STANDARD = "standard";
    private final static String CAPACITY_SERVICE_GET_CAPACITY_CACHE_PREFIX = "CapacityServiceImpl_getCapacity:*";
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private MessagePushToKafkaService kafkaService;
    @Resource
    private SysTeamService teamService;
    @Resource
    private TeamTypeDefService teamTypeDefService;
    @Resource
    private WorkCenterService workCenterService;
    @Resource
    private AreaService areaService;
    @Resource
    private DefaultCapacityService defaultCapacityService;
    @Resource
    private WorkOrderLineRelevanceService workOrderLineRelevanceService;
    @Resource
    private WorkOrderDeviceRelevanceService workOrderDeviceRelevanceService;
    @Resource
    private WorkOrderTeamRelevanceService workOrderTeamRelevanceService;

    @Override
    public Page<CapacityEntity> getList(CapacitySelectDTO selectDTO) {
        LambdaQueryWrapper<CapacityEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(selectDTO.getProductBasicUnitCode()), CapacityEntity::getProductionBasicUnitCode, selectDTO.getProductBasicUnitCode())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialCode()), CapacityEntity::getMaterialCode, selectDTO.getMaterialCode())
                .like(StringUtils.isNotBlank(selectDTO.getProductionBasicUnitTypeName()), CapacityEntity::getProductionBasicUnitTypeName, selectDTO.getProductionBasicUnitTypeName())
        ;
        if (StringUtils.isNotBlank(selectDTO.getProductBasicUnitIds())) {
            List<String> productionBasicUnitIds = Arrays.asList(selectDTO.getProductBasicUnitIds().split(Constant.SEP));
            wrapper.in(CapacityEntity::getProductionBasicUnitId, productionBasicUnitIds);
        }
        if (StringUtils.isNotBlank(selectDTO.getProductBasicUnitCodes())) {
            List<String> productionBasicUnitCodes = Arrays.asList(selectDTO.getProductBasicUnitCodes().split(Constant.SEP));
            wrapper.in(CapacityEntity::getProductionBasicUnitCode, productionBasicUnitCodes);
        }
        if (StringUtils.isNotBlank(selectDTO.getProductBasicUnitNames())) {
            List<String> productionBasicUnitNames = Arrays.asList(selectDTO.getProductBasicUnitNames().split(Constant.SEP));
            wrapper.in(CapacityEntity::getProductionBasicUnitName, productionBasicUnitNames);
        }
        if (StringUtils.isNotBlank(selectDTO.getMaterialName())) {
            List<MaterialEntity> materialEntities = materialService.lambdaQuery().like(MaterialEntity::getName, selectDTO.getMaterialName()).list();
            if (CollectionUtils.isEmpty(materialEntities)) {
                return new Page<>();
            }
            List<String> materialCodes = materialEntities.stream().map(MaterialEntity::getCode).collect(Collectors.toList());
            wrapper.in(CapacityEntity::getMaterialCode, materialCodes);
        }
        if (StringUtils.isNotBlank(selectDTO.getWorkCenterTypeNames())) {
            List<String> workCenterTypeNames = Arrays.asList(selectDTO.getWorkCenterTypeNames().split(Constant.SEP));
            wrapper.in(CapacityEntity::getWorkCenterType, WorkCenterTypeEnum.getCodesByNames(workCenterTypeNames));
        }
        if (StringUtils.isNotBlank(selectDTO.getWorkCenterName())) {
            List<Integer> workCenterIds = workCenterService.lambdaQuery().like(WorkCenterEntity::getName, selectDTO.getWorkCenterName())
                    .list().stream()
                    .map(WorkCenterEntity::getId)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(workCenterIds)) {
                return new Page<>();
            }
            wrapper.in(CapacityEntity::getWorkCenterId, workCenterIds);
        }
        if (StringUtils.isNotBlank(selectDTO.getAreaName())) {
            List<String> areaCodes = areaService.lambdaQuery().like(AreaEntity::getAname, selectDTO.getAreaName())
                    .list().stream()
                    .map(AreaEntity::getAcode)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(areaCodes)) {
                return new Page<>();
            }
            wrapper.in(CapacityEntity::getAreaCode, areaCodes);
        }
        if (StringUtils.isNotBlank(selectDTO.getMaterialTypeName())) {
            List<Integer> materialTypeIds = dictService.lambdaQuery().eq(DictEntity::getType, Constant.MATERIAL_TYPE)
                    .like(DictEntity::getName, selectDTO.getMaterialTypeName())
                    .list().stream()
                    .map(DictEntity::getId)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(materialTypeIds)) {
                return new Page<>();
            }
            wrapper.in(CapacityEntity::getMaterialType, materialTypeIds);
        }
        wrapper.orderByDesc(CapacityEntity::getCapacityId);
        Page<CapacityEntity> page = new Page<>();
        if (selectDTO.getCurrent() == null || selectDTO.getSize() == null) {
            List<CapacityEntity> list = list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()), wrapper);
        }
        showName(page.getRecords());
        return page;
    }

    private void showName(List<CapacityEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<String> materialCodes = list.stream().map(CapacityEntity::getMaterialCode).distinct().collect(Collectors.toList());
        List<MaterialEntity> materialEntities = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list();
        Map<String, MaterialEntity> materialMap = materialEntities.stream().collect(Collectors.toMap(MaterialEntity::getCode, o -> o));
        Map<String, String> areaMap = areaService.list().stream().collect(Collectors.toMap(AreaEntity::getAcode, AreaEntity::getAname));
        Map<Integer, String> workCenterMap = workCenterService.list().stream().collect(Collectors.toMap(WorkCenterEntity::getId, WorkCenterEntity::getName));
        Map<Integer, String> materialTypeMap = dictService.lambdaQuery().eq(DictEntity::getType, Constant.MATERIAL_TYPE).list().stream().collect(Collectors.toMap(DictEntity::getId, DictEntity::getName));

        for (CapacityEntity entity : list) {
            entity.setMaterialFields(materialMap.get(entity.getMaterialCode()));
            entity.setWorkCenterTypeName(WorkCenterTypeEnum.getNameByCode(entity.getWorkCenterType()));
            entity.setCapacityUnitName(CapacityUnitEnum.getNameByCode(entity.getCapacityUnit()));
            entity.setAreaName(areaMap.get(entity.getAreaCode()));
            entity.setWorkCenterName(workCenterMap.get(entity.getWorkCenterId()));
            entity.setMaterialTypeName(materialTypeMap.get(entity.getMaterialType()));
        }
    }

    @Override
    public boolean addCapacity(CapacityEntity entity) {
        presetCapacity(entity);
        // 重复产能判断
        dealCapacityRepeat(entity, true);
        boolean save = save(entity);
        // 删除所有以CapacityServiceImpl_getCapacity:开头的缓存
        redisTemplate.delete(redisTemplate.keys(CAPACITY_SERVICE_GET_CAPACITY_CACHE_PREFIX));
        if (save) {
            //删除缓存
            redisTemplate.delete(RedisKeyPrefix.getCapacityKey(entity.getProductionBasicUnitCode(), entity.getMaterialCode()));
            //推送消息
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CAPACITY_ADD_MESSAGE);
            return true;
        }
        return false;
    }

    private void presetCapacity(CapacityEntity entity) {
        if (entity.getMaterialId() != null) {
            MaterialEntity materialEntity = materialService.getById(entity.getMaterialId());
            entity.setMaterialCode(materialEntity.getCode());
            entity.setMaterialType(materialEntity.getType());
        }
        // 防止前端传入空字符串，导致一些逻辑处理有问题，这里设置为null
        entity.setAreaCode(StringUtils.isNotBlank(entity.getAreaCode()) ? entity.getAreaCode() : null);
        entity.setWorkCenterType(StringUtils.isNotBlank(entity.getWorkCenterType()) ? entity.getWorkCenterType() : null);
        entity.setProductionBasicUnitName(StringUtils.isNotBlank(entity.getProductionBasicUnitName()) ? entity.getProductionBasicUnitName() : null);
        entity.setProductionBasicUnitCode(StringUtils.isNotBlank(entity.getProductionBasicUnitCode()) ? entity.getProductionBasicUnitCode() : null);
        entity.setProductionBasicUnitTypeName(StringUtils.isNotBlank(entity.getProductionBasicUnitTypeName()) ? entity.getProductionBasicUnitTypeName() : null);
        entity.setMaterialCode(StringUtils.isNotBlank(entity.getMaterialCode()) ? entity.getMaterialCode() : null);
    }

    private void dealCapacityRepeat(CapacityEntity entity, boolean isAdd) {
        CapacityEntity existEntity = getCapacityEntity(entity);
        if (isAdd && existEntity != null) {
            throw new ResponseException(RespCodeEnum.DUPLICATE_CAPACITY_CONFIGURATION);
        }
        if (!isAdd && existEntity != null && !entity.getCapacityId().equals(existEntity.getCapacityId())) {
            throw new ResponseException(RespCodeEnum.DUPLICATE_CAPACITY_CONFIGURATION);
        }
    }

    private CapacityEntity getCapacityEntity(CapacityEntity entity) {
        LambdaQueryWrapper<CapacityEntity> wrapper = new LambdaQueryWrapper<>();
        // 物料类型
        if (entity.getMaterialType() != null) {
            wrapper.eq(CapacityEntity::getMaterialType, entity.getMaterialType());
        } else {
            wrapper.isNull(CapacityEntity::getMaterialType);
        }
        // 物料ID
        if (entity.getMaterialId() != null) {
            wrapper.eq(CapacityEntity::getMaterialId, entity.getMaterialId());
        } else {
            wrapper.isNull(CapacityEntity::getMaterialId);
        }
        // 工作中心ID
        if (Objects.nonNull(entity.getWorkCenterId())) {
            wrapper.eq(CapacityEntity::getWorkCenterId, entity.getWorkCenterId());
        } else {
            wrapper.isNull(CapacityEntity::getWorkCenterId);
        }
        // 工作中心类型
        if (StringUtils.isNotBlank(entity.getWorkCenterType())) {
            wrapper.eq(CapacityEntity::getWorkCenterType, entity.getWorkCenterType());
        } else {
            wrapper.isNull(CapacityEntity::getWorkCenterType);
        }
        // 生产基本单元类型
        if (entity.getProductionBasicUnitType() != null) {
            wrapper.eq(CapacityEntity::getProductionBasicUnitType, entity.getProductionBasicUnitType());
        } else {
            wrapper.isNull(CapacityEntity::getProductionBasicUnitType);
        }
        // 生产基本单元编码
        if (StringUtils.isNotBlank(entity.getProductionBasicUnitCode())) {
            wrapper.eq(CapacityEntity::getProductionBasicUnitCode, entity.getProductionBasicUnitCode());
        } else {
            wrapper.isNull(CapacityEntity::getProductionBasicUnitCode);
        }
        // 厂区编码
        if (StringUtils.isNotBlank(entity.getAreaCode())) {
            wrapper.eq(CapacityEntity::getAreaCode, entity.getAreaCode());
        } else {
            wrapper.isNull(CapacityEntity::getAreaCode);
        }
        return this.getOne(wrapper);
    }

    @Override
    public boolean editCapacity(CapacityEntity entity) {
        presetCapacity(entity);
        //重复产能判断
        dealCapacityRepeat(entity, false);
        LambdaUpdateWrapper<CapacityEntity> updateWrapper = Wrappers.lambdaUpdate(CapacityEntity.class).eq(CapacityEntity::getCapacityId, entity.getCapacityId())
                .set(CapacityEntity::getMaterialId, entity.getMaterialId())
                .set(CapacityEntity::getMaterialType, entity.getMaterialType())
                .set(CapacityEntity::getMaterialCode, entity.getMaterialCode())
                .set(CapacityEntity::getProductionBasicUnitCode, entity.getProductionBasicUnitCode())
                .set(CapacityEntity::getProductionBasicUnitName, entity.getProductionBasicUnitName())
                .set(CapacityEntity::getWorkCenterType, entity.getWorkCenterType())
                .set(CapacityEntity::getCapacity, entity.getCapacity())
                .set(CapacityEntity::getUnitType, entity.getUnitType())
                .set(CapacityEntity::getAreaCode, entity.getAreaCode())
                .set(CapacityEntity::getWorkCenterId, entity.getWorkCenterId())
                .set(CapacityEntity::getProductionBasicUnitType, entity.getProductionBasicUnitType())
                .set(CapacityEntity::getProductionBasicUnitTypeName, entity.getProductionBasicUnitTypeName())
                .set(CapacityEntity::getCapacityUnit, entity.getCapacityUnit())
                .set(CapacityEntity::getUpdateTime, new Date())
                .set(CapacityEntity::getTheoryStaffNum, entity.getTheoryStaffNum());
        boolean update = update(updateWrapper);
        // 删除所有以CapacityServiceImpl_getCapacity:开头的缓存
        redisTemplate.delete(redisTemplate.keys(CAPACITY_SERVICE_GET_CAPACITY_CACHE_PREFIX));
        if (update) {
            //删除缓存
            redisTemplate.delete(RedisKeyPrefix.getCapacityKey(entity.getProductionBasicUnitCode(), entity.getMaterialCode()));
            //推送消息
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CAPACITY_UPDATE_MESSAGE);
            return true;
        }
        return false;
    }

    @Override
    public CapacityEntity getDetail(Integer capacityId) {
        return this.getById(capacityId);
    }

//    /**
//     * 导入产能Excel
//     *
//     * @param file
//     * @param username
//     * @return
//     * @throws IOException
//     */
//    @Override
//    public ImportDTO importExcel(MultipartFile file, String username) {
//        ImportDTO importDTO = ImportDTO.builder().build();
//        if (file.isEmpty() || !ExcelUtil.isExcelFile(file.getOriginalFilename())) {
//            return importDTO;
//        }
//        List<CapacityExcelDTO> dtos = EasyExcelUtil.analysisExcel(file, CapacityExcelDTO.class);
//        if (CollectionUtils.isEmpty(dtos)) {
//            return importDTO;
//        }
//        // 根据工作中心类型找到对应实例
//        Map<String, Object> basicUnitMap = getProductionBasicUnitMap(dtos);
//
//        //找出物料
//        List<String> dtoMaterialCodes = dtos.stream().map(CapacityExcelDTO::getMaterialCode)
//                .filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
//        List<MaterialEntity> materials = materialService.getMaterialsByCodes(dtoMaterialCodes);
//        Map<String, MaterialEntity> materialMap = materials.stream().collect(Collectors.toMap(MaterialEntity::getCode, o -> o));
//        Set<String> materialCodeSet = materialMap.keySet();
//        // 校验数据合法性
//        List<CapacityExcelDTO> correct = judgeIsLegitAndGetDTOS(dtos, basicUnitMap, materialMap, materialCodeSet);
//        if (CollectionUtils.isEmpty(correct)) {
//            importDTO.setWrong(dtos);
//            return importDTO;
//        }
//        // 校验数据自身重复
//        Map<String, CapacityExcelDTO> dtoMap = correct.stream().collect(Collectors.toMap(o -> {
//            String code = StringUtils.isBlank(o.getMaterialCode()) ? Constant.ALL_PRODUCT_CODE : o.getMaterialCode();
//            // 基本生产单元非必填
//            String productionBasicUnitCode;
//            if (StringUtils.isNoneBlank(o.getWorkCenterTypeName(), o.getProductionBasicUnitCode())) {
//                productionBasicUnitCode = o.getWorkCenterTypeName() + Constant.UNDERLINE + o.getProductionBasicUnitCode();
//            } else {
//                productionBasicUnitCode = null;
//            }
//            return productionBasicUnitCode + ";" + code;
//        }, o -> o, (o1, o2) -> {
//            o1.setReason("导入数据重复");
//            return o2;
//        }));
//        //校验数据是否已存在
//        LambdaQueryWrapper<CapacityEntity> wrapper = new LambdaQueryWrapper<>();
//        wrapper.in(CapacityEntity::getMaterialCode, materialCodeSet);
//        List<CapacityEntity> list = this.list(wrapper);
//        List<String> exists = list.stream().map(o -> o.getWorkCenterType() + Constant.UNDERLINE + o.getProductionBasicUnitCode() + ";" + o.getMaterialCode()).collect(Collectors.toList());
//        List<CapacityExcelDTO> dtoList = dtoMap.keySet().stream().filter(o -> {
//            if (exists.contains(o)) {
//                CapacityExcelDTO dto = dtoMap.get(o);
//                dto.setReason("该产能数据已存在");
//            }
//            return !exists.contains(o);
//        }).map(dtoMap::get).collect(Collectors.toList());
//        if (CollectionUtils.isNotEmpty(dtoList)) {
//            dtos.removeAll(dtoList);
//            ArrayList<CapacityEntity> entities = new ArrayList<>(dtoList.size());
//            for (CapacityExcelDTO dto : dtoList) {
//                String productionBasicUnitCode = StringUtils.isEmpty(dto.getWorkCenterTypeName()) || StringUtils.isEmpty(dto.getProductionBasicUnitCode()) ?
//                        null : dto.getWorkCenterTypeName() + Constant.UNDERLINE + dto.getProductionBasicUnitCode();
//                CapacityEntity.CapacityEntityBuilder builder = CapacityEntity.builder()
//                        .capacity(dto.getCapacity())
//                        .workCenterTypeName(dto.getWorkCenterTypeName())
//                        .theoryStaffNum(dto.getTheoryStaffNum())
//                        .unitType(dto.getUnitType())
//                        .createBy(username);
//                // 根据工作中心类型获取对应实体类
//                getEntityByWorkCenterType(basicUnitMap, dto, productionBasicUnitCode, builder);
//                CapacityEntity build = builder.build();
//                entities.add(build);
//                String materialCode = dto.getMaterialCode();
//                if (StringUtils.isBlank(materialCode)) {
//                    build.setMaterialId(Constant.ALL_PRODUCT_ID);
//                    build.setMaterialCode(Constant.ALL_PRODUCT_CODE);
//                    build.setMaterialName(Constant.ALL_PRODUCT_CODE);
//                } else {
//                    MaterialEntity materialEntity = materialMap.get(materialCode);
//                    build.setMaterialId(materialEntity.getId());
//                    build.setMaterialCode(materialCode);
//                    build.setMaterialName(materialEntity.getName());
//                }
//            }
//            importDTO.setList(entities);
//        }
//        importDTO.setWrong(dtos);
//        return importDTO;
//    }

    /**
     * 根据工作中心类型获取对应实体类
     */
    /*private void getEntityByWorkCenterType(Map<String, Object> basicUnitMap, CapacityExcelDTO dto, String productionBasicUnitCode, CapacityEntity.CapacityEntityBuilder builder) {
        if (!StringUtils.isBlank(productionBasicUnitCode)) {
            Object basicUnitObject = basicUnitMap.get(productionBasicUnitCode);
            WorkCenterTypeEnum workCenterTypeEnum = WorkCenterTypeEnum.getByName(dto.getWorkCenterTypeName());
            switch (workCenterTypeEnum) {
                case LINE:
                    ProductionLineEntity lineEntity = JacksonUtil.convertObject(basicUnitObject, ProductionLineEntity.class);
                    builder.workCenterType(workCenterTypeEnum.getCode())
                            .productionBasicUnitId(lineEntity.getProductionLineId())
                            .productionBasicUnitCode(lineEntity.getProductionLineCode())
                            .productionBasicUnitName(lineEntity.getName());
                    break;
                case TEAM:
                    SysTeamEntity teamEntity = JacksonUtil.convertObject(basicUnitObject, SysTeamEntity.class);
                    builder.workCenterType(workCenterTypeEnum.getCode())
                            .productionBasicUnitId(teamEntity.getId())
                            .productionBasicUnitCode(teamEntity.getTeamCode())
                            .productionBasicUnitName(teamEntity.getTeamName());
                    break;
                case DEVICE:
                    DeviceEntity deviceEntity = JacksonUtil.convertObject(basicUnitObject, DeviceEntity.class);
                    builder.workCenterType(workCenterTypeEnum.getCode())
                            .productionBasicUnitId(deviceEntity.getDeviceId())
                            .productionBasicUnitCode(deviceEntity.getDeviceCode())
                            .productionBasicUnitName(deviceEntity.getDeviceName());
                    break;
                default:
                    break;
            }
        }
    }*/

    /**
     * 根据工作中心类型找到对应实例
     */
    private Map<String, Object> getProductionBasicUnitMap(List<CapacityImportDTO> dtos) {
        Map<String, Object> basicUnitMap = new HashMap<>();
        ArrayList<CapacityImportDTO> distinctBasicUnitList = dtos.stream().filter(o -> StringUtils.isNoneBlank(o.getWorkCenterTypeName(), o.getProductionBasicUnitCode()))
                .collect(Collectors.collectingAndThen(Collectors.toCollection(() ->
                        new TreeSet<>(Comparator.comparing(o -> o.getWorkCenterTypeName() + Constant.UNDERLINE + o.getProductionBasicUnitCode()))), ArrayList::new));
        for (CapacityImportDTO excelDTO : distinctBasicUnitList) {
            String key = excelDTO.getWorkCenterTypeName() + Constant.UNDERLINE + excelDTO.getProductionBasicUnitCode();
            WorkCenterTypeEnum workCenterTypeEnum = WorkCenterTypeEnum.getByName(excelDTO.getWorkCenterTypeName());
            if (workCenterTypeEnum == null) {
                continue;
            }
            switch (workCenterTypeEnum) {
                case LINE:
                    ProductionLineEntity lineEntity = lineService.lambdaQuery().eq(ProductionLineEntity::getProductionLineCode, excelDTO.getProductionBasicUnitCode()).one();
                    if (Objects.isNull(lineEntity)) {
                        continue;
                    }
                    basicUnitMap.put(key, lineEntity);
                    break;
                case TEAM:
                    SysTeamEntity teamEntity = teamService.lambdaQuery().eq(SysTeamEntity::getTeamCode, excelDTO.getProductionBasicUnitCode()).one();
                    if (Objects.isNull(teamEntity)) {
                        continue;
                    }
                    basicUnitMap.put(key, teamEntity);
                    break;
                case DEVICE:
                    DeviceEntity deviceEntity = deviceService.lambdaQuery().eq(DeviceEntity::getDeviceCode, excelDTO.getProductionBasicUnitCode()).one();
                    if (Objects.isNull(deviceEntity)) {
                        continue;
                    }
                    basicUnitMap.put(key, deviceEntity);
                    break;
                default:
                    break;
            }
        }
        return basicUnitMap;
    }

    /**
     * 根据工作中心类型找到对应实例类型
     */
    private Map<String, Object> getProductionBasicUnitTypeMap(List<CapacityImportDTO> dtos) {
        Map<String, Object> basicUnitTypeMap = new HashMap<>();
        ArrayList<CapacityImportDTO> distinctBasicUnitList = dtos.stream().filter(o -> StringUtils.isNoneBlank(o.getWorkCenterTypeName(), o.getProductionBasicUnitTypeName()))
                .collect(Collectors.collectingAndThen(Collectors.toCollection(() ->
                        new TreeSet<>(Comparator.comparing(o -> o.getWorkCenterTypeName() + Constant.UNDERLINE + o.getProductionBasicUnitTypeName()))), ArrayList::new));
        for (CapacityImportDTO excelDTO : distinctBasicUnitList) {
            String key = excelDTO.getWorkCenterTypeName() + Constant.UNDERLINE + excelDTO.getProductionBasicUnitTypeName();
            WorkCenterTypeEnum workCenterTypeEnum = WorkCenterTypeEnum.getByName(excelDTO.getWorkCenterTypeName());
            if (workCenterTypeEnum == null) {
                continue;
            }
            switch (workCenterTypeEnum) {
                case LINE:
                    ModelEntity modelEntity = modelService.lambdaQuery().eq(ModelEntity::getType, ModelEnum.LINE.getType()).eq(ModelEntity::getName, excelDTO.getProductionBasicUnitTypeName()).one();
                    if (Objects.isNull(modelEntity)) {
                        continue;
                    }
                    basicUnitTypeMap.put(key, modelEntity);
                    break;
                case TEAM:
                    TeamTypeDefEntity teamTypeDefEntity = teamTypeDefService.lambdaQuery().eq(TeamTypeDefEntity::getTypeDefName, excelDTO.getProductionBasicUnitTypeName()).one();
                    if (Objects.isNull(teamTypeDefEntity)) {
                        continue;
                    }
                    basicUnitTypeMap.put(key, teamTypeDefEntity);
                    break;
                case DEVICE:
                    modelEntity = modelService.lambdaQuery().eq(ModelEntity::getType, ModelEnum.DEVICE.getType()).eq(ModelEntity::getName, excelDTO.getProductionBasicUnitTypeName()).one();
                    if (Objects.isNull(modelEntity)) {
                        continue;
                    }
                    basicUnitTypeMap.put(key, modelEntity);
                    break;
                default:
                    break;
            }
        }
        return basicUnitTypeMap;
    }

    /**
     * 导出excel
     *
     * @param response
     */
    @Override
    public void exportExcel(CapacitySelectDTO selectDTO, HttpServletResponse response) throws IOException {
        Page<CapacityEntity> page = getList(selectDTO);
        List<CapacityEntity> list = page.getRecords();
        String jsonString = JSONObject.toJSONString(list);
        List<CapacityExcelDTO> dtos = JSONArray.parseArray(jsonString, CapacityExcelDTO.class);
        EasyExcelUtil.export(response, "capacityExcel", "Sheet1", dtos, CapacityExcelDTO.class);
    }

    /**
     * 保存导入的列表
     *
     * @param list
     */
    @Override
    public void saveImport(List<CapacityEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Date now = new Date();
        for (CapacityEntity capacityEntity : list) {
            capacityEntity.setCreateTime(now);
            boolean save = this.save(capacityEntity);
            if (save) {
                //推送消息
                messagePushToKafkaService.pushNewMessage(capacityEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CAPACITY_ADD_MESSAGE);
            }
        }
    }

    @Override
    public List<DictEntity> getDefaultStandardCapacity() {
        List<DictEntity> dictEntities = new ArrayList<>();
        // 工厂产能
        DictEntity factoryCapacity = dictService.getOne(Wrappers.lambdaQuery(DictEntity.class).eq(DictEntity::getType, Constant.FACTORY_CAPACITY));
        if (Objects.isNull(factoryCapacity)) {
            // 初始化工厂产能
            DictEntity build = DictEntity.builder()
                    .code("0")
                    .name("工厂")
                    .type(Constant.FACTORY_CAPACITY)
                    .createTime(new Date())
                    .build();
            dictService.save(build);
        }
        dictEntities.add(factoryCapacity);
        // 每月产能
        LambdaQueryWrapper<DictEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DictEntity::getCode, Constant.MONTHLY_STANDARD_CAPACITY)
                .eq(DictEntity::getName, STANDARD_CAPACITY_NAME)
                .eq(DictEntity::getType, STANDARD)
                .orderByDesc(DictEntity::getId)
                .last("limit 1");
        DictEntity monthlyCapacity = dictService.getOne(queryWrapper);
        if (monthlyCapacity == null) {
            // 初始化每月产能
            DictEntity build = DictEntity.builder()
                    .code(Constant.MONTHLY_STANDARD_CAPACITY)
                    .name(STANDARD_CAPACITY_NAME)
                    .type(STANDARD)
                    .createTime(new Date())
                    .des("0")
                    .build();
            dictService.save(build);
            //推送kafka消息
            messagePushToKafkaService.pushNewMessage(CapacityEntity.builder().capacity(Double.valueOf(build.getDes())).build(),
                    Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CAPACITY_STANDARD_ADD_MESSAGE);
        }
        dictEntities.add(monthlyCapacity);
        // 查询默认产能取值逻辑
        DictEntity valueLogic = dictService.lambdaQuery().eq(DictEntity::getType, Constant.DEFAULT_CAPACITY_VALUE_LOGIC).eq(DictEntity::getDes, Constant.TRUES).one();
        dictEntities.add(valueLogic);
        return dictEntities;
    }

    @Override
    public Double getYieldByCapacity(String productionBasicUnitCode, String materialCode) {
        String capacityKey = RedisKeyPrefix.getCapacityKey(productionBasicUnitCode, materialCode);

        if (redisTemplate.hasKey(capacityKey)) {
            CapacityEntity capacityEntity = JSON.parseObject((String) redisTemplate.opsForValue().get(capacityKey), CapacityEntity.class);
            if (capacityEntity != null) {
                return capacityEntity.getCapacity();
            }
            return null;
        }

        LambdaQueryWrapper<CapacityEntity> wrapper = new LambdaQueryWrapper<>();
        if (productionBasicUnitCode == null) {
            wrapper.isNull(CapacityEntity::getProductionBasicUnitCode);
        } else {
            wrapper.eq(CapacityEntity::getProductionBasicUnitCode, productionBasicUnitCode);
        }
        wrapper.eq(CapacityEntity::getMaterialCode, materialCode);
        CapacityEntity one = getOne(wrapper);
        redisTemplate.opsForValue().set(capacityKey, JSON.toJSONString(one), 3, TimeUnit.MINUTES);

        if (one != null) {
            return one.getCapacity();
        }
        return null;
    }

    @Override
    public List<DictEntity> getDefaultCapacity() {
        // 此方法仅用于兼容历史逻辑
        String defaultCapacityKey = RedisKeyPrefix.getDefaultCapacityKey();

        List<DictEntity> entities = JSON.parseArray((String) redisTemplate.opsForValue().get(defaultCapacityKey), DictEntity.class);
        if (CollectionUtils.isNotEmpty(entities)) {
            return entities;
        }

        List<DictEntity> result = new ArrayList<>();
        // 取任意一个工厂产能
        CapacityEntity one = this.lambdaQuery().isNotNull(CapacityEntity::getAreaCode).last("limit 1").one();
        if (Objects.nonNull(one)) {
            DictEntity factoryCapacity = DictEntity.builder().code(String.valueOf(one.getCapacity())).name("工厂").type(Constant.FACTORY_CAPACITY).build();
            result.add(factoryCapacity);
        }

        // 获取所有基本生产单元的产能
        List<CapacityEntity> productBasicUnitCapacities = this.lambdaQuery().isNull(CapacityEntity::getMaterialCode)
                .isNotNull(CapacityEntity::getProductionBasicUnitId)
                .list();
        List<DictEntity> lineResults = productBasicUnitCapacities.stream()
                .filter(o -> o.getWorkCenterType().equals(WorkCenterTypeEnum.LINE.getCode()))
                .map(o -> DictEntity.builder()
                        .code(o.getCapacity() == null ? null : String.valueOf(o.getCapacity()))
                        .name(o.getProductionBasicUnitName())
                        .type(Constant.LINE_CAPACITY)
                        .des(String.valueOf(o.getProductionBasicUnitId()))
                        .value(String.valueOf(o.getTheoryStaffNum()))
                        .build()).collect(Collectors.toList());
        List<DictEntity> teamResults = productBasicUnitCapacities.stream()
                .filter(o -> o.getWorkCenterType().equals(WorkCenterTypeEnum.TEAM.getCode()))
                .map(o -> DictEntity.builder()
                        .code(o.getCapacity() == null ? null : String.valueOf(o.getCapacity()))
                        .name(o.getProductionBasicUnitName())
                        .type(Constant.TEAM_CAPACITY)
                        .des(String.valueOf(o.getProductionBasicUnitId()))
                        .value(String.valueOf(o.getTheoryStaffNum()))
                        .build()).collect(Collectors.toList());
        List<DictEntity> deviceResults = productBasicUnitCapacities.stream()
                .filter(o -> o.getWorkCenterType().equals(WorkCenterTypeEnum.DEVICE.getCode()))
                .map(o -> DictEntity.builder()
                        .code(o.getCapacity() == null ? null : String.valueOf(o.getCapacity()))
                        .name(o.getProductionBasicUnitName())
                        .type(Constant.DEVICE_CAPACITY)
                        .des(String.valueOf(o.getProductionBasicUnitId()))
                        .value(String.valueOf(o.getTheoryStaffNum()))
                        .build()).collect(Collectors.toList());
        result.addAll(lineResults);
        result.addAll(teamResults);
        result.addAll(deviceResults);


//        //查询工厂产能
//        DictEntity factoryCapacity = dictService.getOne(Wrappers.lambdaQuery(DictEntity.class).eq(DictEntity::getType, Constant.FACTORY_CAPACITY));
//        if (factoryCapacity == null) {
//            factoryCapacity = DictEntity.builder().name("工厂").type(Constant.FACTORY_CAPACITY).build();
//        }
//        result.add(factoryCapacity);
//
//        // 查询产线实体
//        List<ProductionLineEntity> lineEntityList = lineService.list();
//        // 查询产线产能字典
//        List<DictEntity> lineDictList = defaultCapacityService.lambdaQuery()
//                .eq(DefaultCapacityEntity::getWorkCenterType, WorkCenterTypeEnum.LINE.getCode())
//                .list().stream().map(o -> DictEntity.builder()
//                        .code(o.getCapacity() == null ? null : String.valueOf(o.getCapacity()))
//                        .name(o.getProductionBasicUnitName())
//                        .type(Constant.LINE_CAPACITY)
//                        .des(String.valueOf(o.getProductionBasicUnitId()))
//                        .value(String.valueOf(o.getTheoryStaffNum()))
//                        .build())
//                .collect(Collectors.toList());
//        result.addAll(getLineCapacity(lineEntityList, lineDictList));
//
//        // 查设备实体
//        List<DeviceEntity> deviceList = deviceService.list();
//        // 查询设备产能字典
//        List<DictEntity> deviceDictList = defaultCapacityService.lambdaQuery()
//                .eq(DefaultCapacityEntity::getWorkCenterType, WorkCenterTypeEnum.DEVICE.getCode())
//                .list().stream().map(o -> DictEntity.builder()
//                        .code(o.getCapacity() == null ? null : String.valueOf(o.getCapacity()))
//                        .name(o.getProductionBasicUnitName())
//                        .type(Constant.DEVICE_CAPACITY)
//                        .des(String.valueOf(o.getProductionBasicUnitId()))
//                        .value(String.valueOf(o.getTheoryStaffNum()))
//                        .build())
//                .collect(Collectors.toList());
//        result.addAll(getDeviceCapacity(deviceList, deviceDictList));
//
//        // 查班组实体
//        List<SysTeamEntity> teamList = teamService.list();
//        // 查询班组产能字典
//        List<DictEntity> teamDictList = defaultCapacityService.lambdaQuery()
//                .eq(DefaultCapacityEntity::getWorkCenterType, WorkCenterTypeEnum.TEAM.getCode())
//                .list().stream().map(o -> DictEntity.builder()
//                        .code(o.getCapacity() == null ? null : String.valueOf(o.getCapacity()))
//                        .name(o.getProductionBasicUnitName())
//                        .type(Constant.TEAM_CAPACITY)
//                        .des(String.valueOf(o.getProductionBasicUnitId()))
//                        .value(String.valueOf(o.getTheoryStaffNum()))
//                        .build())
//                .collect(Collectors.toList());
//        result.addAll(getTeamCapacity(teamList, teamDictList));

        redisTemplate.opsForValue().set(defaultCapacityKey, JSON.toJSONString(result), 5, TimeUnit.MINUTES);
        return result;
    }

    private List<DictEntity> getLineCapacity(List<ProductionLineEntity> entityList, List<DictEntity> dictList) {
        Map<String, ProductionLineEntity> lineIdMap = entityList.stream().collect(
                Collectors.toMap(e -> e.getProductionLineId().toString(), Function.identity(), (v1, v2) -> v1));
        // 检查数据是否有更新
        List<DictEntity> result = dictList.stream().filter(e -> {
            ProductionLineEntity line = lineIdMap.get(e.getDes());
            // 如果 id不存在 或 改名 则剔除
            if (line == null || !Objects.equals(line.getName(), e.getName())) {
                // 字典也要删除
                dictService.removeById(e.getId());
                return false;
            }
            return true;
        }).collect(Collectors.toList());
        // 找出需要补齐的，并新增到默认产能表中
        Set<String> exitSet = result.stream().map(DictEntity::getDes).collect(Collectors.toSet());
        List<DictEntity> addDictList = entityList.stream()
                .filter(e -> !exitSet.contains(e.getProductionLineId().toString()))
                .map(e -> DictEntity.builder()
                        .name(e.getName())
                        .des(e.getProductionLineId().toString())
                        .type(Constant.LINE_CAPACITY)
                        .createTime(new Date())
                        .build()
                )
                .collect(Collectors.toList());

        List<DefaultCapacityEntity> capacityEntities = entityList.stream()
                .filter(e -> !exitSet.contains(e.getProductionLineId().toString()))
                .map(e -> DefaultCapacityEntity.builder()
                        .workCenterType(WorkCenterTypeEnum.LINE.getCode())
                        .productionBasicUnitId(e.getProductionLineId())
                        .productionBasicUnitCode(e.getProductionLineCode())
                        .productionBasicUnitName(e.getName())
                        .build()
                )
                .collect(Collectors.toList());
        defaultCapacityService.saveBatch(capacityEntities);
        result.addAll(addDictList);
        result.sort(Comparator.comparing(DictEntity::getName));
        return result;
    }

    private List<DictEntity> getDeviceCapacity(List<DeviceEntity> entityList, List<DictEntity> dictList) {
        Map<String, DeviceEntity> lineIdMap = entityList.stream().collect(
                Collectors.toMap(e -> e.getDeviceId().toString(), Function.identity(), (v1, v2) -> v1));
        // 检查数据是否有更新
        List<DictEntity> result = dictList.stream().filter(e -> {
            DeviceEntity device = lineIdMap.get(e.getDes());
            // 如果 id不存在 或 改名 则剔除
            if (device == null || !Objects.equals(device.getDeviceName(), e.getName())) {
                // 字典也要删除
                dictService.removeById(e.getId());
                return false;
            }
            return true;
        }).collect(Collectors.toList());
        // 找出需要补齐的，并新增到默认产能表中
        Set<String> exitSet = result.stream().map(DictEntity::getDes).collect(Collectors.toSet());
        List<DictEntity> addDictList = entityList.stream()
                .filter(e -> !exitSet.contains(e.getDeviceId().toString()))
                .map(e -> DictEntity.builder()
                        .name(e.getDeviceName())
                        .des(e.getDeviceId().toString())
                        .type(Constant.DEVICE_CAPACITY)
                        .createTime(new Date())
                        .build()
                )
                .collect(Collectors.toList());

        List<DefaultCapacityEntity> capacityEntities = entityList.stream()
                .filter(e -> !exitSet.contains(e.getDeviceId().toString()))
                .map(e -> DefaultCapacityEntity.builder()
                        .workCenterType(WorkCenterTypeEnum.DEVICE.getCode())
                        .productionBasicUnitId(e.getDeviceId())
                        .productionBasicUnitCode(e.getDeviceCode())
                        .productionBasicUnitName(e.getDeviceName())
                        .build()
                )
                .collect(Collectors.toList());
        defaultCapacityService.saveBatch(capacityEntities);
        result.addAll(addDictList);
        result.sort(Comparator.comparing(DictEntity::getName));
        return result;
    }

    private List<DictEntity> getTeamCapacity(List<SysTeamEntity> entityList, List<DictEntity> dictList) {
        Map<String, SysTeamEntity> teamIdMap = entityList.stream().collect(
                Collectors.toMap(e -> e.getId().toString(), Function.identity(), (v1, v2) -> v1));
        // 检查数据是否有更新
        List<DictEntity> result = dictList.stream().filter(e -> {
            SysTeamEntity team = teamIdMap.get(e.getDes());
            // 如果 id不存在 或 改名 则剔除
            if (team == null || !Objects.equals(team.getTeamName(), e.getName())) {
                // 字典也要删除
                dictService.removeById(e.getId());
                return false;
            }
            return true;
        }).collect(Collectors.toList());
        // 找出需要补齐的，并新增到默认产能表中
        Set<String> exitSet = result.stream().map(DictEntity::getDes).collect(Collectors.toSet());
        List<DictEntity> addDictList = entityList.stream()
                .filter(e -> !exitSet.contains(e.getId().toString()))
                .map(e -> DictEntity.builder()
                        .name(e.getTeamName())
                        .des(e.getId().toString())
                        .type(Constant.TEAM_CAPACITY)
                        .createTime(new Date())
                        .build()
                )
                .collect(Collectors.toList());

        List<DefaultCapacityEntity> capacityEntities = entityList.stream()
                .filter(e -> !exitSet.contains(e.getId().toString()))
                .map(e -> DefaultCapacityEntity.builder()
                        .workCenterType(WorkCenterTypeEnum.TEAM.getCode())
                        .productionBasicUnitId(e.getId())
                        .productionBasicUnitCode(e.getTeamCode())
                        .productionBasicUnitName(e.getTeamName())
                        .build()
                )
                .collect(Collectors.toList());
        defaultCapacityService.saveBatch(capacityEntities);
        result.addAll(addDictList);
        result.sort(Comparator.comparing(DictEntity::getName));
        return result;
    }

    @Override
    public void updateDefaultCapacity(DefaultCapacityUpdateDTO updateDTO) {
        // 更新工厂产能和每月产能
        for (DictEntity standardCapacity : updateDTO.getDefaultStandardCapacities()) {
            if (standardCapacity.getType().equals(Constant.FACTORY_CAPACITY) && StringUtils.isBlank(standardCapacity.getCode())) {
                standardCapacity.setCode("0");
            } else if (standardCapacity.getType().equals(STANDARD) && StringUtils.isBlank(standardCapacity.getDes())) {
                standardCapacity.setDes("0");
            }
        }
        dictService.updateBatchById(updateDTO.getDefaultStandardCapacities());
        // 推送kafka消息
        DictEntity monthlyStandardCapacity = updateDTO.getDefaultStandardCapacities().stream().filter(o -> o.getName().equals(STANDARD_CAPACITY_NAME)).findFirst().get();
        messagePushToKafkaService.pushNewMessage(CapacityEntity.builder().capacity(Double.valueOf(monthlyStandardCapacity.getDes())).build(), Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CAPACITY_STANDARD_UPDATE_MESSAGE);
        // 更新默认取值逻辑，将其他数据设置为false
        DictEntity valueLogic = updateDTO.getDefaultCapacitiesValueLogic();
        valueLogic.setDes(Constant.TRUES);
        dictService.updateById(valueLogic);
        dictService.lambdaUpdate().eq(DictEntity::getType, Constant.DEFAULT_CAPACITY_VALUE_LOGIC)
                .ne(DictEntity::getCode, updateDTO.getDefaultCapacitiesValueLogic().getCode())
                .set(DictEntity::getDes, Constant.FALSES)
                .update();
        // 更新基本生产单元默认产能
        for (DefaultCapacityEntity defaultCapacityEntity : updateDTO.getDefaultCapacityEntities()) {
            defaultCapacityService.lambdaUpdate().eq(DefaultCapacityEntity::getId, defaultCapacityEntity.getId())
                    .set(DefaultCapacityEntity::getCapacity, defaultCapacityEntity.getCapacity())
                    .set(DefaultCapacityEntity::getTheoryStaffNum, defaultCapacityEntity.getTheoryStaffNum())
                    .set(DefaultCapacityEntity::getCapacityPerPerson, defaultCapacityEntity.getCapacityPerPerson())
                    .update();
        }
//        defaultCapacityService.updateBatchById(updateDTO.getDefaultCapacityEntities());
        // 删除缓存中的默认产能，查询时再重新设置缓存
        redisTemplate.delete(RedisKeyPrefix.getDefaultCapacityKey());
    }

    @Override
    public void removeCapacityById(Integer capacityId) {
        CapacityEntity entity = this.getById(capacityId);
        if (entity == null) {
            return;
        }
        this.removeById(capacityId);
        kafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CAPACITY_DELETE_MESSAGE);
    }

    @Override
    public Map<String, CapacityVO> getWorkOrderListCapacity(List<WorkOrderEntity> workOrderList) {
        // 结果集
        Map<String, CapacityVO> result = new HashMap<>(8);
        if (CollectionUtils.isEmpty(workOrderList)) {
            return result;
        }
        // 获取工单关联的生产基本单元
        List<String> workOrderNumbers = workOrderList.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        // 主资源
        Map<String, List<ProductionResourceDTO>> basicUnitMap = basicUnitRelationService.lambdaQuery()
                .in(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, workOrderNumbers)
                .list().stream()
                .collect(Collectors.groupingBy(
                        WorkOrderBasicUnitRelationEntity::getWorkOrderNumber,
                        Collectors.mapping(
                                entity -> ProductionResourceDTO.builder()
                                        .workCenterType(entity.getWorkCenterType())
                                        .productionBasicUnitId(entity.getProductionBasicUnitId())
                                        .build(),
                                Collectors.toList()
                        )
                ));
        // 查询工单关联的关联资源
        Map<Integer, List<ProductionResourceDTO>> relatedResourceMap = getRelatedResourceByWorkOrder(workOrderNumbers);
        // 遍历工单，获取产嫩
        workOrderList.forEach(workOrder -> {
            CapacityGetDTO selectDTO = CapacityGetDTO.builder()
                    .materialCode(workOrder.getMaterialCode())
                    .workCenterId(workOrder.getWorkCenterId())
                    .mainResourceDTOS(basicUnitMap.get(workOrder.getWorkOrderNumber()))
                    .relatedResourceDTOS(relatedResourceMap.get(workOrder.getWorkOrderId()))
                    .build();
            // 防止aop失效
            CapacityEntity capacityEntity = SpringUtil.getBean(CapacityService.class).getCapacity(selectDTO);
            result.put(workOrder.getWorkOrderNumber(),
                    CapacityVO.builder()
                            .capacity(Optional.ofNullable(capacityEntity).map(CapacityEntity::getCapacity).orElse(0.0))
                            .theoryStaffNum(Optional.ofNullable(capacityEntity).map(CapacityEntity::getTheoryStaffNum).orElse(1))
                            .build()
            );
            String capacityUnitName = Objects.nonNull(capacityEntity) ? CapacityUnitEnum.getNameByCode(capacityEntity.getCapacityUnit()) : CapacityUnitEnum.AREA.getTypeName();
            redisTemplate.opsForValue().set(RedisKeyPrefix.WORK_ORDER_CAPACITY_UNIT_NAME_ + workOrder.getWorkOrderNumber(), capacityUnitName, 2, TimeUnit.HOURS);
        });
        return result;
    }

    @Override
    @RedisCache(timeOut = 60 * 10)
    public CapacityEntity getCapacity(CapacityGetDTO selectDTO) {
        List<CapacityEntity> allCapacities = list();
        if (CollectionUtils.isEmpty(allCapacities)) {
            return null;
        }
        // 兼容历史接口，如果少传某些参数，需要补全
        setSelectInfo(selectDTO);

        CapacityEntity result;
        // 1. 物料+物料类型+关联资源+生产资源类型+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 2. 物料+物料类型+主资源+生产资源类型+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 3. 物料+物料类型+关联资源+生产资源类型+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 4. 物料+物料类型+主资源+生产资源类型+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 5. 物料+物料类型+关联资源+生产资源类型+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 6. 物料+物料类型+主资源+生产资源类型+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 7. 物料+物料类型+关联资源+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitType()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 8. 物料+物料类型+主资源+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitType()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 9. 物料+物料类型+生产资源类型+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 10. 物料类型+关联资源+生产资源类型+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 11. 物料类型+主资源+生产资源类型+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }
        // 12. 物料+物料类型+关联资源+生产资源类型
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 13. 物料+物料类型+主资源+生产资源类型
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 14. 物料+物料类型+关联资源+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 15. 物料+物料类型+主资源+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }
        // 16. 物料+物料类型+关联资源+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }
        // 17. 物料+物料类型+主资源+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 18. 物料+物料类型+生产资源类型+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 19. 物料+物料类型+生产资源类型+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 20. 物料+物料类型+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getProductionBasicUnitId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 21. 物料类型+关联资源+生产资源类型+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 22. 物料类型+主资源+生产资源类型+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 23. 物料类型+关联资源+生产资源类型+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 24. 物料类型+主资源+生产资源类型+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 25. 物料类型+关联资源+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 26. 物料类型+主资源+工作中心+ 厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 27. 物料类型+生产资源类型+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 28. 关联资源+生产资源类型+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 29. 主资源+生产资源类型+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }
        // 30. 物料+物料类型+关联资源
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 31. 物料+物料类型+主资源
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 32. 物料+物料类型+生产资源类型
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 33. 物料+物料类型+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 34. 物料+物料类型+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && Objects.isNull(c.getWorkCenterId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 35. 物料类型+关联资源+生产资源类型
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 36. 物料类型+主资源+生产资源类型
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 37. 物料类型+关联资源+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 38. 物料类型+主资源+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 39. 物料类型+关联资源+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 40. 物料类型+主资源+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 41. 物料类型+生产资源类型+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 42. 物料类型+生产资源类型+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && Objects.isNull(c.getWorkCenterId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 43. 物料类型+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getProductionBasicUnitId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 44.关联资源+生产资源类型+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 45.主资源+生产资源类型+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 46.关联资源+生产资源类型+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 47.主资源+生产资源类型+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 48.关联资源+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 49.主资源+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 50.生产资源类型+工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 51. 物料+物料类型
        result = allCapacities.stream()
                .filter(c -> StringUtils.isNotBlank(selectDTO.getMaterialCode()) && StringUtils.equals(c.getMaterialCode(), selectDTO.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 52. 物料类型+关联资源
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 53. 物料类型+主资源
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 54. 物料类型+生产资源类型
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 55. 物料类型+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 56. 物料类型+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 57. 关联资源+生产资源类型
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 58. 主资源+生产资源类型
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 59. 关联资源+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 60. 主资源+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 61. 关联资源+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 62. 主资源+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 63. 生产资源类型+工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 64. 生产资源类型+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && Objects.isNull(c.getWorkCenterId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 65. 工作中心+厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && Objects.isNull(c.getProductionBasicUnitType()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }
        // 66. 物料类型
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && selectDTO.getMaterialType() != null && Objects.equals(c.getMaterialType(), selectDTO.getMaterialType())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 67. 关联资源
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS()) && selectDTO.getRelatedResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 68. 主资源
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS()) && selectDTO.getMainResourceDTOS().stream().anyMatch(dto ->
                        dto.getProductionBasicUnitId().equals(c.getProductionBasicUnitId()) &&
                                dto.getWorkCenterType().equals(c.getWorkCenterType()))
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 69. 生产资源类型
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && CollectionUtils.isNotEmpty(selectDTO.getProductBasicUnitTypes()) && selectDTO.getProductBasicUnitTypes().contains(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && Objects.isNull(c.getWorkCenterId())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 70. 工作中心
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && Objects.nonNull(selectDTO.getWorkCenterId()) && Objects.equals(c.getWorkCenterId(), selectDTO.getWorkCenterId())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && StringUtils.isBlank(c.getAreaCode()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }

        // 71. 厂区
        result = allCapacities.stream()
                .filter(c -> StringUtils.isBlank(c.getMaterialCode())
                        && Objects.isNull(c.getMaterialType())
                        && StringUtils.isNotBlank(selectDTO.getAreaCode()) && StringUtils.equals(c.getAreaCode(), selectDTO.getAreaCode())
                        && Objects.isNull(c.getProductionBasicUnitId())
                        && Objects.isNull(c.getProductionBasicUnitType())
                        && Objects.isNull(c.getWorkCenterId()))
                .findFirst()
                .orElse(null);
        if (result != null) {
            return result;
        }
        // 如果没有匹配到任何规则，返回null
        return null;
    }

    private void setSelectInfo(CapacityGetDTO selectDTO) {
        // 如果只传了物料编码，默认塞物料类型进去
        if (Objects.isNull(selectDTO.getMaterialType()) && StringUtils.isNotBlank(selectDTO.getMaterialCode())) {
            MaterialEntity materialEntity = materialService.lambdaQuery().eq(MaterialEntity::getCode, selectDTO.getMaterialCode()).one();
            if (Objects.isNull(materialEntity)) {
                return;
            }
            selectDTO.setMaterialType(materialEntity.getType());
        }
        // 如果只传了工作中心id, 默认塞厂区编码进去
        if (Objects.isNull(selectDTO.getAreaCode()) && Objects.nonNull(selectDTO.getWorkCenterId())) {
            WorkCenterEntity workCenterEntity = workCenterService.getById(selectDTO.getWorkCenterId());
            if (Objects.isNull(workCenterEntity)) {
                return;
            }
            AreaEntity areaEntity = areaService.getById(workCenterEntity.getAid());
            selectDTO.setAreaCode(areaEntity.getAcode());
        }
        // 如果只传了主资源/关联资源，默认塞生产资源类型进去
        List<Integer> productBasicUnitTypes = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(selectDTO.getMainResourceDTOS())) {
            String workCenterType = selectDTO.getMainResourceDTOS().get(0).getWorkCenterType();
            List<Integer> productionBasicUnitIds = selectDTO.getMainResourceDTOS().stream()
                    .map(ProductionResourceDTO::getProductionBasicUnitId).collect(Collectors.toList());
            if (workCenterType.equals(WorkCenterTypeEnum.LINE.getCode())) {
                List<ProductionLineEntity> lineEntities = lineService.listByIds(productionBasicUnitIds);
                productBasicUnitTypes.addAll(lineEntities.stream().map(ProductionLineEntity::getModelId).collect(Collectors.toList()));
            } else if (workCenterType.equals(WorkCenterTypeEnum.DEVICE.getCode())) {
                List<DeviceEntity> deviceEntities = deviceService.listByIds(productionBasicUnitIds);
                productBasicUnitTypes.addAll(deviceEntities.stream().map(DeviceEntity::getModelId).collect(Collectors.toList()));
            } else if (workCenterType.equals(WorkCenterTypeEnum.TEAM.getCode())) {
                List<SysTeamEntity> teamEntities = teamService.listByIds(productionBasicUnitIds);
                productBasicUnitTypes.addAll(teamEntities.stream().map(SysTeamEntity::getTeamType).collect(Collectors.toList()));
            }
        }
        if (CollectionUtils.isNotEmpty(selectDTO.getRelatedResourceDTOS())) {
            String workCenterType = selectDTO.getRelatedResourceDTOS().get(0).getWorkCenterType();
            List<Integer> productionBasicUnitIds = selectDTO.getRelatedResourceDTOS().stream()
                    .map(ProductionResourceDTO::getProductionBasicUnitId).collect(Collectors.toList());
            if (workCenterType.equals(WorkCenterTypeEnum.LINE.getCode())) {
                List<ProductionLineEntity> lineEntities = lineService.listByIds(productionBasicUnitIds);
                productBasicUnitTypes.addAll(lineEntities.stream().map(ProductionLineEntity::getModelId).collect(Collectors.toList()));
            } else if (workCenterType.equals(WorkCenterTypeEnum.DEVICE.getCode())) {
                List<DeviceEntity> deviceEntities = deviceService.listByIds(productionBasicUnitIds);
                productBasicUnitTypes.addAll(deviceEntities.stream().map(DeviceEntity::getModelId).collect(Collectors.toList()));
            } else if (workCenterType.equals(WorkCenterTypeEnum.TEAM.getCode())) {
                List<SysTeamEntity> teamEntities = teamService.listByIds(productionBasicUnitIds);
                productBasicUnitTypes.addAll(teamEntities.stream().map(SysTeamEntity::getTeamType).collect(Collectors.toList()));
            }
        }
        selectDTO.setProductBasicUnitTypes(productBasicUnitTypes);
    }

    @Override
    public Map<Integer, List<ProductionResourceDTO>> getRelatedResourceByWorkOrder(List<String> workOrderNumbers) {
        Map<Integer, List<ProductionResourceDTO>> map = new HashMap<>();
        if (CollectionUtils.isEmpty(workOrderNumbers)) {
            return map;
        }
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery()
                .select(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getWorkOrderId, WorkOrderEntity::getWorkCenterId)
                .in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers)
                .list().stream()
                .filter(o -> Objects.nonNull(o.getWorkCenterId())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(workOrderEntities)) {
            return map;
        }
        List<Integer> workCenterIds = workOrderEntities.stream().map(WorkOrderEntity::getWorkCenterId).collect(Collectors.toList());
        Map<Integer, String> workCenterMap = workCenterService.listByIds(workCenterIds).stream()
                .collect(Collectors.toMap(WorkCenterEntity::getId, o -> Optional.ofNullable(o.getRelevanceType()).orElse("")));
        List<WorkOrderEntity> lineWorkOrder = workOrderEntities.stream().filter(o -> StringUtils.isNotBlank(workCenterMap.get(o.getWorkCenterId())) && workCenterMap.get(o.getWorkCenterId()).equals(WorkCenterTypeEnum.LINE.getCode())).collect(Collectors.toList());
        List<WorkOrderEntity> deviceWorkOrder = workOrderEntities.stream().filter(o -> StringUtils.isNotBlank(workCenterMap.get(o.getWorkCenterId())) && workCenterMap.get(o.getWorkCenterId()).equals(WorkCenterTypeEnum.DEVICE.getCode())).collect(Collectors.toList());
        List<WorkOrderEntity> teamWorkOrder = workOrderEntities.stream().filter(o -> StringUtils.isNotBlank(workCenterMap.get(o.getWorkCenterId())) && workCenterMap.get(o.getWorkCenterId()).equals(WorkCenterTypeEnum.TEAM.getCode())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(lineWorkOrder)) {
            Map<Integer, List<ProductionResourceDTO>> lineMap = workOrderLineRelevanceService.lambdaQuery().in(WorkOrderLineRelevanceEntity::getWorkOrderId,
                            lineWorkOrder.stream().map(WorkOrderEntity::getWorkOrderId).collect(Collectors.toList()))
                    .list().stream().collect(Collectors.groupingBy(WorkOrderLineRelevanceEntity::getWorkOrderId,
                            Collectors.mapping(entity -> ProductionResourceDTO.builder()
                                    .workCenterType(WorkCenterTypeEnum.LINE.getCode())
                                    .productionBasicUnitId(entity.getLineId())
                                    .build(), Collectors.toList())));
            map.putAll(lineMap);
        }
        if (CollectionUtils.isNotEmpty(deviceWorkOrder)) {
            Map<Integer, List<ProductionResourceDTO>> deviceMap = workOrderDeviceRelevanceService.lambdaQuery().in(WorkOrderDeviceRelevanceEntity::getWorkOrderId,
                            deviceWorkOrder.stream().map(WorkOrderEntity::getWorkOrderId).collect(Collectors.toList()))
                    .list().stream().collect(Collectors.groupingBy(WorkOrderDeviceRelevanceEntity::getWorkOrderId,
                            Collectors.mapping(entity -> ProductionResourceDTO.builder()
                                    .workCenterType(WorkCenterTypeEnum.DEVICE.getCode())
                                    .productionBasicUnitId(entity.getDeviceId())
                                    .build(), Collectors.toList())));
            map.putAll(deviceMap);
        }
        if (CollectionUtils.isNotEmpty(teamWorkOrder)) {
            Map<Integer, List<ProductionResourceDTO>> teamMap = workOrderTeamRelevanceService.lambdaQuery().in(WorkOrderTeamRelevanceEntity::getWorkOrderId,
                            teamWorkOrder.stream().map(WorkOrderEntity::getWorkOrderId).collect(Collectors.toList()))
                    .list().stream().collect(Collectors.groupingBy(WorkOrderTeamRelevanceEntity::getWorkOrderId,
                            Collectors.mapping(entity -> ProductionResourceDTO.builder()
                                    .workCenterType(WorkCenterTypeEnum.TEAM.getCode())
                                    .productionBasicUnitId(entity.getTeamId())
                                    .build(), Collectors.toList())));
            map.putAll(teamMap);
        }
        return map;
    }

    @Override
    public List<DefaultCapacityEntity> getDefaultCapacityByIds(DefaultCapacityDTO defaultCapacityDTO) {
        if (CollectionUtils.isEmpty(defaultCapacityDTO.getProductionBasicUnitIds())) {
            return new ArrayList<>();
        }
        return defaultCapacityService.lambdaQuery()
                .eq(DefaultCapacityEntity::getWorkCenterType, defaultCapacityDTO.getWorkCenterType())
                .in(DefaultCapacityEntity::getProductionBasicUnitId, defaultCapacityDTO.getProductionBasicUnitIds())
                .list();
    }

    @Override
    public List<DictEntity> getDefaultCapacityValueLogic() {
        return dictService.lambdaQuery().eq(DictEntity::getType, Constant.DEFAULT_CAPACITY_VALUE_LOGIC).list();
    }

    @Override
    public void delete(String capacityId) {
        this.removeById(capacityId);
        // 删除所有以CapacityServiceImpl_getCapacity:开头的缓存
        redisTemplate.delete(redisTemplate.keys(CAPACITY_SERVICE_GET_CAPACITY_CACHE_PREFIX));
    }

    @Override
    public void uploadCustomTemplate(MultipartFile file, String operationUsername) {
        String fileName = file.getOriginalFilename();
        if (StringUtils.isEmpty(fileName)) {
            throw new ResponseException(RespCodeEnum.FILE_NAME_NOT_EMPTY);
        }
        // 上传
        uploadService.uploadReferencedFile(UploadFileCodeEnum.CAPACITY_TEMPLATE_TEMPLATE.getCode(), operationUsername, file);
    }

    @Override
    public byte[] downloadImportTemplate() throws IOException {
        Workbook templateWorkbook = null;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        InputStream inputStream = null;
        try {
            inputStream = getTransferTemplate();
            templateWorkbook = WorkbookFactory.create(inputStream);
            //删除说明sheet和目标数据sheet
            templateWorkbook.removeSheetAt(0);
            templateWorkbook.removeSheetAt(0);
            templateWorkbook.write(byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } finally {
            ExcelUtil.closeWorkBook(templateWorkbook);
            IOUtils.closeQuietly(byteArrayOutputStream);
            IOUtils.closeQuietly(inputStream);
        }
    }

    /**
     * 获取物料导入模板, 如果没有导入自定义模板,则取默认的
     */
    private InputStream getTransferTemplate() throws IOException {
        InputStream inputStream;
        byte[] download = uploadService.download(UploadFileCodeEnum.CAPACITY_TEMPLATE_TEMPLATE.getCode());
        if (download != null && !ObjectUtils.isEmpty(download)) {
            //用户自定义模板
            inputStream = new ByteArrayInputStream(download);
        } else {
            //默认模板
            ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            org.springframework.core.io.Resource resource = resolver.getResource("classpath:template/capacityImportTemplate.xlsx");
            inputStream = resource.getInputStream();
        }
        return inputStream;
    }

    @Override
    public InputStream downloadCustomImportTemplate() throws IOException {
        byte[] download = uploadService.download(UploadFileCodeEnum.CAPACITY_TEMPLATE_TEMPLATE.getCode());
        if (download != null && !ObjectUtils.isEmpty(download)) {
            //用户自定义模板
            return new ByteArrayInputStream(download);
        }
        throw new ResponseException("未配置自定义转换模板");
    }

    @Override
    public void sycImportData(String fileName, InputStream inputStream, String operationUsername, String importProgressKey) {
        final String lockKey = RedisKeyPrefix.CAPACITY_IMPORT_LOCK;
        //初始化锁 + 进度
        importProgressService.initLockProgress(lockKey, importProgressKey);
        InputStream templateInputStream = null;
        File templateFile = null;
        try {
            //1、获取模板文件 ： 用户自定义/默认模板,转成文件
            templateInputStream = getTransferTemplate();
            // 创建一个空的临时文件
            templateFile = new File(PathUtils.getAbsolutePath(this.getClass()) + "/temp/" + UUID.randomUUID() + ExcelUtil.XLSX);
            if (!templateFile.getParentFile().exists()) {
                templateFile.getParentFile().mkdirs();
            }
            FileUtils.copyInputStreamToFile(templateInputStream, templateFile);
            //2、读取模板配置说明
            ExcelTemplateSetDTO excelTemplateSetDTO = EasyExcelUtil.read(Files.newInputStream(templateFile.toPath()), ExcelTemplateSetDTO.class, 0, 3).get(0);
            //3、通过配置将数据转换并复制到模板原始数据
            List<CapacityImportDTO> totalImportRecords = ExcelUtil.executeDataToTarget(WorkbookFactory.create(inputStream), templateFile, excelTemplateSetDTO, CapacityImportDTO.class);
            //4、校验并转换数据
            List<CapacityEntity> canImportRecords = verifyFormat(totalImportRecords, operationUsername);

            //5、验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(totalImportRecords, CapacityImportDTO.class, operationUsername);
            //6、保存导入记录
            int countPass = CollectionUtils.isEmpty(totalImportRecords) ? 0 : (int) totalImportRecords.stream().filter(CapacityImportDTO::getVerifyPass).count();
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(ImportTypeEnum.CAPACITY_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.CAPACITY_IMPORT.getTypeName())
                    .createBy(operationUsername)
                    .createTime(new Date())
                    .failNumber(totalImportRecords.size() - countPass)
                    .successNumber(countPass)
                    .importTime(new Date())
                    .logUrl(importUrl)
                    .operator(operationUsername).build());
            //7、保存数据
            int totalSize = totalImportRecords.size();
            int rowTotal = canImportRecords.size();
            int successCount = 0, failCount = totalSize - rowTotal;
            // 新增/更新
            for (CapacityEntity capacityEntity : canImportRecords) {
                saveOrUpdateImportDTO(capacityEntity);
                successCount++;
                importProgressService.updateProgress(importProgressKey, false, totalSize, successCount, failCount);
            }
            // 完成
            importProgressService.updateProgress(importProgressKey, importUrl, true, totalSize, successCount, failCount);
        } catch (Exception e) {
            importProgressService.importProgressException(importProgressKey, e);
            log.error("excel导入数据错误", e);
        } finally {
            // 释放锁
            IOUtils.closeQuietly(templateInputStream);
            IOUtils.closeQuietly(inputStream);
            FileUtils.deleteQuietly(templateFile);
            importProgressService.releaseLock(lockKey);
        }
    }

    private void saveOrUpdateImportDTO(CapacityEntity capacityEntity) {
        // 查询数据库是否存在关联的产能对象
        CapacityEntity existEntity = getCapacityEntity(capacityEntity);
        if (Objects.isNull(existEntity)) {
            addCapacity(capacityEntity);
        } else {
            capacityEntity.setCapacityId(existEntity.getCapacityId());
            editCapacity(capacityEntity);
        }
    }

    /**
     * 校验数据,返回可以操作的数据
     */
    private List<CapacityEntity> verifyFormat(List<CapacityImportDTO> imports, String operationUsername) {
        List<CapacityEntity> canImports = new ArrayList<>();
        boolean canImport;
        StringBuilder importResult;

        // 根据工作中心类型找到对应实例
        Map<String, Object> basicUnitMap = getProductionBasicUnitMap(imports);
        // 根据工作中心类型找到对应的实例类型
        Map<String, Object> basicUnitTypeMap = getProductionBasicUnitTypeMap(imports);

        for (CapacityImportDTO importDTO : imports) {
            importResult = new StringBuilder();
            canImport = true;
            // 厂区、工作中心、生产资源类型、生产资源、物料类型、物料编码这六个字段至少要有一个有值
            if (StringUtils.isAllBlank(importDTO.getAreaName(), importDTO.getWorkCenterName(), importDTO.getProductionBasicUnitTypeName(),
                    importDTO.getProductionBasicUnitCode(), importDTO.getMaterialTypeName(), importDTO.getMaterialCode())) {
                importResult.append("厂区、工作中心、生产资源类型、生产资源编码、物料类型、物料编码这六个字段至少要有一个有值；");
                canImport = false;
            }
            // 产能必填
            if (Objects.isNull(importDTO.getCapacity())) {
                importResult.append("产能必填；");
                canImport = false;
            }
            // 单位必填
            if (StringUtils.isBlank(importDTO.getCapacityUnitName())) {
                importResult.append("单位必填；");
                canImport = false;
            } else {
                if (Objects.isNull(CapacityUnitEnum.getTypeByName(importDTO.getCapacityUnitName()))) {
                    importResult.append("单位不存在，只能输入每小时/每班次；");
                    canImport = false;
                } else {
                    importDTO.setCapacityUnit(CapacityUnitEnum.getTypeByName(importDTO.getCapacityUnitName()));
                }
            }
            // 厂区校验
            if (StringUtils.isBlank(importDTO.getAreaName())) {
                AreaEntity areaEntity = areaService.lambdaQuery().eq(AreaEntity::getAname, importDTO.getAreaName()).one();
                if (Objects.isNull(areaEntity)) {
                    importResult.append("系统中不存在该厂区；");
                    canImport = false;
                } else {
                    importDTO.setAreaCode(areaEntity.getAcode());
                }
            }
            // 工作中心检验
            if (StringUtils.isNotBlank(importDTO.getWorkCenterName())) {
                WorkCenterEntity workCenterEntity = workCenterService.lambdaQuery().eq(WorkCenterEntity::getName, importDTO.getWorkCenterName()).one();
                if (Objects.isNull(workCenterEntity)) {
                    importResult.append("系统中不存在该工作中心；");
                    canImport = false;
                } else {
                    importDTO.setWorkCenterId(workCenterEntity.getId());
                }
            }
            // 生产资源类型校验
            if (StringUtils.isNotBlank(importDTO.getProductionBasicUnitTypeName())) {
                if (StringUtils.isBlank(importDTO.getWorkCenterTypeName())) {
                    importResult.append("生产资源类型填写后，工作中心类型必填，且只能输入制造单元/班组/设备；");
                    canImport = false;
                } else {
                    if (Objects.isNull(WorkCenterTypeEnum.getCodeByName(importDTO.getWorkCenterTypeName()))) {
                        importResult.append("输入的工作中心类型不存在，只能输入制造单元/班组/设备；");
                        canImport = false;
                    } else {
                        importDTO.setWorkCenterType(WorkCenterTypeEnum.getCodeByName(importDTO.getWorkCenterTypeName()));
                        String productBasicUnitTypeKey = importDTO.getWorkCenterTypeName() + Constant.UNDERLINE + importDTO.getProductionBasicUnitTypeName();
                        if (importDTO.getProductionBasicUnitTypeName() != null && !basicUnitTypeMap.containsKey(productBasicUnitTypeKey)) {
                            importResult.append("该").append(importDTO.getWorkCenterTypeName()).append("下的生产资源类型不存在；");
                            canImport = false;
                        } else {
                            Integer productionBasicUnitTypeId;
                            if (importDTO.getWorkCenterTypeName().equals(WorkCenterTypeEnum.LINE.getName())) {
                                ModelEntity modelEntity = JSON.parseObject(JSON.toJSONString(basicUnitTypeMap.get(productBasicUnitTypeKey)), ModelEntity.class);
                                productionBasicUnitTypeId = modelEntity.getId();
                            } else if (importDTO.getWorkCenterTypeName().equals(WorkCenterTypeEnum.TEAM.getName())) {
                                TeamTypeDefEntity teamTypeDefEntity = JSON.parseObject(JSON.toJSONString(basicUnitTypeMap.get(productBasicUnitTypeKey)), TeamTypeDefEntity.class);
                                productionBasicUnitTypeId = teamTypeDefEntity.getId();
                            } else {
                                ModelEntity modelEntity = JSON.parseObject(JSON.toJSONString(basicUnitTypeMap.get(productBasicUnitTypeKey)), ModelEntity.class);
                                productionBasicUnitTypeId = modelEntity.getId();
                            }
                            importDTO.setProductionBasicUnitType(productionBasicUnitTypeId);
                        }
                    }
                }
            }
            // 生产资源校验
            if (StringUtils.isNotBlank(importDTO.getProductionBasicUnitCode())) {
                if (StringUtils.isBlank(importDTO.getWorkCenterTypeName())) {
                    importResult.append("生产资源编码填写后，工作中心类型必填，且只能输入制造单元/班组/设备；");
                    canImport = false;
                } else {
                    if (Objects.isNull(WorkCenterTypeEnum.getCodeByName(importDTO.getWorkCenterTypeName()))) {
                        importResult.append("输入的工作中心类型不存在，只能输入制造单元/班组/设备；");
                        canImport = false;
                    } else {
                        importDTO.setWorkCenterType(WorkCenterTypeEnum.getCodeByName(importDTO.getWorkCenterTypeName()));
                        String productBasicUnitKey = importDTO.getWorkCenterTypeName() + Constant.UNDERLINE + importDTO.getProductionBasicUnitCode();
                        if (importDTO.getProductionBasicUnitCode() != null && !basicUnitMap.containsKey(productBasicUnitKey)) {
                            importResult.append("该").append(importDTO.getWorkCenterTypeName()).append("下的生产资源编码不存在；");
                            canImport = false;
                        } else {
                            String productionBasicUnitName;
                            Integer productionBasicUnitId;
                            if (importDTO.getWorkCenterTypeName().equals(WorkCenterTypeEnum.LINE.getName())) {
                                ProductionLineEntity lineEntity = JSON.parseObject(JSON.toJSONString(basicUnitMap.get(productBasicUnitKey)), ProductionLineEntity.class);
                                productionBasicUnitName = lineEntity.getName();
                                productionBasicUnitId = lineEntity.getProductionLineId();
                            } else if (importDTO.getWorkCenterTypeName().equals(WorkCenterTypeEnum.TEAM.getName())) {
                                SysTeamEntity teamEntity = JSON.parseObject(JSON.toJSONString(basicUnitMap.get(productBasicUnitKey)), SysTeamEntity.class);
                                productionBasicUnitName = teamEntity.getTeamName();
                                productionBasicUnitId = teamEntity.getId();
                            } else {
                                DeviceEntity deviceEntity = JSON.parseObject(JSON.toJSONString(basicUnitMap.get(productBasicUnitKey)), DeviceEntity.class);
                                productionBasicUnitName = deviceEntity.getDeviceName();
                                productionBasicUnitId = deviceEntity.getDeviceId();
                            }
                            importDTO.setProductionBasicUnitName(productionBasicUnitName);
                            importDTO.setProductionBasicUnitId(productionBasicUnitId);
                        }
                    }
                }
            }
            // 物料类型校验
            if (StringUtils.isNotBlank(importDTO.getMaterialTypeName())) {
                DictEntity dictEntity = dictService.lambdaQuery().eq(DictEntity::getType, Constant.MATERIAL_TYPE).eq(DictEntity::getName, importDTO.getMaterialTypeName()).one();
                if (Objects.isNull(dictEntity)) {
                    importResult.append("系统中不存在该物料类型；");
                    canImport = false;
                } else {
                    importDTO.setMaterialType(dictEntity.getId());
                }
            }
            // 物料编码校验
            if (StringUtils.isNotBlank(importDTO.getMaterialCode())) {
                MaterialEntity materialEntity = materialService.lambdaQuery().eq(MaterialEntity::getCode, importDTO.getMaterialCode()).one();
                if (Objects.isNull(materialEntity)) {
                    importResult.append("系统中不存在该物料编码；");
                    canImport = false;
                } else {
                    // 如果同时填写了物料类型，需要校验该物料是否属于该物料类型
                    if (!materialEntity.getType().equals(importDTO.getMaterialType())) {
                        importResult.append("填写的物料和物料类型不匹配；");
                        canImport = false;
                    } else {
                        importDTO.setMaterialId(materialEntity.getId());
                        importDTO.setMaterialCode(materialEntity.getCode());
                    }
                }
            }
            importDTO.setVerifyPass(canImport);
            Date date = new Date();
            if (Boolean.TRUE.equals(importDTO.getVerifyPass())) {
                // 数据拷贝
                CapacityEntity capacityEntity = new CapacityEntity();
                BeanUtils.copyProperties(importDTO, capacityEntity);
                capacityEntity.setUpdateBy(operationUsername);
                capacityEntity.setCreateBy(operationUsername);
                capacityEntity.setUpdateTime(date);
                capacityEntity.setCreateTime(Objects.nonNull(capacityEntity.getCreateTime()) ? capacityEntity.getCreateTime() : new Date());
                canImports.add(capacityEntity);
                importDTO.setImportResult("数据校验通过");
            } else {
                importDTO.setImportResult(importResult.toString());
            }
        }
        return canImports;
    }

    @Override
    public ImportProgressDTO importProgress() {
        return null;
    }
}
