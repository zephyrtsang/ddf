package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.constant.product.DataTypeEnum;
import com.yelink.dfs.constant.product.InspectComparatorEnum;
import com.yelink.dfs.constant.product.ProcedureInspectBooleanEnum;
import com.yelink.dfs.constant.product.ProcedureInspectStateEnum;
import com.yelink.dfs.entity.common.VersionChangeCraftProcedureDTO;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureInspectionEntity;
import com.yelink.dfs.entity.product.dto.CraftProcedureDefaultConfigDTO;
import com.yelink.dfs.entity.product.dto.InspectCompareDTO;
import com.yelink.dfs.mapper.defect.DefectDefineMapper;
import com.yelink.dfs.mapper.product.ProcedureInspectionConfigMapper;
import com.yelink.dfs.open.v1.craft.vo.ProcedureInspectionConfigSelectDTO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.common.VersionChangeRecordService;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.ProcedureInspectionConfigDefectService;
import com.yelink.dfs.service.product.ProcedureInspectionConfigService;
import com.yelink.dfs.service.product.ProcedureInspectionService;
import com.yelink.dfs.service.product.ProcedureService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.CompatorStateEnumDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigDefectEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.StringJudgmentUtil;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author yangyang
 * @Date 2022/5/6 11:49
 */
@Service
public class ProcedureInspectionConfigServiceImpl extends ServiceImpl<ProcedureInspectionConfigMapper, ProcedureInspectionConfigEntity> implements ProcedureInspectionConfigService {
    @Lazy
    @Autowired
    private ProcedureInspectionService procedureInspectionService;
    @Autowired
    @Lazy
    private FacilitiesService facilitiesService;
    @Autowired
    private ModelService modelService;
    @Lazy
    @Autowired
    private CraftProcedureService craftProcedureService;
    @Lazy
    @Autowired
    private WorkOrderService workOrderService;
    @Autowired
    private MessagePushToKafkaService messagePushToKafkaService;
    @Autowired
    private ProcedureService procedureService;
    @Autowired
    private DefectDefineMapper defectDefineMapper;
    @Autowired
    private ProcedureInspectionConfigDefectService procedureInspectionConfigDefectService;
    @Resource
    private VersionChangeRecordService versionChangeRecordService;
    @Resource
    private BaseTypeService baseTypeService;

    @Override
    public void removeProcedureInspectById(Integer id) {
        ProcedureInspectionConfigEntity procedureInspectionConfigEntity = this.getById(id);
        UpdateWrapper<ProcedureInspectionConfigEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(ProcedureInspectionConfigEntity::getProcedureInspectionId, id);
        remove(updateWrapper);
        //推送消息
        messagePushToKafkaService.pushNewMessage(procedureInspectionConfigEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.PROCEDURE_INSPECTION_CONFIG_DELETE_MESSAGE);
    }

    @Override
    public List<ProcedureInspectionEntity> getList(Integer craftProcedureId) {
        List<ProcedureInspectionEntity> list = procedureInspectionService.getProcedureInspectionListByState(ProcedureInspectStateEnum.RELEASED.getFieldEname());
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        List<ProcedureInspectionConfigEntity> inspectionConfigEntityList = this.lambdaQuery()
                .eq(ProcedureInspectionConfigEntity::getCraftProcedureId, craftProcedureId)
                .list();
        if (CollectionUtils.isEmpty(inspectionConfigEntityList)) {
            return list;
        }
        // 过滤掉已添加过的检验项
        List<Integer> collect = inspectionConfigEntityList.stream().map(ProcedureInspectionConfigEntity::getProcedureInspectionId).collect(Collectors.toList());
        list = list.stream().filter(o -> !collect.contains(o.getId())).collect(Collectors.toList());
        return list;
    }

    @Override
    public void saveProcedureInspectionConfig(ProcedureInspectionConfigEntity entity) {
        // 如果工序检验项定义id不为空，说明需要关联工序检验项定义
        if (Objects.nonNull(entity.getProcedureInspectionId())) {
            ProcedureInspectionEntity procedureInspectionEntity = procedureInspectionService.getProcedureInspectionDetail(entity.getProcedureInspectionId());
            if (procedureInspectionEntity == null) {
                return;
            }
            entity.setInspectionCode(procedureInspectionEntity.getInspectionCode());
            entity.setInspectionName(procedureInspectionEntity.getInspectionName());
            entity.setInspectionStandard(procedureInspectionEntity.getInspectionStandard());
            entity.setInspectionInstrument(procedureInspectionEntity.getInspectionInstrument());
            entity.setDataType(procedureInspectionEntity.getDataType());
            entity.setGroupCode(procedureInspectionEntity.getGroupCode());
        } else {
            // 同步添加到工序检验项定义
            ProcedureInspectionEntity procedureInspectionEntity = JacksonUtil.convertObject(entity, ProcedureInspectionEntity.class);
            procedureInspectionEntity.setId(null);
            procedureInspectionService.addReleasedDefine(procedureInspectionEntity);
            entity.setProcedureInspectionId(procedureInspectionEntity.getId());
        }
        // 字段重复校验
        fieldJudge(entity);
        // 校验字段规则
        checkFieldRules(entity.getStandardValue(), entity.getUpperLimit(), entity.getDownLimit(), entity.getDataType());
        this.save(entity);
        // 更新工序检验不良
        procedureInspectionConfigDefectService.updateDefectEntities(Stream.of(entity).collect(Collectors.toList()));
        versionChangeRecordService.changeVersionCraftProcedure(VersionChangeCraftProcedureDTO.builder()
                .description("检验项 - 新增")
                .craftProcedureId(entity.getCraftProcedureId())
                .build()
        );
        //推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.PROCEDURE_INSPECTION_CONFIG_ADD_MESSAGE);
    }

    /**
     * 同个工艺工序下，编码和名称都不能重复
     */
    private void fieldJudge(ProcedureInspectionConfigEntity configEntity) {
        Long codeCount = this.lambdaQuery().eq(ProcedureInspectionConfigEntity::getCraftId, configEntity.getCraftId())
                .eq(ProcedureInspectionConfigEntity::getCraftProcedureId, configEntity.getCraftProcedureId())
                .eq(ProcedureInspectionConfigEntity::getInspectionCode, configEntity.getInspectionCode())
                .count();
        Long nameCount = this.lambdaQuery().eq(ProcedureInspectionConfigEntity::getCraftId, configEntity.getCraftId())
                .eq(ProcedureInspectionConfigEntity::getCraftProcedureId, configEntity.getCraftProcedureId())
                .eq(ProcedureInspectionConfigEntity::getInspectionName, configEntity.getInspectionName())
                .count();
        if (codeCount > 0) {
            throw new ResponseException(RespCodeEnum.PROCEDURE_PROCESS_PARAMETER_CODE_IS_DUPLICATE);
        }
        if (nameCount > 0) {
            throw new ResponseException(RespCodeEnum.PROCEDURE_PROCESS_PARAMETER_NAME_IS_DUPLICATE);
        }
    }

    /**
     * 校验字段规则
     *
     * @param standardValue 标准值
     * @param upperLimit    上限
     * @param downLimit     下限
     * @param dataType      数据类型
     */
    @Override
    public void checkFieldRules(String standardValue, String upperLimit, String downLimit, String dataType) {
        //不同的数据类型判断标准值，上限，下限
        if (dataType.equals(DataTypeEnum.NUMERICAL_TYPE.getFieldEname())) {
            //数值类型(标准值、上限、下限只能为数值)
            if (!StringUtils.isBlank(standardValue)
                    && !StringJudgmentUtil.isFloat(standardValue)) {
                //标准值只能输入数值
                throw new ResponseException(RespCodeEnum.STANDARD_VALUE_CAN_ONLY_BE_NUMERIC);
            }
            if (!StringUtils.isBlank(upperLimit)
                    && !StringJudgmentUtil.isFloat(upperLimit)) {
                //上限只能输入数值
                throw new ResponseException(RespCodeEnum.UPPER_VALUE_CAN_ONLY_BE_NUMERIC);
            }
            if (!StringUtils.isBlank(downLimit)
                    && !StringJudgmentUtil.isFloat(downLimit)) {
                //下限只能输入数值
                throw new ResponseException(RespCodeEnum.DOWN_VALUE_CAN_ONLY_BE_NUMERIC);
            }
        }
    }

    @Override
    public void updateProcedureInspectionConfig(ProcedureInspectionConfigEntity entity) {
        // 如果工序检验项定义id不为空，说明需要关联工序检验项定义
        if (Objects.nonNull(entity.getProcedureInspectionId())) {
            ProcedureInspectionEntity procedureInspectionEntity = procedureInspectionService.getProcedureInspectionDetail(entity.getProcedureInspectionId());
            if (procedureInspectionEntity == null) {
                return;
            }
            entity.setDataType(procedureInspectionEntity.getDataType());
            entity.setGroupCode(procedureInspectionEntity.getGroupCode());
        } else {
            // 同步添加到工序检验项定义
            ProcedureInspectionEntity procedureInspectionEntity = JacksonUtil.convertObject(entity, ProcedureInspectionEntity.class);
            procedureInspectionEntity.setId(null);
            procedureInspectionService.addReleasedDefine(procedureInspectionEntity);
            entity.setProcedureInspectionId(procedureInspectionEntity.getId());
        }
        // 校验字段规则
        checkFieldRules(entity.getStandardValue(), entity.getUpperLimit(), entity.getDownLimit(), entity.getDataType());
        this.updateById(entity);
        // 更新工序检验不良
        procedureInspectionConfigDefectService.updateDefectEntities(Stream.of(entity).collect(Collectors.toList()));
        versionChangeRecordService.changeVersionCraftProcedure(VersionChangeCraftProcedureDTO.builder()
                .description("检验项 - 更新")
                .craftProcedureId(entity.getCraftProcedureId())
                .build()
        );
        //推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.PROCEDURE_INSPECTION_CONFIG_UPDATE_MESSAGE);
    }

    @Override
    public Double getStandard(Integer facId, String workOrderNumber, String name) {
        Double standardValue = null;
        //根据工位id查询对应的工位类型
        FacilitiesEntity facilitiesEntity = facilitiesService.detail(facId);
        ModelEntity modelEntity = modelService.getEntityById(facilitiesEntity.getModelId());
        //查询工单下的工艺，工艺下的工序列表
        WorkOrderEntity workOrderEntity = workOrderService.getWorkOrderByNumber(workOrderNumber);
        if (workOrderEntity == null) {
            throw new ResponseException("关联工单" + workOrderNumber + "已不存在");
        }
        //根据工位类型和工艺id查询工艺下的工序
        LambdaQueryWrapper<CraftProcedureEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CraftProcedureEntity::getFacType, modelEntity.getName())
                .eq(CraftProcedureEntity::getCraftId, workOrderEntity.getCraftId());
        List<CraftProcedureEntity> craftProcedureEntityList = craftProcedureService.list(queryWrapper);
        for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntityList) {
            //根据工序检验项的名称(老化时长)，查询对应的工序检验项
            ProcedureInspectionEntity procedureInspectionEntity = procedureInspectionService.getProcedureInspectionByName(name);
            if (procedureInspectionEntity != null) {
                LambdaQueryWrapper<ProcedureInspectionConfigEntity> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(ProcedureInspectionConfigEntity::getCraftId, workOrderEntity.getCraftId())
                        .eq(ProcedureInspectionConfigEntity::getCraftProcedureId, craftProcedureEntity.getId())
                        .eq(ProcedureInspectionConfigEntity::getProcedureInspectionId, procedureInspectionEntity.getId());
                ProcedureInspectionConfigEntity procedureInspectionConfigEntity = this.getOne(wrapper);
                //判断数据类型是否是数值类型，若不是，标准值为null
                if (procedureInspectionConfigEntity != null) {
                    if (procedureInspectionEntity.getDataType().equals(DataTypeEnum.NUMERICAL_TYPE.getFieldEname())) {
                        if (StringUtils.isNotBlank(procedureInspectionConfigEntity.getStandardValue())) {
                            standardValue = Double.parseDouble(procedureInspectionConfigEntity.getStandardValue());
                            break;
                        }
                    }
                }
            }
        }
        return standardValue;
    }

    @Override
    public List<ProcedureInspectionConfigEntity> getProcedureInspectionConfigEntities(Integer craftProcedureId) {
        LambdaQueryWrapper<ProcedureInspectionConfigEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureInspectionConfigEntity::getCraftProcedureId, craftProcedureId);
        List<ProcedureInspectionConfigEntity> list = this.list(wrapper);
        showName(list);
        return list;
    }

    @Override
    public List<InspectCompareDTO> getTypeList(String dataType) {
        List<InspectCompareDTO> list = Arrays.stream(InspectComparatorEnum.values())
                .map(inspectComparatorEnum -> InspectCompareDTO.builder()
                        .code(inspectComparatorEnum.getCode())
                        .name(inspectComparatorEnum.getName())
                        .type(inspectComparatorEnum.getTypeName())
                        .build()).collect(Collectors.toList());
        return list.stream().filter(o -> o.getType().equals(dataType)).collect(Collectors.toList());
    }

    @Override
    public List<CompatorStateEnumDTO> getBooleanList() {
        return Arrays.stream(ProcedureInspectBooleanEnum.values())
                .map(procedureInspectBooleanEnum -> CompatorStateEnumDTO.builder()
                        .code(procedureInspectBooleanEnum.getFieldEname())
                        .name(procedureInspectBooleanEnum.getFieldName())
                        .build()).collect(Collectors.toList());
    }


    @Override
    public void removeByCraftId(Integer craftId) {
        LambdaQueryWrapper<ProcedureInspectionConfigEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureInspectionConfigEntity::getCraftId, craftId);
        this.remove(wrapper);
    }

    @Override
    public ProcedureInspectionConfigEntity getProcedureInspectionConfigDetail(Integer id) {
        ProcedureInspectionConfigEntity procedureInspectionConfigEntity = this.getById(id);
        if(procedureInspectionConfigEntity != null) {
            showName(Collections.singletonList(procedureInspectionConfigEntity));
        }
        return procedureInspectionConfigEntity;
    }


    private void showName(List<ProcedureInspectionConfigEntity> configEntities) {
        if (CollectionUtils.isEmpty(configEntities)) {
            return;
        }
        // 收集需要查询的ID
        Set<Integer> inspectionIds = new HashSet<>();
        Set<Integer> defectIds = new HashSet<>();
        Set<Integer> configIds = new HashSet<>();
        for (ProcedureInspectionConfigEntity config : configEntities) {
            if (config != null && config.getProcedureInspectionId() != null) {
                inspectionIds.add(config.getProcedureInspectionId());
                configIds.add(config.getId());
            }
            if (config != null && config.getDefectId() != null) {
                defectIds.add(config.getDefectId());
            }
        }

        // 批量查询相关数据
        Map<Integer, ProcedureInspectionEntity> inspectionMap = new HashMap<>();
        if (!inspectionIds.isEmpty()) {
            List<ProcedureInspectionEntity> inspections = procedureInspectionService.listByIds(inspectionIds);
            inspectionMap = inspections.stream()
                    .collect(Collectors.toMap(ProcedureInspectionEntity::getId, Function.identity()));
        }
        Map<Integer, DefectDefineEntity> defectMap = new HashMap<>();
        if (!defectIds.isEmpty()) {
            List<DefectDefineEntity> defects = defectDefineMapper.selectBatchIds(defectIds);
            defectMap = defects.stream()
                    .collect(Collectors.toMap(DefectDefineEntity::getDefectId, Function.identity()));
        }

        Map<Integer, List<ProcedureInspectionConfigDefectEntity>> configDefectMap = new HashMap<>();
        if (!configIds.isEmpty()) {
            List<ProcedureInspectionConfigDefectEntity> defects = procedureInspectionConfigDefectService.lambdaQuery()
                    .in(ProcedureInspectionConfigDefectEntity::getInspectionConfigId, configIds)
                    .list();
            configDefectMap = defects.stream()
                    .collect(Collectors.groupingBy(ProcedureInspectionConfigDefectEntity::getInspectionConfigId));
        }
        List<TypeEnumDTO> types = baseTypeService.getTypeList(DictTypeEnum.PROCEDURE_INSPECTION_ITEM_TYPE.getType(), null);
        Map<String, String> typeCodeNameMap = types.stream().filter(e -> StringUtils.isNotBlank(e.getName()) && StringUtils.isNotBlank(e.getCode()))
                .collect(Collectors.toMap(TypeEnumDTO::getCode, TypeEnumDTO::getName, (v1, v2) -> v1));
        List<TypeEnumDTO> groupList = baseTypeService.getTypeList(DictTypeEnum.PROCEDURE_INSPECTION_GROUP.getType(), null);
        Map<String, String> groupNameMap = groupList.stream().filter(e -> StringUtils.isNotBlank(e.getName()) && StringUtils.isNotBlank(e.getCode()))
                .collect(Collectors.toMap(TypeEnumDTO::getCode, TypeEnumDTO::getName, (v1, v2) -> v1));

        // 批量处理设置属性
        for (ProcedureInspectionConfigEntity config : configEntities) {
            if (config != null) {
                if (config.getProcedureInspectionId() != null) {
                    ProcedureInspectionEntity inspection = inspectionMap.get(config.getProcedureInspectionId());
                    if (inspection != null) {
                        config.setInspectionCode(inspection.getInspectionCode());
                        config.setInspectionName(inspection.getInspectionName());
                        config.setInspectionStandard(inspection.getInspectionStandard());
                        config.setInspectionInstrument(inspection.getInspectionInstrument());
                    }

                    if (config.getDefectId() != null) {
                        DefectDefineEntity defect = defectMap.get(config.getDefectId());
                        if (defect != null) {
                            config.setDefectName(defect.getDefectName());
                        }
                    }
                    List<ProcedureInspectionConfigDefectEntity> defectEntities = configDefectMap.get(config.getId());
                    config.setDefectEntities(defectEntities != null ? defectEntities : Collections.emptyList());
                }
                config.setComparatorName(InspectComparatorEnum.getNameByCode(config.getComparator()));
                // 检验项目组名称
                config.setGroupName(groupNameMap.get(config.getGroupCode()));

                if (StringUtils.isNotBlank(config.getInspectType())) {
                    String[] inspectTypeCodes = config.getInspectType().split(Constant.SEP);
                    String inspectTypeNames = Arrays.stream(inspectTypeCodes).map(typeCodeNameMap::get).collect(Collectors.joining(Constant.SEP));
                    config.setInspectTypeName(inspectTypeNames);
                }
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addByProcedureDefaultConfig(CraftProcedureDefaultConfigDTO dto) {
        Integer craftProcedureId = dto.getCraftProcedureId();
        Integer procedureId = dto.getProcedureId();
        Integer craftId = dto.getCraftId();
        String createBy = dto.getCreateBy();
        ProcedureEntity procedureEntity = procedureService.getById(procedureId);
        if (procedureEntity == null) {
            return;
        }
        // 删除旧配置
        this.lambdaUpdate().eq(ProcedureInspectionConfigEntity::getCraftProcedureId, craftProcedureId).remove();
        procedureInspectionConfigDefectService.lambdaUpdate().eq(ProcedureInspectionConfigDefectEntity::getCraftProcedureId, craftProcedureId).remove();
        // 查询工序定义的配置
        procedureService.getInspectionConfigList(procedureEntity);
        List<ProcedureInspectionConfigEntity> configEntities = JacksonUtil.convertArray(procedureEntity.getInspectionConfigEntities(), ProcedureInspectionConfigEntity.class);
        if (CollectionUtils.isEmpty(configEntities)) {
            return;
        }
        Date now = new Date();
        configEntities.forEach(o -> {
            o.setId(null);
            o.setCraftId(craftId);
            o.setCraftProcedureId(craftProcedureId);
            o.setCreateBy(createBy);
            o.setCreateTime(now);
            o.setUpdateBy(createBy);
            o.setUpdateTime(now);
        });
        // 新增配置
        this.saveBatch(configEntities);
        // 更新工序检验不良
        procedureInspectionConfigDefectService.updateDefectEntities(configEntities);
    }

    @Override
    public Page<ProcedureInspectionConfigEntity> getList(ProcedureInspectionConfigSelectDTO selectDTO) {
        LambdaQueryWrapper<ProcedureInspectionConfigEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureInspectionConfigEntity::getCraftProcedureId, selectDTO.getCraftProcedureId())
                .like(StringUtils.isNotBlank(selectDTO.getInspectType()), ProcedureInspectionConfigEntity::getInspectType, selectDTO.getInspectType())
                .in(!CollectionUtils.isEmpty(selectDTO.getProcedureInspectionIds()), ProcedureInspectionConfigEntity::getProcedureInspectionId, selectDTO.getProcedureInspectionIds())
        ;
        if (StringUtils.isNotBlank(selectDTO.getProcedureInspectionCode()) || StringUtils.isNotBlank(selectDTO.getProcedureInspectionName())) {
            List<Integer> procedureInspectIds = procedureInspectionService.lambdaQuery()
                    .like(StringUtils.isNotBlank(selectDTO.getProcedureInspectionCode()), ProcedureInspectionEntity::getInspectionCode, selectDTO.getProcedureInspectionCode())
                    .like(StringUtils.isNotBlank(selectDTO.getProcedureInspectionName()), ProcedureInspectionEntity::getInspectionName, selectDTO.getProcedureInspectionName())
                    .list().stream()
                    .map(ProcedureInspectionEntity::getId)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(procedureInspectIds)) {
                return new Page<>();
            }
            wrapper.in(ProcedureInspectionConfigEntity::getProcedureInspectionId, procedureInspectIds);
        }
        return this.page(selectDTO.sortPage(), wrapper);
    }

}
