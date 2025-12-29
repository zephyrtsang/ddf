package com.yelink.dfs.service.impl.maintain;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.defect.FaultTypeEnum;
import com.yelink.dfs.constant.maintain.MaintainRelatedTypeEnum;
import com.yelink.dfs.constant.maintain.MaintainSchemeStatusEnum;
import com.yelink.dfs.constant.maintain.MaintainSchemeTypeEnum;
import com.yelink.dfs.constant.scheme.SchemeTypeEnum;
import com.yelink.dfs.entity.defect.MaintainFaultTypeDefineEntity;
import com.yelink.dfs.entity.defect.MaintainSchemeFaultEntity;
import com.yelink.dfs.entity.defect.dto.FacDTO;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.defect.vo.SchemeDefectTypeSortElementVO;
import com.yelink.dfs.entity.defect.vo.SchemeDefectTypeSortVO;
import com.yelink.dfs.entity.maintain.MaintainDefineEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeDetailEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeFacilitiesEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeFaultFacilitiesEntity;
import com.yelink.dfs.entity.maintain.dto.MaintainSchemePadDTO;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.product.ProcedureMaintainSchemeEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.maintain.MaintainSchemeMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.defect.MaintainFaultTypeDefineService;
import com.yelink.dfs.service.defect.MaintainSchemeFaultService;
import com.yelink.dfs.service.defect.SchemeDefectTypeSortService;
import com.yelink.dfs.service.maintain.MaintainDefineService;
import com.yelink.dfs.service.maintain.MaintainSchemeDetailService;
import com.yelink.dfs.service.maintain.MaintainSchemeFacilitiesService;
import com.yelink.dfs.service.maintain.MaintainSchemeFaultFacilitiesService;
import com.yelink.dfs.service.maintain.MaintainSchemeService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.product.ProcedureMaintainSchemeService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:35
 */
@Service
public class MaintainSchemeServiceImpl extends ServiceImpl<MaintainSchemeMapper, MaintainSchemeEntity> implements MaintainSchemeService {

    @Resource
    private SysUserService userService;
    @Resource
    private FacilitiesService facilitiesService;
    @Resource
    private MaintainDefineService defineService;
    @Resource
    private MaintainSchemeDetailService detailService;
    @Resource
    private MaintainSchemeFacilitiesService schemeFacilitiesService;
    @Resource
    private MaintainSchemeFaultFacilitiesService faultFacilitiesService;
    @Resource
    private BaseTypeService baseTypeService;
    @Resource
    private MaintainSchemeFaultService maintainSchemeFaultService;
    @Resource
    private MaintainFaultTypeDefineService maintainFaultTypeDefineService;
    @Resource
    private MessagePushToKafkaService kafkaService;
    @Resource
    private ProcedureMaintainSchemeService procedureMaintainSchemeService;
    @Resource
    private SchemeDefectTypeSortService schemeDefectTypeSortService;

    @Override
    public Page<MaintainSchemeEntity> getList(String schemeName, String schemeType, Integer status, Integer current, Integer size) {
        LambdaQueryWrapper<MaintainSchemeEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(schemeName)) {
            wrapper.like(MaintainSchemeEntity::getSchemeName, schemeName);
        }
        if (StringUtils.isNotBlank(schemeType)) {
            wrapper.eq(MaintainSchemeEntity::getSchemeType, schemeType);
        }
        if (status != null) {
            wrapper.eq(MaintainSchemeEntity::getStatus, status);
        }
        Page<MaintainSchemeEntity> page = new Page<>();
        if (current == null || size == null) {
            List<MaintainSchemeEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), wrapper);
        }
        List<MaintainSchemeEntity> records = page.getRecords();
        setNameByList(records);
        return page;
    }

    private void setNameByList(List<MaintainSchemeEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        String[] userNames = Stream.concat(list.stream().map(MaintainSchemeEntity::getCreateBy),
                list.stream().map(MaintainSchemeEntity::getCreateBy)).filter(StringUtils::isNotBlank)
                .distinct().toArray(String[]::new);
        List<SysUserEntity> userEntities = userService.selectByUsernames(userNames);
        Map<String, String> map = userEntities.stream()
                .collect(Collectors.toMap(o -> o.getUsername().toLowerCase(), SysUserEntity::getNickname));
        list.forEach(o -> {
            o.setCreateByName(map.get(o.getCreateBy()));
            o.setUpdateByName(map.get(o.getUpdateBy()));
            o.setStatusName(MaintainSchemeStatusEnum.getNameByCode(o.getStatus()));
            o.setSchemeTypeName(MaintainSchemeTypeEnum.getNameByCode(o.getSchemeType()));
            o.setTypeName(MaintainRelatedTypeEnum.getNameByCode(o.getType()));
            String faultType = o.getFaultType();
            if (StringUtils.isNotBlank(faultType)) {
                String collect = Arrays.stream(faultType.split(","))
                        .map(FaultTypeEnum::getNameByCode).collect(Collectors.joining(","));
                o.setFaultTypeName(collect);
            }
        });
    }

    /**
     * 设置前台返回信息
     *
     * @param entity
     */
    private void setNameByEntity(MaintainSchemeEntity entity) {
        entity.setStatusName(MaintainSchemeStatusEnum.getNameByCode(entity.getStatus()));
        entity.setSchemeTypeName(MaintainSchemeTypeEnum.getNameByCode(entity.getSchemeType()));
        entity.setTypeName(MaintainRelatedTypeEnum.getNameByCode(entity.getType()));
        String faultType = entity.getFaultType();
        if (StringUtils.isNotBlank(faultType)) {
            String[] strings = faultType.split(",");
            ArrayList<String> list = new ArrayList<>();
            // V1.13.1 故障类型可配置
            for (String code : strings) {
                QueryWrapper<MaintainFaultTypeDefineEntity> queryWrapper = new QueryWrapper<>();
                queryWrapper.lambda().eq(MaintainFaultTypeDefineEntity::getMaintainFaultCode, code);
                MaintainFaultTypeDefineEntity maintainFaultTypeDefineEntity = maintainFaultTypeDefineService.getOne(queryWrapper);
                list.add(maintainFaultTypeDefineEntity.getMaintainFaultName());
            }
            entity.setFaultTypeName(String.join(",", list));
        }
        String createBy = entity.getCreateBy();
        String updateBy = entity.getUpdateBy();
        String nickname = userService.getNicknameByUsername(createBy);
        entity.setCreateByName(nickname);
        if (StringUtils.isBlank(updateBy)) {
            return;
        }
        if (updateBy.equals(createBy)) {
            entity.setUpdateByName(nickname);
        } else {
            entity.setUpdateByName(userService.getNicknameByUsername(updateBy));
        }
    }

    @Override
    public MaintainSchemeEntity getSchemeDetail(Integer schemeId) {
        MaintainSchemeEntity entity = this.getById(schemeId);
        if (entity != null) {
            LambdaQueryWrapper<MaintainSchemeDetailEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MaintainSchemeDetailEntity::getSchemeId, schemeId);
            List<MaintainSchemeDetailEntity> list = detailService.list(wrapper);
            // 该方案下的所包含的维修类型
            Set<String> maintainTpeSet = Collections.emptySet();
            if (!CollectionUtils.isEmpty(list)) {
                Map<Integer, String> map = list.stream().collect(HashMap::new, (m, item) -> m.put(item.getMaintainId(), item.getRemark()), HashMap::putAll);
                List<MaintainDefineEntity> defineEntities = defineService.listByIds(map.keySet());
                for (MaintainDefineEntity defineEntity : defineEntities) {
                    defineEntity.setMaintainRemark(map.get(defineEntity.getMaintainId()));
                    defineEntity.setMaintainTypeName(baseTypeService.getMaintainTypeNameByCode(defineEntity.getMaintainType()));
                }
                entity.setDefineEntities(defineEntities);
                maintainTpeSet = defineEntities.stream().map(MaintainDefineEntity::getMaintainType).collect(Collectors.toSet());
            }
            LambdaQueryWrapper<MaintainSchemeFaultFacilitiesEntity> schemeFacWrapper = new LambdaQueryWrapper<>();
            schemeFacWrapper.eq(MaintainSchemeFaultFacilitiesEntity::getSchemeId, schemeId);
            List<MaintainSchemeFaultFacilitiesEntity> facList = faultFacilitiesService.list(schemeFacWrapper);
            if (!CollectionUtils.isEmpty(facList)) {
                List<Integer> fids = facList.stream().map(MaintainSchemeFaultFacilitiesEntity::getFaultFid).collect(Collectors.toList());
                List<FacilitiesEntity> facilitiesEntities = facilitiesService.listByIds(fids);
                List<FacDTO> dtos = new ArrayList<>(facilitiesEntities.size());
                for (FacilitiesEntity facilitiesEntity : facilitiesEntities) {
                    dtos.add(FacDTO.builder().fid(facilitiesEntity.getFid()).fname(facilitiesEntity.getFname()).build());
                }
                entity.setFacDTOS(dtos);
            }
            // 查故障类型列表：faultTypes
            List<MaintainSchemeFaultEntity> schemeFaultEntities = maintainSchemeFaultService.list(
                    Wrappers.lambdaQuery(MaintainSchemeFaultEntity.class).eq(MaintainSchemeFaultEntity::getMaintainSchemeId, schemeId)
            );
            if (!CollectionUtils.isEmpty(schemeFaultEntities)) {
                List<MaintainFaultTypeDefineEntity> faultDefineEntities = maintainFaultTypeDefineService.list(
                        Wrappers.lambdaQuery(MaintainFaultTypeDefineEntity.class).in(MaintainFaultTypeDefineEntity::getId,
                                schemeFaultEntities.stream().map(MaintainSchemeFaultEntity::getMaintainFaultTypeId).collect(Collectors.toList()))
                );
                entity.setFaultTypes(
                        faultDefineEntities.stream().map(e -> TypeEnumDTO.builder().code(e.getMaintainFaultCode()).name(e.getMaintainFaultName()).build()).collect(Collectors.toList())
                );
            }
            // 其他中文名
            setNameByEntity(entity);
            entity.setSortList(schemeDefectTypeSortService.getDefectTypeSortList(schemeId, SchemeTypeEnum.MAINTAIN.getTypeCode(), maintainTpeSet));
        }
        return entity;
    }

    /**
     * V1.13.1 质检返工方案新增故障类型，改为故障类型可配置，不在使用枚举
     *
     * @param entity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addScheme(MaintainSchemeEntity entity) {
        Long count = this.lambdaQuery().eq(MaintainSchemeEntity::getSchemeName, entity.getSchemeName()).count();
        if (count > 0) {
            throw new ResponseException("维修方案名称重复");
        }
        entity.setStatus(MaintainSchemeStatusEnum.CREATE.getCode());
        List<TypeEnumDTO> faultTypes = entity.getFaultTypes();
        if (!CollectionUtils.isEmpty(faultTypes)) {
            String join = faultTypes.stream().map(TypeEnumDTO::getCode).collect(Collectors.joining(","));
            entity.setFaultType(join);
        }
        this.save(entity);
        // 插入质检返工方案和故障类型关联
        maintainSchemeFaultService.saveSchemeFault(entity);
        saveDetail(entity);
        // 保存顺序
        schemeDefectTypeSortService.edit(
                SchemeDefectTypeSortVO.builder()
                        .schemeId(entity.getSchemeId())
                        .schemeType(SchemeTypeEnum.MAINTAIN.getTypeCode())
                        .add(true)
                        .list(entity.getSortList())
                        .build()
        );
        kafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MAINTAIN_SCHEME_ADD_MESSAGE);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateScheme(MaintainSchemeEntity entity) {
        List<TypeEnumDTO> faultTypes = entity.getFaultTypes();
        if (!CollectionUtils.isEmpty(faultTypes)) {
            String join = faultTypes.stream().map(TypeEnumDTO::getCode).collect(Collectors.joining(","));
            entity.setFaultType(join);
        }
        LambdaUpdateWrapper<MaintainSchemeEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(MaintainSchemeEntity::getSchemeId, entity.getSchemeId())
                .set(MaintainSchemeEntity::getSchemeName, entity.getSchemeName())
                .set(MaintainSchemeEntity::getSchemeType, entity.getSchemeType())
                .set(MaintainSchemeEntity::getType, entity.getType())
                .set(MaintainSchemeEntity::getFaultType, entity.getFaultType())
                .set(MaintainSchemeEntity::getRemark, entity.getRemark())
                .set(MaintainSchemeEntity::getStatus, entity.getStatus())
                .set(MaintainSchemeEntity::getUpdateBy, entity.getUpdateBy())
                .set(MaintainSchemeEntity::getUpdateTime, entity.getUpdateTime());
        this.update(updateWrapper);
        LambdaQueryWrapper<MaintainSchemeDetailEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaintainSchemeDetailEntity::getSchemeId, entity.getSchemeId());
        detailService.remove(wrapper);
        LambdaQueryWrapper<MaintainSchemeFaultFacilitiesEntity> facWrapper = new LambdaQueryWrapper<>();
        facWrapper.eq(MaintainSchemeFaultFacilitiesEntity::getSchemeId, entity.getSchemeId());
        faultFacilitiesService.remove(facWrapper);
        saveDetail(entity);
        // 修改质检检测方案和故障关联
        maintainSchemeFaultService.deleteBySchemeFault(entity.getSchemeId());
        maintainSchemeFaultService.saveSchemeFault(entity);
        // 保存顺序
        schemeDefectTypeSortService.edit(
                SchemeDefectTypeSortVO.builder()
                        .schemeId(entity.getSchemeId())
                        .schemeType(SchemeTypeEnum.MAINTAIN.getTypeCode())
                        .add(false)
                        .list(entity.getSortList())
                        .build()
        );
        kafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MAINTAIN_SCHEME_UPDATE_MESSAGE);
    }

    private void saveDetail(MaintainSchemeEntity entity) {
        List<MaintainDefineEntity> defineEntities = entity.getDefineEntities();
        if (!CollectionUtils.isEmpty(defineEntities)) {
            List<MaintainSchemeDetailEntity> list = new ArrayList<>(defineEntities.size());
            for (MaintainDefineEntity defineEntity : defineEntities) {
                list.add(MaintainSchemeDetailEntity.builder()
                        .schemeId(entity.getSchemeId())
                        .remark(defineEntity.getMaintainRemark())
                        .maintainId(defineEntity.getMaintainId())
                        .build());
            }
            detailService.saveBatch(list);
        }
        List<FacDTO> facDtos = entity.getFacDTOS();
        if (!CollectionUtils.isEmpty(facDtos)) {
            List<MaintainSchemeFaultFacilitiesEntity> dtos = new ArrayList<>(defineEntities.size());
            for (FacDTO facDTO : facDtos) {
                dtos.add(MaintainSchemeFaultFacilitiesEntity.builder()
                        .schemeId(entity.getSchemeId())
                        .faultFid(facDTO.getFid()).build());
            }
            faultFacilitiesService.saveBatch(dtos);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeSchemeById(Integer schemeId) {
        MaintainSchemeEntity entity = this.getById(schemeId);
        if (entity == null) {
            return;
        }
        Long facRelatedCount = schemeFacilitiesService.lambdaQuery().eq(MaintainSchemeFacilitiesEntity::getSchemeId, schemeId).count();
        if (facRelatedCount > 0) {
            throw new ResponseException(RespCodeEnum.EXIST_RELATED_FAC);
        }
        Long procedureRelatedCount = procedureMaintainSchemeService.lambdaQuery().eq(ProcedureMaintainSchemeEntity::getMaintainId, schemeId).count();
        if (procedureRelatedCount > 0) {
            throw new ResponseException(RespCodeEnum.EXIST_RELATED_CRAFT_PROCEDURE);
        }

        this.removeById(schemeId);
        LambdaQueryWrapper<MaintainSchemeDetailEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaintainSchemeDetailEntity::getSchemeId, schemeId);
        detailService.remove(wrapper);
        LambdaQueryWrapper<MaintainSchemeFaultFacilitiesEntity> facWrapper = new LambdaQueryWrapper<>();
        facWrapper.eq(MaintainSchemeFaultFacilitiesEntity::getSchemeId, schemeId);
        faultFacilitiesService.remove(facWrapper);
        // 删除质检方案和故障类型项关联
        maintainSchemeFaultService.deleteBySchemeFault(schemeId);
        kafkaService.pushOldMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MAINTAIN_SCHEME_DELETE_MESSAGE);
        // 同时删除排序方案
        this.schemeDefectTypeSortService.removeBySchemeId(schemeId, SchemeTypeEnum.MAINTAIN.getTypeCode());
    }

    @Override
    public List<MaintainSchemeEntity> getReleasedList() {
        Page<MaintainSchemeEntity> page = getList(null, null, MaintainSchemeStatusEnum.RELEASED.getCode(), null, null);
        return page.getRecords();
    }

    @Override
    public MaintainSchemePadDTO getSchemeByFid(Integer fid, Integer craftProcedureId) {
        Integer schemeId = null;
        //如果craftProcedureId不为空则优先取工序质检方案
        ProcedureMaintainSchemeEntity procedureMaintainSchemeEntity = procedureMaintainSchemeService.getOneById(craftProcedureId);
        if (procedureMaintainSchemeEntity != null) {
            schemeId = procedureMaintainSchemeEntity.getMaintainId();
        }
        if (schemeId == null) {
            MaintainSchemeFacilitiesEntity schemeFacilitiesEntity = schemeFacilitiesService.getSchemeByFid(fid);
            if (schemeFacilitiesEntity != null) {
                schemeId = schemeFacilitiesEntity.getSchemeId();
            }
        }
        if (schemeId == null) {
            throw new ResponseException("该工位未配置维修方案");
        }
        return getSchemePadDTO(schemeId);

    }

    /**
     * 根据维修方案id获取维修工位机所需实体
     *
     * @param schemeId
     * @return
     */
    @Override
    public MaintainSchemePadDTO getSchemePadDTO(Integer schemeId) {
        MaintainSchemePadDTO build = MaintainSchemePadDTO.builder().build();
        MaintainSchemeEntity entity = getSchemeDetail(schemeId);
        if (entity == null) {
            return build;
        }
        List<MaintainDefineEntity> defineEntities = entity.getDefineEntities();
        if (CollectionUtils.isEmpty(defineEntities)) {
            return build;
        }
        String faultType = entity.getFaultType();
        // V1.13.1 故障类型可配置
        if (StringUtils.isNotBlank(faultType)) {
            String[] split = faultType.split(",");
            List<TypeEnumDTO> dtos = new ArrayList<>(split.length);
            for (String s : split) {
                QueryWrapper<MaintainFaultTypeDefineEntity> queryWrapper = new QueryWrapper<>();
                queryWrapper.lambda().eq(MaintainFaultTypeDefineEntity::getMaintainFaultCode, s);
                MaintainFaultTypeDefineEntity defineEntity = maintainFaultTypeDefineService.getOne(queryWrapper);
                dtos.add(TypeEnumDTO.builder().code(s).name(defineEntity.getMaintainFaultName()).build());
            }
            build.setFaultTypes(dtos);
        }

        build.setFacDtos(entity.getFacDTOS());
        for (MaintainDefineEntity maintainDefineEntity : defineEntities) {
            maintainDefineEntity.setSchemeId(schemeId);
        }
        Map<String, List<MaintainDefineEntity>> map = defineEntities.stream()
                .collect(Collectors.groupingBy(MaintainDefineEntity::getMaintainType));

        LinkedHashMap<String, List<MaintainDefineEntity>> linkedHashMap = new LinkedHashMap<>();
//        List<TypeEnumDTO> typeList = baseTypeService.getTypeList(MaintainTypeDictEnum.MAINTAIN_TYPE.getCode(), null);
//        for (TypeEnumDTO value : typeList) {
//            List<MaintainDefineEntity> maintainDefineEntities = map.get(value.getCode());
//            if (!CollectionUtils.isEmpty(maintainDefineEntities)) {
//                linkedHashMap.put(value.getName(), maintainDefineEntities);
//            }
//        }
        // 根据枚举排序
        List<SchemeDefectTypeSortElementVO> sortTypeList = schemeDefectTypeSortService.listBySchemeId(schemeId, SchemeTypeEnum.MAINTAIN.getTypeCode());
        sortTypeList.forEach(e -> {
            List<MaintainDefineEntity> maintainDefineEntities = map.get(e.getDefectType());
            if (!CollectionUtils.isEmpty(maintainDefineEntities)) {
                linkedHashMap.put(e.getDefectName(), maintainDefineEntities);
            }
        });
        build.setMap(linkedHashMap);
        return build;
    }

    @Override
    public ArrayList<FacDTO> getFacList() {
        LambdaQueryWrapper<FacilitiesEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(FacilitiesEntity::getFid, FacilitiesEntity::getFname);
        List<FacilitiesEntity> list = facilitiesService.list(wrapper);
        ArrayList<FacDTO> dtos = new ArrayList<>(list.size());
        if (!CollectionUtils.isEmpty(list)) {
            for (FacilitiesEntity entity : list) {
                dtos.add(FacDTO.builder().fid(entity.getFid()).fname(entity.getFname()).build());
            }
        }
        return dtos;
    }

}
