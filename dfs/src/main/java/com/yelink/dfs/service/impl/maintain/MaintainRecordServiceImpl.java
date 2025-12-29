package com.yelink.dfs.service.impl.maintain;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ReportFormConstant;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.constant.common.ModelUploadFileEnum;
import com.yelink.dfs.constant.maintain.MaintainRelatedTypeEnum;
import com.yelink.dfs.constant.maintain.MaintainSchemeTypeEnum;
import com.yelink.dfs.constant.maintain.MaintainTypeDictEnum;
import com.yelink.dfs.entity.code.MaterialReplaceEntity;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.entity.defect.MaintainFaultTypeDefineEntity;
import com.yelink.dfs.entity.defect.dto.FacDTO;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.feed.FeedRecordFileEntity;
import com.yelink.dfs.entity.feed.MaintainMaterialRecordEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordFacilitiesEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordPicEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeFacilitiesEntity;
import com.yelink.dfs.entity.maintain.dto.MaintainDefineDTO;
import com.yelink.dfs.entity.maintain.dto.MaintainGridProportionDTO;
import com.yelink.dfs.entity.maintain.dto.MaintainRecordDTO;
import com.yelink.dfs.entity.maintain.dto.MaintainRecordQueryDTO;
import com.yelink.dfs.entity.maintain.dto.MaintainStatementDTO;
import com.yelink.dfs.entity.maintain.dto.MaintainStatementPageDTO;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderCountEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.mapper.defect.DefectDefineMapper;
import com.yelink.dfs.mapper.maintain.MaintainRecordMapper;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.code.MaterialReplaceService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.ModelUploadFileService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.defect.MaintainFaultTypeDefineService;
import com.yelink.dfs.service.feed.FeedRecordFileService;
import com.yelink.dfs.service.feed.MaintainMaterialRecordService;
import com.yelink.dfs.service.maintain.MaintainRecordFacilitiesService;
import com.yelink.dfs.service.maintain.MaintainRecordPicService;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.maintain.MaintainSchemeFacilitiesService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.order.RecordWorkOrderCountService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.MyPage;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelTemplateImportUtil;
import com.yelink.inner.service.KafkaWebSocketPublisher;
import com.yelink.notice.constant.TopicEnum;
import com.yelink.notice.entity.MessageContent;
import lombok.AllArgsConstructor;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:35
 */
@Service
@AllArgsConstructor
public class MaintainRecordServiceImpl extends ServiceImpl<MaintainRecordMapper, MaintainRecordEntity> implements MaintainRecordService {

    private SysUserService userService;
    private FacilitiesService facilitiesService;
    private MaintainRecordPicService picService;
    private MaintainSchemeFacilitiesService schemeFacilitiesService;
    private MaintainRecordFacilitiesService recordFacilitiesService;
    private DictService dictService;
    private UploadService uploadService;
    private BaseTypeService baseTypeService;
    private KafkaWebSocketPublisher kafkaWebSocketPublisher;
    private RecordWorkOrderCountService workOrderCountService;
    private MaintainRecordMapper maintainRecordMapper;
    private MaintainFaultTypeDefineService maintainFaultTypeDefineService;
    private MessagePushToKafkaService messagePushToKafkaService;
    private MaintainMaterialRecordService maintainMaterialRecordService;
    private DefectDefineMapper defectDefineMapper;

    private FastDfsClientService fastDfsClientService;
    private FeedRecordFileService feedRecordFileService;
    private ModelUploadFileService modelUploadFileService;
    private SysTeamService sysTeamService;
    private final WorkOrderProcedureRelationService workOrderProcedureRelationService;
    private CraftProcedureService craftProcedureService;
    private MaterialReplaceService materialReplaceService;

    @Override
    public Page<MaintainRecordEntity> getList(MaintainRecordQueryDTO dto) {
        if (!StringUtils.isEmpty(dto.getWorkCenterId())) {
            // 处理 工作中心
            List<Integer> workCenterIdList = Optional.ofNullable(dto.getWorkCenterIdList()).orElse(new ArrayList<>());
            workCenterIdList.addAll(Arrays.stream(dto.getWorkCenterId().split(Constant.SEP)).filter(StringUtils::isNumeric).map(Integer::valueOf).collect(Collectors.toList()));
            dto.setWorkCenterIdList(workCenterIdList);
        }
        if (!StringUtils.isEmpty(dto.getProcedureIds())) {
            List<Integer> procedureIdList = Arrays.stream(dto.getProcedureIds().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            List<String> workOrderNumbers = workOrderProcedureRelationService.lambdaQuery()
                    .in(WorkOrderProcedureRelationEntity::getProcedureId, procedureIdList)
                    .list().stream().map(WorkOrderProcedureRelationEntity::getWorkOrderNumber).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(workOrderNumbers)) {
                return new Page<>();
            }
            dto.setWorkOrderNumbers(workOrderNumbers);
        }
        if (!StringUtils.isEmpty(dto.getDefectCode()) || !StringUtils.isEmpty(dto.getDefectName())) {
            LambdaQueryWrapper<DefectDefineEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.like(!StringUtils.isEmpty(dto.getDefectCode()), DefectDefineEntity::getDefectCode, dto.getDefectCode());
            wrapper.like(!StringUtils.isEmpty(dto.getDefectName()), DefectDefineEntity::getDefectName, dto.getDefectName());
            List<DefectDefineEntity> defectDefineEntityList = defectDefineMapper.selectList(wrapper);
            if (defectDefineEntityList.isEmpty()) {
                return new MyPage<>(dto.getCurrent(), dto.getSize(), 0);
            }
            dto.setDefectIds(defectDefineEntityList.stream().map(DefectDefineEntity::getDefectId).collect(Collectors.toList()));
        }
        if (StringUtils.isNotBlank(dto.getFid())) {
            dto.setFids(Arrays.stream(dto.getFid().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList()));
        }
        if (StringUtils.isNotBlank(dto.getMaintainType())) {
            dto.setMaintainTypes(Arrays.stream(dto.getMaintainType().split(Constant.SEP)).collect(Collectors.toList()));
        }
        if (StringUtils.isNotBlank(dto.getFaultFid())) {
            dto.setFaultFids(Arrays.stream(dto.getFaultFid().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList()));
        }
        if (StringUtils.isNotBlank(dto.getFaultType())) {
            dto.setFaultTypes(Arrays.stream(dto.getFaultType().split(Constant.SEP)).collect(Collectors.toList()));
        }
        if (StringUtils.isNotBlank(dto.getMaintainResultType())) {
            dto.setMaintainResultTypes(Arrays.stream(dto.getMaintainResultType().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList()));
        }
        if (StringUtils.isNotBlank(dto.getBackCraftProcedureId())) {
            dto.setBackCraftProcedureIds(Arrays.stream(dto.getBackCraftProcedureId().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList()));
        }
        //问题物料筛选
        Set<Integer> codeRecordIds = new HashSet<>();
        if (StringUtils.isNotBlank(dto.getReplaceMaterial())) {
            List<MaterialReplaceEntity> materialReplaceEntityList = materialReplaceService.lambdaQuery()
                    .like(MaterialReplaceEntity::getMaterialCode, dto.getReplaceMaterial())
                    .list();
            if (CollectionUtils.isEmpty(materialReplaceEntityList)) {
                return new Page<>();
            }
            codeRecordIds.addAll(materialReplaceEntityList.stream().map(MaterialReplaceEntity::getCodeRecordId).collect(Collectors.toSet()));
        }
        if (StringUtils.isNotBlank(dto.getReplaceMaterialName())) {
            List<MaterialReplaceEntity> materialReplaceEntityList = materialReplaceService.lambdaQuery()
                    .like(MaterialReplaceEntity::getMaterialName, dto.getReplaceMaterialName())
                    .list();
            if (CollectionUtils.isEmpty(materialReplaceEntityList)) {
                return new Page<>();
            }
            codeRecordIds.addAll(materialReplaceEntityList.stream().map(MaterialReplaceEntity::getCodeRecordId).collect(Collectors.toSet()));
        }
        dto.setCodeRecordIds(codeRecordIds);

        Page<MaintainRecordEntity> pageData = maintainRecordMapper.getRecordLists(dto, dto.limitPage(MaintainRecordEntity.class));
        List<MaintainRecordEntity> records = pageData.getRecords();
        setNameByList(records);
        setDefineByList(records);
        return pageData;
    }

    private void setDefineByList(List<MaintainRecordEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        List<Integer> defectIds = records.stream().map(MaintainRecordEntity::getDefectId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, DefectDefineEntity> defectIdEntityMap = CollectionUtils.isEmpty(defectIds) ? new HashMap<>() : defectDefineMapper.selectBatchIds(defectIds).stream().collect(Collectors.toMap(DefectDefineEntity::getDefectId, v -> v));

        for (MaintainRecordEntity item : records) {
            if (ObjectUtils.isEmpty(item.getDefectId()) || defectIdEntityMap.get(item.getDefectId()) == null) {
                continue;
            }
            DefectDefineEntity defectDefineEntity = defectIdEntityMap.get(item.getDefectId());
            item.setDefectCode(defectDefineEntity.getDefectCode());
            item.setDefectName(defectDefineEntity.getDefectName());
        }
    }

    @Override
    public MaintainRecordEntity getDetail(Integer recordId) {
        MaintainRecordEntity entity = this.getById(recordId);
        if (entity != null) {
            setNameByEntity(entity);
        }
        return entity;
    }

    @Override
    public ArrayList<FacDTO> getFacilities() {
        List<MaintainSchemeFacilitiesEntity> list = schemeFacilitiesService.list();
        ArrayList<FacDTO> dtos = new ArrayList<>();
        if (CollectionUtils.isEmpty(list)) {
            return dtos;
        }
        List<Integer> collect = list.stream().map(MaintainSchemeFacilitiesEntity::getFid).distinct().collect(Collectors.toList());
        List<FacilitiesEntity> facilitiesEntities = facilitiesService.listByIds(collect);
        for (FacilitiesEntity facilitiesEntity : facilitiesEntities) {
            dtos.add(FacDTO.builder().fid(facilitiesEntity.getFid()).fname(facilitiesEntity.getFname()).build());
        }
        return dtos;
    }

    @Override
    public List<FacDTO> getFaultFacilities() {
        List<MaintainRecordFacilitiesEntity> list = recordFacilitiesService.list();
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        List<Integer> fids = list.stream().map(MaintainRecordFacilitiesEntity::getFid).distinct().collect(Collectors.toList());
        List<FacilitiesEntity> facilitiesEntities = facilitiesService.listByIds(fids);
        return facilitiesEntities.stream().map(e -> FacDTO.builder().fid(e.getFid()).fname(e.getFname()).build()).collect(Collectors.toList());
    }

    @Override
    public void saveRecord(MaintainRecordDTO dto, String username) {
        List<MaintainDefineDTO> defines = dto.getDefines();
        if (CollectionUtils.isEmpty(defines)) {
            defines.add(MaintainDefineDTO.builder()
                            .types(new ArrayList<>())
                    .build());
        }
        //List<MaintainDefineDTO> dtos = defines.stream().filter(o -> CollectionUtils.isEmpty(o.getTypes())).collect(Collectors.toList());
        //if (!CollectionUtils.isEmpty(dtos)) {
        //    throw new ResponseException(RespCodeEnum.FAULT_TYPE_IS_BLANK);
        //}
        // 数量
        Integer quantity = dto.getQuantity();
        if (quantity == null || quantity < 1) {
            throw new ResponseException("数量请输入正数");
        }

        // 基础信息
        Integer fid = dto.getFid();
        FacilitiesEntity entity = facilitiesService.getById(fid);
        String fname = (entity == null ? null : entity.getFname());
        Date date = new Date();
        String barCode = dto.getBarCode();

        //若条码为空，条码就是流水号
        String serialNumber = "M" + System.currentTimeMillis();
        if (StringUtils.isBlank(barCode)) {
            barCode = serialNumber;
        }
        List<MaintainRecordEntity> list = new ArrayList<>(defines.size() * quantity);
        CraftProcedureEntity craftProcedureEntity = null;
        if (dto.getBackCraftProcedureId() != null) {
            craftProcedureEntity = craftProcedureService.getById(dto.getBackCraftProcedureId());
        }
        for (int i = 0; i < quantity; i++) {
            for (MaintainDefineDTO define : defines) {
                MaintainRecordEntity maintainRecordEntity = MaintainRecordEntity.builder()
                        .serialNumber(serialNumber)
                        .barCode(barCode)
                        .workOrder(dto.getWorkOrder())
                        .fid(fid)
                        .fname(fname)
                        .teamId(dto.getTeamId())
                        .schemeId(define.getSchemeId())
                        .maintainId(define.getMaintainId())
                        .defectId(define.getDefectId())
                        .maintainName(define.getMaintainName())
                        .maintainType(define.getMaintainType())
                        .faultType(String.join(",", define.getTypes()))
                        .remark(define.getRemark())
                        .faultFids(define.getFids())
                        .picUrls(define.getUrls())
                        .maintainResultType(dto.getMaintianType())
                        .backCraftProcedureId(dto.getBackCraftProcedureId())
                        .backProcedureId(craftProcedureEntity == null ? null : craftProcedureEntity.getProcedureId())
                        .createBy(username)
                        .createTime(date)
                        .codeRecordId(dto.getCodeRecordId())
                        .build();
                this.save(maintainRecordEntity);
                //添加质检材料说明记录
                if (!CollectionUtils.isEmpty(define.getMaintainMaterialRecordList())) {
                    for (MaintainMaterialRecordEntity maintainMaterialRecordEntity : define.getMaintainMaterialRecordList()) {
                        if (StringUtils.isNotBlank(maintainMaterialRecordEntity.getDescription())) {
                            maintainMaterialRecordEntity.setId(null);
                            maintainMaterialRecordEntity.setMaintainRecordId(maintainRecordEntity.getRecordId());
                            maintainMaterialRecordEntity.setDescriptionBy(username);
                            maintainMaterialRecordEntity.setDescriptionTime(new Date());
                            maintainMaterialRecordService.save(maintainMaterialRecordEntity);
                            //上料记录文件
                            if (!CollectionUtils.isEmpty(maintainMaterialRecordEntity.getFeedRecordFileEntityList())) {
                                for (FeedRecordFileEntity feedRecordFileEntity : maintainMaterialRecordEntity.getFeedRecordFileEntityList()) {
                                    feedRecordFileEntity.setRecordId(maintainMaterialRecordEntity.getId());
                                    feedRecordFileEntity.setCreateBy(username);
                                    feedRecordFileEntity.setCreateTime(new Date());
                                    this.addRecordFile(feedRecordFileEntity);
                                }
                            }
                        }
                        // 更新来料反馈时，推送消息
                        messagePushToKafkaService.pushNewMessage(maintainMaterialRecordEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MAINTAIN_FEED_UPDATE_MESSAGE);
                    }
                }
                list.add(maintainRecordEntity);
            }
        }

        List<MaintainRecordFacilitiesEntity> entityList = new ArrayList<>();
        List<MaintainRecordPicEntity> picEntities = new ArrayList<>();
        for (MaintainRecordEntity recordEntity : list) {
            Integer recordId = recordEntity.getRecordId();
            List<Integer> faultFids = recordEntity.getFaultFids();
            if (!CollectionUtils.isEmpty(faultFids)) {
                for (Integer faultFid : faultFids) {
                    entityList.add(MaintainRecordFacilitiesEntity.builder().recordId(recordId).fid(faultFid).build());
                }
            }
            List<String> urls = recordEntity.getPicUrls();
            if (!CollectionUtils.isEmpty(urls)) {
                for (String picUrl : urls) {
                    picEntities.add(MaintainRecordPicEntity.builder()
                            .recordId(recordId)
                            .serialNumber(serialNumber)
                            .barCode(barCode)
                            .url(picUrl).build());
                }
            }
        }
        recordFacilitiesService.saveBatch(entityList);
        picService.saveBatch(picEntities);
        // 发送维修websocket消息给其他工位机
        sendWebSocketMessage(dto.getWorkOrder(), defines);
        for (MaintainRecordPicEntity picEntity : picEntities) {
            //标记上传文件
            uploadService.markUploadFile(picEntity.getUrl(), picEntity);
        }
        String workOrder = dto.getWorkOrder();
        Date recordDate = dictService.getRecordDate(date);
        //查询RecordWorkOrderCountEntity
        RecordWorkOrderCountEntity countEntity = workOrderCountService.getMaintainByWorkOrderNumber(workOrder, fid, recordDate, false);
        Integer maintainQuantity = maintainRecordMapper.getMaintainByDate(workOrder, fid, recordDate);
        if (maintainQuantity >= 1) {
            countEntity.setMaintainQuantity(countEntity.getMaintainQuantity() + quantity);
            workOrderCountService.updateById(countEntity);
        }
    }

    /**
     * 添加上料记录文件
     *
     * @param feedRecordFileEntity
     */
    private void addRecordFile(@RequestBody FeedRecordFileEntity feedRecordFileEntity) {
        feedRecordFileEntity.setId(null);
        feedRecordFileService.save(feedRecordFileEntity);
        //标记上传文件
        uploadService.markUploadFile(feedRecordFileEntity.getFileUrl(), feedRecordFileEntity);
    }

    /**
     * 发送消息到websocket
     *
     * @param defines
     */
    private void sendWebSocketMessage(String workOrder, List<MaintainDefineDTO> defines) {
        StringBuilder orderMes = new StringBuilder();
        if (StringUtils.isNotBlank(workOrder)) {
            orderMes.append(workOrder).append("工单");
        }
        for (MaintainDefineDTO dto : defines) {
            List<Integer> fids = dto.getFids();
            String faultTypeName = null;
            List<String> types = dto.getTypes().stream().filter(Objects::nonNull).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(types)) {
                for (String code : types) {
                    MaintainFaultTypeDefineEntity maintainFaultTypeDefineEntity = maintainFaultTypeDefineService.getEntityByCode(code);
                    if (maintainFaultTypeDefineEntity == null) {
                        continue;
                    }
                    faultTypeName = String.join("+", maintainFaultTypeDefineEntity.getMaintainFaultName());
                }
            }
            List<String> urls = dto.getUrls();
            if (!CollectionUtils.isEmpty(fids)) {
                for (Integer fid : fids) {
                    // 工单编号工单+维修类型+维修项目+问题类别+备注说明
                    String message = String.format("维修反馈：%s+%s+%s+%s+%s", orderMes, baseTypeService.getMaintainTypeNameByCode(dto.getMaintainType()), dto.getMaintainName(), faultTypeName, dto.getRemark());
                    Map<String, Object> map = new HashMap<>(2);
                    //新增图片信息
                    map.put("message", message);
                    map.put("urls", urls);
                    kafkaWebSocketPublisher.sendMessage(TopicEnum.WORK_STATION_TOPIC.getTopic().replace("+", String.valueOf(fid)), MessageContent.builder()
                            .time(new Date())
                            .message(message)
                            .build());
                }
            }
        }

    }

    @Override
    public void setNameByList(List<MaintainRecordEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Set<String> usernames = list.stream().map(MaintainRecordEntity::getCreateBy).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        usernames.addAll(list.stream().map(MaintainRecordEntity::getUpdateBy).filter(StringUtils::isNotBlank).collect(Collectors.toSet()));
        Map<String, String> map = userService.getUserNameNickMap(new ArrayList<>(usernames));

        List<Integer> recordIds = list.stream().map(MaintainRecordEntity::getRecordId).collect(Collectors.toList());
        List<MaintainRecordFacilitiesEntity> entities = recordFacilitiesService.lambdaQuery()
                .in(MaintainRecordFacilitiesEntity::getRecordId, recordIds)
                .list();
        Set<Integer> fidSet = entities.stream().map(MaintainRecordFacilitiesEntity::getFid).filter(Objects::nonNull).collect(Collectors.toSet());
        List<FacilitiesEntity> facilitiesEntities = CollectionUtils.isEmpty(fidSet) ? new ArrayList<>() : facilitiesService.listByIds(fidSet);
        Map<Integer, String> facMap = facilitiesEntities.stream().collect(toMap(FacilitiesEntity::getFid, FacilitiesEntity::getFname));
        Map<Integer, List<Integer>> listMap = entities.stream().collect(Collectors.groupingBy(MaintainRecordFacilitiesEntity::getRecordId,
                Collectors.mapping(MaintainRecordFacilitiesEntity::getFid, Collectors.toList())));

        //班组
        Set<Integer> teamSet = list.stream().map(MaintainRecordEntity::getTeamId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<SysTeamEntity> teamEntities = CollectionUtils.isEmpty(teamSet) ? new ArrayList<>() : sysTeamService.listByIds(teamSet);
        Map<Integer, String> teamMap = teamEntities.stream().collect(toMap(SysTeamEntity::getId, SysTeamEntity::getTeamName));

        Map<Integer, List<MaintainRecordPicEntity>> recordIdPicsMap = picService.lambdaQuery()
                .in(MaintainRecordPicEntity::getRecordId, recordIds)
                .list()
                .stream().collect(Collectors.groupingBy(MaintainRecordPicEntity::getRecordId));

        Set<String> workOrderNumberSet = list.stream().map(MaintainRecordEntity::getWorkOrder).collect(Collectors.toSet());
        Map<String, List<WorkOrderProcedureRelationEntity>> workOrderNumberRelProceduresMap = workOrderProcedureRelationService.lambdaQuery()
                .in(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderNumberSet)
                .list().stream().collect(Collectors.groupingBy(WorkOrderProcedureRelationEntity::getWorkOrderNumber));

        List<TypeEnumDTO> typeList = baseTypeService.getTypeList(MaintainTypeDictEnum.MAINTAIN_TYPE.getCode(), null);
        Map<String, String> maintainTypeNameMap = typeList.stream().collect(toMap(TypeEnumDTO::getCode, TypeEnumDTO::getName, (v1, v2) -> v1));
        //维修指定返回工艺工序
        Set<Integer> backCraftProcedureIdList = new HashSet<>();
        for (MaintainRecordEntity maintainRecordEntity : list) {
            if (maintainRecordEntity.getBackCraftProcedureId() != null) {
                backCraftProcedureIdList.add(maintainRecordEntity.getBackCraftProcedureId());
            }
        }
        //问题物料
        List<Integer> codeRecordIds = list.stream().map(MaintainRecordEntity::getCodeRecordId).collect(Collectors.toList());
        List<MaterialReplaceEntity> materialReplaceEntityList = materialReplaceService.lambdaQuery()
                .in(MaterialReplaceEntity::getCodeRecordId, codeRecordIds)
                .list();
        Map<Integer, List<MaterialReplaceEntity>> materialReplaceMap = materialReplaceEntityList.stream()
                .collect(Collectors.groupingBy(MaterialReplaceEntity::getCodeRecordId));

        Map<Integer, CraftProcedureEntity> craftProcedureEntityMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(backCraftProcedureIdList)) {
            List<CraftProcedureEntity> craftProcedureEntityList = craftProcedureService.lambdaQuery().in(CraftProcedureEntity::getId, backCraftProcedureIdList).list();
            craftProcedureEntityMap = craftProcedureEntityList.stream().collect(Collectors.toMap(CraftProcedureEntity::getId, Function.identity()));
        }
        for (MaintainRecordEntity o : list) {
            o.setTeamName(teamMap.get(o.getTeamId()));
            o.setCreateByName(map.get(o.getCreateBy()));
            o.setUpdateByName(map.get(o.getUpdateBy()));
            o.setMaintainTypeName(maintainTypeNameMap.get(o.getMaintainType()));
            o.setMaintainResultTypeName(MaintainTypeEnum.getNameByCode(o.getMaintainResultType()));
            String faultType = o.getFaultType();
            if (StringUtils.isNotBlank(faultType)) {
                o.setFaultTypeName(maintainFaultTypeDefineService.getNameBycode(faultType));
            }
            Integer recordId = o.getRecordId();
            if (listMap.containsKey(recordId)) {
                List<Integer> fids = listMap.get(recordId);
                List<String> collect = fids.stream().map(facMap::get).filter(StringUtils::isNotBlank).collect(Collectors.toList());
                o.setFaultFnames(collect);
            }
            List<MaintainRecordPicEntity> pics = recordIdPicsMap.get(recordId);
            List<String> urls = CollectionUtils.isEmpty(pics) ? new ArrayList<>() : pics.stream().map(MaintainRecordPicEntity::getUrl).collect(Collectors.toList());
            o.setPicUrls(urls);

            List<WorkOrderProcedureRelationEntity> procedures = workOrderNumberRelProceduresMap.getOrDefault(o.getWorkOrder(), new ArrayList<>());
            o.setProcedureName(procedures.stream().map(WorkOrderProcedureRelationEntity::getProcedureName).collect(Collectors.joining(Constant.SEP)));
            //判断是否有来料反馈
            o.setIsFeedback(false);
            List<MaintainMaterialRecordEntity> maintainMaterialRecordEntityList = maintainMaterialRecordService.listByMaintainId(o.getRecordId());
            if (!CollectionUtils.isEmpty(maintainMaterialRecordEntityList)) {
                o.setIsFeedback(true);
            }
            if (o.getBackCraftProcedureId() != null && craftProcedureEntityMap.get(o.getBackCraftProcedureId()) != null) {
                o.setBackCraftProcedureName(craftProcedureEntityMap.get(o.getBackCraftProcedureId()).getProcedureName());
            }
            //问题物料
            List<MaterialReplaceEntity> badMaterialReplace = materialReplaceMap.get(o.getCodeRecordId());
            if (!CollectionUtils.isEmpty(badMaterialReplace)) {
                o.setReplaceMaterials(badMaterialReplace.stream().map(MaterialReplaceEntity::getMaterialCode).collect(Collectors.joining(Constant.SEP)));
                o.setReplaceMaterialNames(badMaterialReplace.stream().map(MaterialReplaceEntity::getMaterialName).collect(Collectors.joining(Constant.SEP)));
            }
        }
    }

    private void setNameByEntity(MaintainRecordEntity entity) {
        entity.setMaintainTypeName(MaintainSchemeTypeEnum.getNameByCode(entity.getMaintainType()));
        entity.setFaultTypeName(MaintainRelatedTypeEnum.getNameByCode(entity.getFaultType()));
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
    public List<String> getWorkOrders() {
        LambdaQueryWrapper<MaintainRecordEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(MaintainRecordEntity::getWorkOrder);
        List<MaintainRecordEntity> list = this.list(wrapper);
        return list.stream().map(MaintainRecordEntity::getWorkOrder).distinct().collect(Collectors.toList());
    }


    /**
     * 下载返工报表模板
     */
    @Override
    public void exportStatementTemplate(Boolean isDefault, HttpServletResponse response) {
        String fileName;
        String templateName;
        byte[] fileByteBuffer;
        InputStream inputStream = null;
        if (isDefault) {
            try {
                //从项目中获取默认模板
                fileName = ReportFormConstant.DEFAULT_MAINTAIN_STATEMENT_TEMPLATE + Constant.XLSX;
                ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
                org.springframework.core.io.Resource resource = resolver.getResource("classpath:template" + File.separator + fileName);
                if (!resource.exists()) {
                    throw new ResponseException(RespCodeEnum.TEMPLATE_NOT_EXIST);
                }
                inputStream = resource.getInputStream();
                ExcelTemplateImportUtil.responseToClient(response, inputStream, fileName);
            } catch (Exception e) {
                log.error("中文转码失败", e);
                throw new ResponseException(RespCodeEnum.FILE_DOWNLOAD_FAILED);
            } finally {
                IOUtils.closeQuietly(inputStream);
            }

        } else {
            // 用户上传的模板文件名
            fileName = ReportFormConstant.MAINTAIN_STATEMENT_TEMPLATE;
            String fileUrl = fastDfsClientService.getUrlByFileCode(fileName);
            if (StringUtils.isBlank(fileUrl)) {
                throw new ResponseException(RespCodeEnum.TEMPLATE_IS_NOT_EXIST);
            }
            try {
                templateName = URLEncoder.encode(fileName + fileUrl.substring(fileUrl.lastIndexOf(".")), StandardCharsets.UTF_8.name());
                fileByteBuffer = fastDfsClientService.getFileStream(fileUrl);
                inputStream = new ByteArrayInputStream(fileByteBuffer);
                ExcelTemplateImportUtil.responseToClient(response, inputStream, templateName);
            } catch (IOException e) {
                log.error("中文转码失败", e);
                throw new ResponseException(RespCodeEnum.FILE_DOWNLOAD_FAILED);
            } finally {
                IOUtils.closeQuietly(inputStream);
            }
        }
    }

    /**
     * 上传自定义返工报表模板
     */
    @Override
    public void uploadStatementTemplate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseException(RespCodeEnum.IMPORT_FILE_IS_NULL);
        }
        //文件后缀判断
        String originalFilename = file.getOriginalFilename();
        if (StringUtils.isEmpty(originalFilename) || !Constant.XLSX.equals(originalFilename.substring(originalFilename.lastIndexOf(".")))) {
            throw new ResponseException(RespCodeEnum.PARSING_DATA_IS_EMPTY);
        }
        // 保存文件到fast-dfs
        String fileName = ReportFormConstant.MAINTAIN_STATEMENT_TEMPLATE;
        fastDfsClientService.uploadFile(file, null, fileName);
    }

    /**
     * 上传自定义返工记录模板
     */
    @Override
    public void uploadRecordTemplate(String username, MultipartFile file) throws IOException {
        EasyExcelUtil.isValidExcelFile(file);
        MultipartFile modifiedFile = new MockMultipartFile(
                file.getName(),
                file.getOriginalFilename(),
                file.getContentType(),
                EasyExcelUtil.clearAndConvertToBytes(file, "数据源"));
        modelUploadFileService.uploadReferencedFile(modifiedFile, ModelUploadFileEnum.QUALITY_INSPECTION_REWORK.getCode(), username);
    }

    @Override
    public Page<MaintainStatementDTO> getStatement(String workOrder, String materialCode, String factoryModel, Integer fid, String start, String end, Integer current, Integer size) {
        current = current == null ? 1 : current;
        size = size == null ? Integer.MAX_VALUE : size;
        //查询数据
        Page<MaintainStatementDTO> page = maintainRecordMapper.getStatementList(workOrder, materialCode, factoryModel, fid, start, end, new Page<>(current, size));
        MyPage<MaintainStatementDTO> myPage = new MyPage<>(current, size);
        myPage.setRecords(page.getRecords()).setTotal(page.getTotal());
        //统计汇总
        MaintainStatementDTO dto = maintainRecordMapper.getSumForStatement(workOrder, materialCode, factoryModel, fid, start, end);
        MaintainStatementPageDTO pageDTO = MaintainStatementPageDTO.builder().build();
        if (dto != null) {
            pageDTO.setFinishCount(dto.getFinishCount());
            pageDTO.setMaintainCount(dto.getMaintainCount());
        }
        myPage.setDto(pageDTO);
        return myPage;
    }


    /**
     * 维修报表导出
     *
     * @param workOrder
     * @param materialCode
     * @param factoryModel
     * @param fid
     * @param start
     * @param end
     * @param response
     * @throws IOException
     */
    @Override
    public void exportStatementList(String workOrder, String materialCode, String factoryModel, Integer fid, String start, String end, HttpServletResponse response) throws IOException {
        Page<MaintainStatementDTO> page = getStatement(workOrder, materialCode, factoryModel, fid, start, end, null, null);
        List<MaintainStatementDTO> list = page.getRecords();
        writeStatementTemplate(response, list);
    }

    private void writeStatementTemplate(HttpServletResponse response, List<MaintainStatementDTO> list) {
        InputStream bis = null;
        try {
            String fileName = ReportFormConstant.MAINTAIN_STATEMENT_TEMPLATE;
            String fileUrl = fastDfsClientService.getUrlByFileCode(fileName);
            if (StringUtils.isBlank(fileUrl)) {
                fileName = ReportFormConstant.DEFAULT_MAINTAIN_STATEMENT_TEMPLATE + Constant.XLSX;
                ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
                Resource resource = resolver.getResource("classpath:template" + File.separator + fileName);
                bis = new BufferedInputStream(resource.getInputStream());
            } else {
                byte[] fileByteBuffer = fastDfsClientService.getFileStream(fileUrl);
                bis = new ByteArrayInputStream(fileByteBuffer);
                fileName = fileName + Constant.XLSX;
            }
            EasyExcelUtil.exportExcel(response, list, bis, fileName, MaintainStatementDTO.class, 0);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            IOUtils.closeQuietly(bis);
        }
    }

    /**
     * 获取当天产线下的维修记录
     * 通过产线下的工位查询当天的不良——》通过产线下的工单去查询当天的不良
     *
     * @param lineId
     * @return
     */
    @Override
    public List<MaintainRecordEntity> getTodayMaintainByLine(Integer lineId) {
        Date endTime = new Date();
        Date startTime = dictService.getDayOutputBeginTime(endTime);
        List<MaintainRecordEntity> maintainRecordEntities = maintainRecordMapper.getMaintainBylineAndDate(lineId, startTime, endTime);
        return maintainRecordEntities;
    }

    @Override
    public List<MaintainGridProportionDTO> getMaintainGridProportion(Integer gid) {
        List<MaintainGridProportionDTO> result = maintainRecordMapper.getMaintainGridProportion(gid);
        int maxNum = 8;
        if (!CollectionUtils.isEmpty(result) && result.size() > maxNum) {
            // 数量 > 8 时，将第7个后面的求和并归纳为其他
            Integer otherCount = result.stream().skip(maxNum - 1).map(MaintainGridProportionDTO::getCount).reduce(Integer::sum).orElse(0);
            result = result.stream().limit(maxNum - 1).collect(Collectors.toList());
            MaintainGridProportionDTO other = new MaintainGridProportionDTO();
            other.setCount(otherCount);
            other.setMaintainName("others");
            other.setOtherFlag(true);
            result.add(other);
        }
        return result;
    }

    /**
     * 流水码获取维修信息
     *
     * @param productFlowCode
     * @return
     */
    @Override
    public List<MaintainRecordEntity> getListByBarCode(String productFlowCode) {
        List<MaintainRecordEntity> maintainRecords = this.lambdaQuery()
                .eq(MaintainRecordEntity::getBarCode, productFlowCode).list();
        for (MaintainRecordEntity maintainRecord : maintainRecords) {
            maintainRecord.setMaintainTypeName(baseTypeService.getMaintainTypeNameByCode(maintainRecord.getMaintainType()));
            maintainRecord.setFaultTypeName(maintainFaultTypeDefineService.getNameBycode(maintainRecord.getFaultType()));
            maintainRecord.setCreateByName(userService.getNicknameByUsername(maintainRecord.getCreateBy()));
        }
        return maintainRecords;
    }

    /**
     * 获取故障工位的次数
     *
     * @param flowCodes
     * @param facId
     * @return
     */
    @Override
    public Long getFaultFacCount(List<String> flowCodes, Integer facId) {
        if (CollectionUtils.isEmpty(flowCodes)) {
            return null;
        }
        List<MaintainRecordEntity> recordEntities = this.lambdaQuery()
                .in(MaintainRecordEntity::getBarCode, flowCodes)
                .list();
        if (CollectionUtils.isEmpty(recordEntities)) {
            return null;
        }
        //同一个流水码同一个工位计数为1
        List<Integer> recordIds = recordEntities.stream().map(MaintainRecordEntity::getRecordId).collect(Collectors.toList());
        List<MaintainRecordFacilitiesEntity> facilitiesEntities = recordFacilitiesService.lambdaQuery()
                .eq(MaintainRecordFacilitiesEntity::getFid, facId)
                .in(MaintainRecordFacilitiesEntity::getRecordId, recordIds)
                .list();
        List<Integer> ids = facilitiesEntities.stream().map(MaintainRecordFacilitiesEntity::getRecordId).collect(Collectors.toList());
        return recordEntities.stream().filter(o -> ids.contains(o.getRecordId())).map(MaintainRecordEntity::getBarCode).distinct().count();
    }
}
