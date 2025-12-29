package com.yelink.dfs.service.impl.defect;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.defect.DefectBelongToTypeEnum;
import com.yelink.dfs.constant.defect.DefectDefineStateEnum;
import com.yelink.dfs.constant.defect.DefectRelatedTypeEnum;
import com.yelink.dfs.constant.defect.DefectSchemeStatusEnum;
import com.yelink.dfs.constant.defect.DefectSchemeTypeEnum;
import com.yelink.dfs.constant.defect.DefectTypeDictEnum;
import com.yelink.dfs.constant.scheme.SchemeTypeEnum;
import com.yelink.dfs.entity.common.CommonVo;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.entity.defect.DefectSchemeDetailEntity;
import com.yelink.dfs.entity.defect.DefectSchemeEntity;
import com.yelink.dfs.entity.defect.DefectSchemeFacilitiesEntity;
import com.yelink.dfs.entity.defect.DefectSchemeProductBasicUnitRelationEntity;
import com.yelink.dfs.entity.defect.vo.SchemeDefectTypeSortElementVO;
import com.yelink.dfs.entity.defect.vo.SchemeDefectTypeSortVO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.product.ProcedureDefDefectDefineEntity;
import com.yelink.dfs.entity.product.ProcedureDefectSchemeEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.defect.DefectSchemeMapper;
import com.yelink.dfs.open.v1.defect.dto.DefectSchemeSelectDTO;
import com.yelink.dfs.open.v2.defect.dto.DefectSchemeDetailQueryDTO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.defect.DefectDefineService;
import com.yelink.dfs.service.defect.DefectSchemeDetailService;
import com.yelink.dfs.service.defect.DefectSchemeFacilitiesService;
import com.yelink.dfs.service.defect.DefectSchemeProductBasicUnitRelationService;
import com.yelink.dfs.service.defect.DefectSchemeService;
import com.yelink.dfs.service.defect.SchemeDefectTypeSortService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.product.ProcedureDefDefectDefineService;
import com.yelink.dfs.service.product.ProcedureDefectSchemeService;
import com.yelink.dfs.service.product.ProcedureService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.vo.DefectSchemeVO;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
@Service
public class DefectSchemeServiceImpl extends ServiceImpl<DefectSchemeMapper, DefectSchemeEntity> implements DefectSchemeService {
    @Resource
    private SysUserService userService;
    @Resource
    private BaseTypeService baseTypeService;
    @Resource
    private DefectDefineService defineService;
    @Resource
    private DefectSchemeDetailService schemeDetailService;
    @Resource
    private DefectSchemeProductBasicUnitRelationService schemeProductBasicUnitRelationService;
    @Resource
    @Lazy
    private DefectSchemeFacilitiesService defectSchemeFacilitiesService;
    @Resource
    private DefectSchemeFacilitiesService schemeFacilitiesService;
    @Resource
    private MessagePushToKafkaService kafkaService;
    @Resource
    private ProcedureDefectSchemeService procedureDefectSchemeService;
    @Resource
    private SchemeDefectTypeSortService schemeDefectTypeSortService;
    @Resource
    private ProcedureService procedureService;
    @Resource
    private DictService dictService;
    @Resource
    private ProcedureDefDefectDefineService procedureDefDefectDefineService;
    @Resource
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;
    @Resource
    @Lazy
    private FacilitiesService facilitiesService;
    @Resource
    @Lazy
    private SysTeamService teamService;
    @Resource
    @Lazy
    private DeviceService deviceService;

    @Override
    public Page<DefectSchemeEntity> getList(DefectSchemeSelectDTO dto) {
        Integer current = dto.getCurrent();
        Integer size = dto.getSize();

        LambdaQueryWrapper<DefectSchemeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(dto.getSchemeName()), DefectSchemeEntity::getSchemeName, dto.getSchemeName());
        wrapper.eq(StringUtils.isNotBlank(dto.getSchemeAllName()), DefectSchemeEntity::getSchemeName, dto.getSchemeAllName());
        if (StringUtils.isNotBlank(dto.getSchemeType())) {
            List<String> strings = Arrays.stream(dto.getSchemeType().split(Constants.SEP)).map(String::valueOf).collect(Collectors.toList());
            wrapper.in(DefectSchemeEntity::getSchemeType, strings);
        }
        if (StringUtils.isNotBlank(dto.getStatus())) {
            List<Integer> processStatus = Arrays.stream(dto.getStatus().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            wrapper.in(DefectSchemeEntity::getStatus, processStatus);
        }
        if (StringUtils.isNotBlank(dto.getType())) {
            // 特殊处理，尽可能和工作中心的类型一致
            List<String> types = Arrays.stream(dto.getType().split(Constants.SEP)).collect(Collectors.toList());
            List<String> changeTypes = new ArrayList<>();
            for (String type : types) {
                changeTypes.add(type.equals(WorkCenterTypeEnum.LINE.getCode()) ? DefectRelatedTypeEnum.STATION.getCode() : type);
            }
            wrapper.in(DefectSchemeEntity::getType, changeTypes);
//            List<Integer> schemeIds = productBasicUnitRelationService.lambdaQuery()
//                    .in(DefectSchemeProductBasicUnitRelationEntity::getType, types)
//                    .list().stream()
//                    .map(DefectSchemeProductBasicUnitRelationEntity::getSchemeId)
//                    .distinct()
//                    .collect(Collectors.toList());
//            if (CollectionUtils.isEmpty(schemeIds)) {
//                wrapper.isNull(DefectSchemeEntity::getSchemeId);
//            } else {
//                wrapper.in(DefectSchemeEntity::getSchemeId, schemeIds);
//            }
        }
        wrapper.orderByDesc(DefectSchemeEntity::getCreateTime);
        Page<DefectSchemeEntity> page = new Page<>();
        if (current == null || size == null) {
            List<DefectSchemeEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), wrapper);
        }
        List<DefectSchemeEntity> records = page.getRecords();
        setNameByList(records);
        return page;

    }

    @Override
    public void setNameByList(List<DefectSchemeEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        String[] userNames = Stream.concat(list.stream().map(DefectSchemeEntity::getCreateBy),
                        list.stream().map(DefectSchemeEntity::getCreateBy)).filter(StringUtils::isNotBlank)
                .distinct().toArray(String[]::new);
        List<SysUserEntity> userEntities = userService.selectByUsernames(userNames);
        Map<String, String> map = userEntities.stream()
                .collect(Collectors.toMap(o -> o.getUsername().toLowerCase(), SysUserEntity::getNickname));
        list.forEach(o -> {
            o.setStatusName(DefectSchemeStatusEnum.getNameByCode(o.getStatus()));
            o.setSchemeTypeName(DefectSchemeTypeEnum.getNameByCode(o.getSchemeType()));
            o.setTypeName(DefectRelatedTypeEnum.getNameByCode(o.getType()));
            o.setCreateByName(map.get(o.getCreateBy()));
            o.setUpdateByName(map.get(o.getUpdateBy()));
        });
    }

    private void setNameByEntity(DefectSchemeEntity entity) {
        entity.setStatusName(DefectSchemeStatusEnum.getNameByCode(entity.getStatus()));
        entity.setSchemeTypeName(DefectSchemeTypeEnum.getNameByCode(entity.getSchemeType()));
        entity.setTypeName(DefectRelatedTypeEnum.getNameByCode(entity.getType()));
        String nickname = userService.getNicknameByUsername(entity.getCreateBy());
        String updateName = userService.getNicknameByUsername(entity.getUpdateBy());
        entity.setCreateByName(nickname);
        entity.setUpdateByName(updateName);
    }

    @Override
    public DefectSchemeEntity getSchemeDetail(Integer schemeId) {
        DefectSchemeEntity entity = this.getById(schemeId);
        if (entity != null) {
            List<DefectDefineEntity> defineEntities = getDefineEntitiesBySchemeId(schemeId);
            entity.setDefineEntities(defineEntities);
            setNameByEntity(entity);
            entity.setProductBasicUnitRelationEntities(schemeProductBasicUnitRelationService.lambdaQuery().eq(DefectSchemeProductBasicUnitRelationEntity::getSchemeId, schemeId).list());
            entity.setSortList(schemeDefectTypeSortService.getDefectTypeSortList(
                    schemeId,
                    SchemeTypeEnum.DEFECT.getTypeCode(),
                    defineEntities.stream().map(DefectDefineEntity::getDefectType).collect(Collectors.toSet())
            ));
        }
        return entity;
    }

    private List<DefectDefineEntity> getDefineEntitiesBySchemeId(Integer schemeId) {
        LambdaQueryWrapper<DefectSchemeDetailEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefectSchemeDetailEntity::getSchemeId, schemeId);
        List<DefectSchemeDetailEntity> entities = schemeDetailService.list(wrapper);
        if (CollectionUtils.isEmpty(entities)) {
            return new ArrayList<>();
        }
        Map<Integer, String> map = entities.stream().collect(HashMap::new, (m, item) -> m.put(item.getDefectId(), item.getRemark()), HashMap::putAll);
        List<DefectDefineEntity> defineEntities = defineService.listByIds(map.keySet());
        // 获取不良类型名称
        Map<String, String> defectTypeMap = dictService.listByType(DefectTypeDictEnum.DEFECT_TYPE.getCode())
                .stream().collect(Collectors.toMap(DictEntity::getCode, DictEntity::getName));
        for (DefectDefineEntity entity : defineEntities) {
            entity.setSchemeRemark(map.get(entity.getDefectId()));
            entity.setDefectTypeName(defectTypeMap.get(entity.getDefectType()));
        }
        return defineEntities;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addScheme(DefectSchemeEntity entity) {
        entity.setStatus(DefectSchemeStatusEnum.CREATE.getCode());
        this.save(entity);
        Integer schemeId = entity.getSchemeId();
        // 关联不良信息
        saveDefectSchemeDefineRelation(entity);
        // 关联生产基本单元
        saveDefectSchemeProductBasicUnitRelation(entity);
        // 保存顺序
        schemeDefectTypeSortService.edit(
                SchemeDefectTypeSortVO.builder()
                        .schemeId(schemeId)
                        .schemeType(SchemeTypeEnum.DEFECT.getTypeCode())
                        .add(true)
                        .list(entity.getSortList())
                        .build()
        );
        kafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.DEFECT_SCHEME_ADD_MESSAGE);
    }

    private void saveDefectSchemeProductBasicUnitRelation(DefectSchemeEntity defectSchemeEntity) {
        // 删除原数据
        schemeProductBasicUnitRelationService.lambdaUpdate().eq(DefectSchemeProductBasicUnitRelationEntity::getSchemeId, defectSchemeEntity.getSchemeId()).remove();
        if (CollectionUtils.isEmpty(defectSchemeEntity.getProductBasicUnitRelationEntities())) {
            return;
        }
        List<DefectSchemeProductBasicUnitRelationEntity> basicUnitRelationEntities = defectSchemeEntity.getProductBasicUnitRelationEntities().stream()
                .map(o -> DefectSchemeProductBasicUnitRelationEntity.builder()
                        .schemeId(defectSchemeEntity.getSchemeId())
                        .type(defectSchemeEntity.getType())
                        .productBasicUnitId(o.getProductBasicUnitId())
                        .productBasicUnitCode(o.getProductBasicUnitCode())
                        .productBasicUnitName(o.getProductBasicUnitName())
                        .build()
                ).collect(Collectors.toList());
        for (DefectSchemeProductBasicUnitRelationEntity basicUnitRelationEntity : basicUnitRelationEntities) {
            Long count = schemeProductBasicUnitRelationService.lambdaQuery()
                    .eq(DefectSchemeProductBasicUnitRelationEntity::getType, basicUnitRelationEntity.getType())
                    .eq(DefectSchemeProductBasicUnitRelationEntity::getProductBasicUnitId, basicUnitRelationEntity.getProductBasicUnitId())
                    .count();
            if (count > 0) {
                throw new ResponseException(RespCodeEnum.SCHEME_PRODUCT_BASIC_UNIT_RELATION_EXISTS.fmtDes(basicUnitRelationEntity.getProductBasicUnitName()));
            }
        }
        schemeProductBasicUnitRelationService.saveBatch(basicUnitRelationEntities);
        // 如果关联的是工位，则需要刷新工位和质检方案的关联关系
        if (defectSchemeEntity.getType().equals(DefectRelatedTypeEnum.STATION.getCode())) {
            for (DefectSchemeProductBasicUnitRelationEntity basicUnitRelationEntity : basicUnitRelationEntities) {
                DefectSchemeFacilitiesEntity build = DefectSchemeFacilitiesEntity.builder()
                        .fid(basicUnitRelationEntity.getProductBasicUnitId()).schemeId(defectSchemeEntity.getSchemeId()).build();
                LambdaUpdateWrapper<DefectSchemeFacilitiesEntity> wrapper = new LambdaUpdateWrapper<>();
                wrapper.eq(DefectSchemeFacilitiesEntity::getFid, basicUnitRelationEntity.getProductBasicUnitId());
                DefectSchemeFacilitiesEntity one = defectSchemeFacilitiesService.getOne(wrapper);
                if (one == null) {
                    defectSchemeFacilitiesService.save(build);
                } else {
                    build.setId(one.getId());
                    defectSchemeFacilitiesService.updateById(build);
                }
            }
        }
    }

    private void saveDefectSchemeDefineRelation(DefectSchemeEntity defectSchemeEntity) {
        if (CollectionUtils.isEmpty(defectSchemeEntity.getDefineEntities())) {
            return;
        }
        List<DefectSchemeDetailEntity> list = new ArrayList<>();
        for (DefectDefineEntity defineEntity : defectSchemeEntity.getDefineEntities()) {
            list.add(DefectSchemeDetailEntity.builder()
                    .schemeId(defectSchemeEntity.getSchemeId())
                    .remark(defineEntity.getSchemeRemark())
                    .defectId(defineEntity.getDefectId())
                    .build());
        }
        schemeDetailService.saveBatch(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateScheme(DefectSchemeEntity entity) {
        Integer schemeId = entity.getSchemeId();
        LambdaUpdateWrapper<DefectSchemeEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DefectSchemeEntity::getSchemeId, schemeId)
                .set(DefectSchemeEntity::getSchemeName, entity.getSchemeName())
                .set(DefectSchemeEntity::getSchemeType, entity.getSchemeType())
                .set(DefectSchemeEntity::getType, entity.getType())
                .set(DefectSchemeEntity::getStatus, entity.getStatus())
                .set(DefectSchemeEntity::getRemark, entity.getRemark())
                .set(DefectSchemeEntity::getUpdateBy, entity.getUpdateBy())
                .set(DefectSchemeEntity::getUpdateTime, entity.getUpdateTime())
                .set(DefectSchemeEntity::getQualifiedCheck, entity.getQualifiedCheck());
        this.update(updateWrapper);
        List<DefectDefineEntity> entities = entity.getDefineEntities();
        if (CollectionUtils.isEmpty(entities)) {
            return;
        }
        LambdaQueryWrapper<DefectSchemeDetailEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefectSchemeDetailEntity::getSchemeId, schemeId);
        schemeDetailService.remove(wrapper);
        List<DefectSchemeDetailEntity> list = new ArrayList<>(entities.size());
        DefectSchemeDetailEntity.DefectSchemeDetailEntityBuilder builder = DefectSchemeDetailEntity.builder();
        for (DefectDefineEntity defineEntity : entities) {
            list.add(builder.schemeId(schemeId).defectId(defineEntity.getDefectId()).remark(defineEntity.getSchemeRemark()).build());
        }
        schemeDetailService.saveBatch(list);
        // 保存顺序
        schemeDefectTypeSortService.edit(
                SchemeDefectTypeSortVO.builder()
                        .schemeId(schemeId)
                        .schemeType(SchemeTypeEnum.DEFECT.getTypeCode())
                        .add(false)
                        .list(entity.getSortList())
                        .build()
        );
        // 更新生产基本单元
        saveDefectSchemeProductBasicUnitRelation(entity);
        kafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.DEFECT_SCHEME_UPDATE_MESSAGE);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeSchemeById(Integer schemeId) {
        DefectSchemeEntity entity = this.getById(schemeId);
        if (entity == null) {
            return;
        }
        // 检查是否关联下游数据--工位、工艺工序
        Long facRelatedCount = schemeFacilitiesService.lambdaQuery().eq(DefectSchemeFacilitiesEntity::getSchemeId, schemeId).count();
        if (facRelatedCount > 0) {
            throw new ResponseException(RespCodeEnum.EXIST_RELATED_FAC);
        }
        Long procedureRelatedCount = procedureDefectSchemeService.lambdaQuery().eq(ProcedureDefectSchemeEntity::getSchemeId, schemeId).count();
        if (procedureRelatedCount > 0) {
            throw new ResponseException(RespCodeEnum.EXIST_RELATED_CRAFT_PROCEDURE);
        }

        this.removeById(schemeId);
        LambdaQueryWrapper<DefectSchemeDetailEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefectSchemeDetailEntity::getSchemeId, schemeId);
        schemeDetailService.remove(wrapper);
        kafkaService.pushOldMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.DEFECT_SCHEME_DELETE_MESSAGE);
        // 同时删除排序方案
        this.schemeDefectTypeSortService.removeBySchemeId(schemeId, SchemeTypeEnum.DEFECT.getTypeCode());
        // 删除关联的生产基本单元
        schemeProductBasicUnitRelationService.remove(new LambdaQueryWrapper<DefectSchemeProductBasicUnitRelationEntity>()
                .eq(DefectSchemeProductBasicUnitRelationEntity::getSchemeId, schemeId));
    }

    @Override
    public List<DefectSchemeEntity> getReleasedList(String type) {
        DefectSchemeSelectDTO selectDTO = DefectSchemeSelectDTO.builder()
                .status(String.valueOf(DefectSchemeStatusEnum.RELEASED.getCode()))
                .type(type)
                .build();
        Page<DefectSchemeEntity> page = getList(selectDTO);
        return page.getRecords();
    }

    @Override
    public Map<String, List<DefectDefineEntity>> getSchemeByFid(Integer fid) {
        DefectSchemeFacilitiesEntity schemeFacilitiesEntity = schemeFacilitiesService.getSchemeByFid(fid);
        if (Objects.isNull(schemeFacilitiesEntity) || schemeFacilitiesEntity.getSchemeId() == null) {
            return new HashMap<>();
        }
        return getDefectTypeDefectsMap(schemeFacilitiesEntity.getSchemeId());
    }

    @Override
    public Map<String, Map<String, List<DefectDefineEntity>>> getSchemeByWorkOrderAndProcedure(String workOrderNumber, Integer procedureId) {
        Map<String, Map<String, List<DefectDefineEntity>>> hashMaps = new HashMap<>();
        // 获取工艺工序
        WorkOrderProcedureRelationEntity workOrderProcedure = workOrderProcedureRelationService.lambdaQuery()
                .eq(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderNumber)
                .eq(WorkOrderProcedureRelationEntity::getProcedureId, procedureId)
                .last("limit 1")
                .one();
        if (!Objects.isNull(workOrderProcedure)) {
            ProcedureDefectSchemeEntity procedureDefectSchemeEntity = procedureDefectSchemeService.getOneById(workOrderProcedure.getCraftProcedureId());
            if (!Objects.isNull(procedureDefectSchemeEntity)) {
                HashMap<String, List<DefectDefineEntity>> defectTypeDefectsMap = getDefectTypeDefectsMap(procedureDefectSchemeEntity.getSchemeId());
                hashMaps.put(DefectBelongToTypeEnum.CRAFT_PROCEDURE.getName(), defectTypeDefectsMap);
                return hashMaps;
            }
        }
        //查询工序对应的质检不良项
        getProcedureDefects(procedureId, hashMaps);
        return hashMaps;
    }

    @Override
    public Map<String, Map<String, List<DefectDefineEntity>>> getDefects(Integer fid, Integer craftProcedureId) {
        Map<String, Map<String, List<DefectDefineEntity>>> hashMaps = new HashMap<>();
        // 获取工艺工序
        ProcedureDefectSchemeEntity procedureDefectSchemeEntity = procedureDefectSchemeService.getOneById(craftProcedureId);
        if (procedureDefectSchemeEntity != null) {
            HashMap<String, List<DefectDefineEntity>> defectTypeDefectsMap = getDefectTypeDefectsMap(procedureDefectSchemeEntity.getSchemeId());
            if (!defectTypeDefectsMap.isEmpty()) {
                hashMaps.put(DefectBelongToTypeEnum.CRAFT_PROCEDURE.getName(), defectTypeDefectsMap);
                return hashMaps;
            }
        }
        //获取工位关联检查方案
        Map<String, List<DefectDefineEntity>> schemeMap = getSchemeByFid(fid);
        if (!schemeMap.isEmpty()) {
            hashMaps.put(DefectBelongToTypeEnum.STATION.getName(), schemeMap);
        }
        return hashMaps;
    }

    @Override
    public List<CommonVo> getProductBasicUnitListByType(String type, Integer schemeId) {
        // 已关联的生产基本单元
        List<Integer> productBasicUnitIds = schemeProductBasicUnitRelationService.lambdaQuery()
                .ne(schemeId != null, DefectSchemeProductBasicUnitRelationEntity::getSchemeId, schemeId)
                .eq(DefectSchemeProductBasicUnitRelationEntity::getType, type)
                .list()
                .stream().map(DefectSchemeProductBasicUnitRelationEntity::getProductBasicUnitId).toList();
        List<CommonVo> vos = new ArrayList<>();
        if (type.equals(DefectRelatedTypeEnum.STATION.getCode())) {
            vos = facilitiesService.lambdaQuery()
                    .notIn(!CollectionUtils.isEmpty(productBasicUnitIds), FacilitiesEntity::getFid, productBasicUnitIds)
                    .list().stream()
                    .map(facility -> CommonVo.builder()
                            .id(facility.getFid())
                            .code(facility.getFcode())
                            .name(facility.getFname())
                            .build()
                    ).collect(Collectors.toList());
        } else if (type.equals(DefectRelatedTypeEnum.DEVICE.getCode())) {
            vos = deviceService.lambdaQuery()
                    .notIn(!CollectionUtils.isEmpty(productBasicUnitIds), DeviceEntity::getDeviceId, productBasicUnitIds)
                    .list().stream()
                    .map(device -> CommonVo.builder()
                            .id(device.getDeviceId())
                            .code(device.getDeviceCode())
                            .name(device.getDeviceName())
                            .build()
                    )
                    .collect(Collectors.toList());
        } else {
            vos = teamService.lambdaQuery()
                    .notIn(!CollectionUtils.isEmpty(productBasicUnitIds), SysTeamEntity::getId, productBasicUnitIds)
                    .list().stream()
                    .map(team -> CommonVo.builder()
                            .id(team.getId())
                            .code(team.getTeamCode())
                            .name(team.getTeamName())
                            .build()
                    )
                    .collect(Collectors.toList());
        }
        return vos;
    }

    /**
     * 通过工序id查询工序不良信息
     *
     * @param procedureId
     * @param hashMaps
     */
    private void getProcedureDefects(Integer procedureId, Map<String, Map<String, List<DefectDefineEntity>>> hashMaps) {
        ProcedureEntity one = procedureService.lambdaQuery().eq(ProcedureEntity::getProcedureId, procedureId).select(ProcedureEntity::getProcedureCode, ProcedureEntity::getQualifiedCheck).one();
        if (Objects.isNull(one)) {
            throw new ResponseException(RespCodeEnum.PROCEDURE_IS_NOT_EXIST);
        }
        List<ProcedureDefDefectDefineEntity> list = procedureDefDefectDefineService.lambdaQuery().eq(ProcedureDefDefectDefineEntity::getProcedureCode, one.getProcedureCode()).list();
        if (!CollectionUtils.isEmpty(list)) {
            List<DefectDefineEntity> defineEntities = defineService.listByIds(list.stream().map(ProcedureDefDefectDefineEntity::getDefectDefineId).collect(Collectors.toSet()));
            Map<String, List<DefectDefineEntity>> collect = defineEntities.stream().collect(Collectors.groupingBy(DefectDefineEntity::getDefectType));
            LinkedHashMap<String, List<DefectDefineEntity>> maps = new LinkedHashMap<>();
            for (String key : collect.keySet()) {
                DictEntity dictEntity = dictService.lambdaQuery().eq(DictEntity::getType, DefectTypeDictEnum.DEFECT_TYPE.getCode()).eq(DictEntity::getCode, key).one();
                maps.put(dictEntity.getName(), collect.get(key));
            }
            hashMaps.put(DefectBelongToTypeEnum.PROCEDURE.getName(), maps);
            // 新增合格项
            if (one.getQualifiedCheck()) {
                List<DefectDefineEntity> defectDefineEntityList = getKeyOrNull(maps);
                DefectDefineEntity build = DefectDefineEntity.builder()
                        .defectId(Constant.QUALIFIED_ID)
                        .defectName(Constant.QUALIFIED_TYPE_NAME)
                        .defectCode(Constant.QUALIFIED_CODE)
                        .defectTypeName(Constant.QUALIFIED_TYPE_NAME)
                        .defectType(Constant.QUALIFIED_CODE)
                        .state(DefectDefineStateEnum.RELEASED.getCode())
                        .stateName(DefectDefineStateEnum.RELEASED.getName())
                        .build();
                defectDefineEntityList.add(0, build);
            }
        }
    }

    private HashMap<String, List<DefectDefineEntity>> getDefectTypeDefectsMap(Integer schemeId) {
        DefectSchemeEntity entity = this.getById(schemeId);
        if (entity == null) {
            return new HashMap<>();
        }
        List<DefectDefineEntity> defineEntities = getDefineEntitiesBySchemeId(schemeId);
        if (CollectionUtils.isEmpty(defineEntities)) {
            return new HashMap<>();
        }
        for (DefectDefineEntity defectDefineEntity : defineEntities) {
            defectDefineEntity.setSchemeId(schemeId);
        }
        Map<String, List<DefectDefineEntity>> map = defineEntities.stream()
                .collect(Collectors.groupingBy(DefectDefineEntity::getDefectType));

        LinkedHashMap<String, List<DefectDefineEntity>> linkedHashMap = new LinkedHashMap<>();
        // 根据枚举排序
        List<SchemeDefectTypeSortElementVO> sortTypeList = schemeDefectTypeSortService.listBySchemeId(schemeId, SchemeTypeEnum.DEFECT.getTypeCode());
        sortTypeList.forEach(e -> {
            List<DefectDefineEntity> defectDefineEntities = map.get(e.getDefectType());
            if (!CollectionUtils.isEmpty(defectDefineEntities)) {
                linkedHashMap.put(e.getDefectName(), defectDefineEntities);
            }
        });
        // 新增合格项
        if (entity.getQualifiedCheck() != null && entity.getQualifiedCheck()) {
            List<DefectDefineEntity> defectDefineEntityList = getKeyOrNull(linkedHashMap);
            if (!CollectionUtils.isEmpty(defectDefineEntityList)) {
                DefectDefineEntity build = DefectDefineEntity.builder()
                        .defectId(Constant.QUALIFIED_ID)
                        .defectName(Constant.QUALIFIED_TYPE_NAME)
                        .defectCode(Constant.QUALIFIED_CODE)
                        .defectTypeName(Constant.QUALIFIED_TYPE_NAME)
                        .defectType(Constant.QUALIFIED_CODE)
                        .schemeId(entity.getSchemeId())
                        .state(DefectDefineStateEnum.RELEASED.getCode())
                        .stateName(DefectDefineStateEnum.RELEASED.getName())
                        .build();
                defectDefineEntityList.add(0, build);
            }
        }
        return linkedHashMap;
    }

    /**
     * 获取map中第一个key值
     *
     * @param linkedHashMap 数据源
     * @return
     */
    public static List<DefectDefineEntity> getKeyOrNull(LinkedHashMap<String, List<DefectDefineEntity>> linkedHashMap) {
        List<DefectDefineEntity> defectDefineEntityList = new ArrayList<>();
        for (Map.Entry<String, List<DefectDefineEntity>> entry : linkedHashMap.entrySet()) {
            defectDefineEntityList = entry.getValue();
            if (!CollectionUtils.isEmpty(defectDefineEntityList)) {
                break;
            }
        }
        return defectDefineEntityList;
    }

    @Override
    public DefectSchemeVO detail(DefectSchemeDetailQueryDTO dto) {
        DefectSchemeEntity defectScheme = this.getById(dto.getSchemeId());
        if(defectScheme == null) {
            return null;
        }
        List<DefectDefineEntity> defines = getDefineEntitiesBySchemeId(defectScheme.getSchemeId());
        defectScheme.setDefineEntities(defines);
        setNameByList(Collections.singletonList(defectScheme));
        return JacksonUtil.convertObject(defectScheme, DefectSchemeVO.class);
    }

    @Override
    public void setAdditionInfo(List<DefectSchemeEntity> records, List<String> queryAddition) {
        if (CollectionUtils.isEmpty(records) || CollectionUtils.isEmpty(queryAddition)) {
            return;
        }
        for (DefectSchemeEntity defectScheme : records) {
            if (queryAddition.contains("defineEntities")) {
                List<DefectDefineEntity> defines = getDefineEntitiesBySchemeId(defectScheme.getSchemeId());
                defectScheme.setDefineEntities(defines);
            }
        }
    }
}
