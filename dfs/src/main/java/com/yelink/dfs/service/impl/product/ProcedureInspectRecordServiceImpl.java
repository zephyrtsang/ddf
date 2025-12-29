package com.yelink.dfs.service.impl.product;

import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.model.ExcelTask;
import com.asyncexcel.springboot.ExcelService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.common.ModelUploadFileEnum;
import com.yelink.dfs.controller.product.ProcedureInspectRecordListExportHandler;
import com.yelink.dfs.entity.common.CommonType;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ProcedureInspectRecordBaseUnitRelationEntity;
import com.yelink.dfs.entity.product.ProcedureInspectRecordEntity;
import com.yelink.dfs.entity.product.ProcedureInspectRecordInspectionEntity;
import com.yelink.dfs.entity.product.ProcedureInspectionEntity;
import com.yelink.dfs.entity.product.dto.MaterialSkuEntitySelectDTO;
import com.yelink.dfs.entity.product.dto.ProcedureInspectRecordExportDTO;
import com.yelink.dfs.entity.product.dto.ProcedureInspectRecordExportReq;
import com.yelink.dfs.entity.product.dto.ProcedureInspectRecordSelectDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.product.ProcedureInspectRecordMapper;
import com.yelink.dfs.service.common.ModelUploadFileService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ProcedureInspectRecordBaseUnitRelationService;
import com.yelink.dfs.service.product.ProcedureInspectRecordInspectionService;
import com.yelink.dfs.service.product.ProcedureInspectRecordService;
import com.yelink.dfs.service.product.ProcedureInspectionConfigService;
import com.yelink.dfs.service.product.ProcedureInspectionService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.common.excel.BusinessCodeEnum;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.dfs.MaterialSkuDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
@Service
public class ProcedureInspectRecordServiceImpl extends ServiceImpl<ProcedureInspectRecordMapper, ProcedureInspectRecordEntity> implements ProcedureInspectRecordService {

    @Autowired
    private WorkOrderService workOrderService;
    @Autowired
    private MaterialService materialService;
    @Autowired
    private ProcedureInspectionService procedureInspectionService;
    @Autowired
    private SysUserService userService;
    @Autowired
    private CraftProcedureService craftProcedureService;
    @Autowired
    private ProcedureInspectionConfigService procedureInspectionConfigService;
    @Autowired
    private ModelUploadFileService modelUploadFileService;
    @Resource
    private ExcelService excelService;
    @Resource
    private ProcedureInspectRecordBaseUnitRelationService procedureInspectRecordBaseUnitRelationService;
    @Resource
    private ProcedureInspectRecordInspectionService procedureInspectRecordInspectionService;

    @Override
    public Page<ProcedureInspectRecordEntity> getList(ProcedureInspectRecordSelectDTO selectDTO) {
        int current = selectDTO.getCurrent() == null ? 1 : selectDTO.getCurrent();
        int size = selectDTO.getSize() == null ? Integer.MAX_VALUE : selectDTO.getSize();

        // 条件查询
        LambdaQueryWrapper<ProcedureInspectRecordEntity> wrapper = new LambdaQueryWrapper<>();
        conditionQuery(selectDTO, wrapper);

        Page<ProcedureInspectRecordEntity> page = this.page(new Page<>(current, size), wrapper);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return page;
        }
        showName(page.getRecords(), Arrays.asList("materialFields", "workOrderEntity", "inspectionEntity"));
        return page;
    }

    @Override
    public List<CommonType> getProcedureList() {
        List<Integer> craftProcedureIds = procedureInspectionConfigService.lambdaQuery()
                .select(ProcedureInspectionConfigEntity::getCraftProcedureId)
                .groupBy(ProcedureInspectionConfigEntity::getCraftProcedureId)
                .list().stream().map(ProcedureInspectionConfigEntity::getCraftProcedureId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(craftProcedureIds)) {
            return new ArrayList<>();
        }
        return craftProcedureService.lambdaQuery().in(CraftProcedureEntity::getId, craftProcedureIds)
                .groupBy(CraftProcedureEntity::getProcedureName)
                .list().stream().map(
                        o -> CommonType.builder().name(o.getProcedureName()).build())
                .collect(Collectors.toList());
    }

    @Override
    public List<CommonType> getProcedureInspectList() {
        return procedureInspectionConfigService.lambdaQuery()
                .select(ProcedureInspectionConfigEntity::getInspectionName)
                .groupBy(ProcedureInspectionConfigEntity::getInspectionName)
                .list().stream()
                .map(o -> CommonType.builder().name(o.getInspectionName()).build())
                .collect(Collectors.toList());
    }

    @Override
    public List<ProcedureInspectRecordExportDTO> convertToExportDTO(List<ProcedureInspectRecordEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<ProcedureInspectRecordExportDTO> exportDTOS = records.stream().map(o ->
                ProcedureInspectRecordExportDTO.builder()
                        .recordCode(o.getRecordCode())
                        .flowCode(o.getFlowCode())
                        .workOrderNumber(o.getWorkOrderNumber())
                        .workCenterName(Objects.isNull(o.getWorkOrderEntity()) ? null : o.getWorkOrderEntity().getWorkCenterName())
                        .productionBasicUnitName(Objects.isNull(o.getWorkOrderEntity()) ? null : o.getWorkOrderEntity().getProductionBasicUnitName())
                        .procedureName(o.getProcedureName())
                        .inspectionName(Objects.isNull(o.getInspectionEntity()) ? null : o.getInspectionEntity().getInspectionName())
                        .inspectionStandard(Objects.isNull(o.getInspectionEntity()) ? null : o.getInspectionEntity().getInspectionStandard())
                        .inspectValue(o.getInspectValue())
                        .sampleNumber(o.getSampleNumber())
                        .materialCode(o.getMaterialCode())
                        .materialName(Objects.isNull(o.getMaterialFields()) ? null : o.getMaterialFields().getName())
                        .materialStandard(o.getMaterialFields().getStandard())
                        .productOrderNumber(Objects.isNull(o.getWorkOrderEntity()) ? null : o.getWorkOrderEntity().getProductOrderNumber())
                        .saleOrderNumber(Objects.isNull(o.getWorkOrderEntity()) ? null : o.getWorkOrderEntity().getSaleOrderNumber())
                        .customerCode(Objects.isNull(o.getWorkOrderEntity()) ? null : o.getWorkOrderEntity().getCustomerCode())
                        .customerName(Objects.isNull(o.getWorkOrderEntity()) ? null : o.getWorkOrderEntity().getCustomerName())
                        .reporterName(o.getReporterName())
                        .reportTime(DateUtil.format(o.getReportTime(), DateUtil.DATETIME_FORMAT))
                        .build()
        ).collect(Collectors.toList());
        return exportDTOS;
    }

    @Override
    public void uploadListExportTemplate(MultipartFile file, String username) throws IOException {
        EasyExcelUtil.isValidExcelFile(file);
        MultipartFile modifiedFile = new MockMultipartFile(
                file.getName(),
                file.getOriginalFilename(),
                file.getContentType(),
                EasyExcelUtil.clearAndConvertToBytes(file, "数据源"));
        modelUploadFileService.uploadReferencedFile(modifiedFile, ModelUploadFileEnum.PROCEDURE_INSPECT_RECORD.getCode(), username);
    }

    @Override
    public Long exportTask(ProcedureInspectRecordExportReq selectDTO, String username) {
        DataExportParam<ProcedureInspectRecordExportReq> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.PROCEDURE_INSPECT_RECORD.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.PROCEDURE_INSPECT_RECORD.name());
        dataExportParam.setCreateUserCode(username);
        selectDTO.setTemplateSheetName("数据源");
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(ProcedureInspectRecordExportReq.class.getName(), selectDTO);
        parameters.put("cleanSheetNames", selectDTO.getTemplateSheetName());
        dataExportParam.setParameters(parameters);
        return excelService.doExport(dataExportParam, ProcedureInspectRecordListExportHandler.class);

    }

    @Override
    public IPage<ExcelTask> taskPage(Integer current, Integer size) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.PROCEDURE_INSPECT_RECORD.name());
        return excelService.listPage(excelTask, current, size);
    }

    @Override
    public ExcelTask taskById(Long taskId) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setId(taskId);
        excelTask.setBusinessCode(BusinessCodeEnum.PROCEDURE_INSPECT_RECORD.name());
        IPage<ExcelTask> excelTaskIPage = excelService.listPage(excelTask, 1, 1);
        List<ExcelTask> records = excelTaskIPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            throw new ResponseException("没有查询到对应的导出任务详情");
        }
        return records.get(0);
    }

    /**
     * 条件查询
     */
    private void conditionQuery(ProcedureInspectRecordSelectDTO selectDTO, LambdaQueryWrapper<ProcedureInspectRecordEntity> wrapper) {
        wrapper
                // 流水号
                .like(StringUtils.isNoneBlank(selectDTO.getFlowCode()), ProcedureInspectRecordEntity::getFlowCode, selectDTO.getFlowCode())
                // 生产工单号
                .like(StringUtils.isNoneBlank(selectDTO.getWorkOrderNumber()), ProcedureInspectRecordEntity::getWorkOrderNumber, selectDTO.getWorkOrderNumber());
        // 生产基本单元查询
        if (!CollectionUtils.isEmpty(selectDTO.getProductBasicUnitDTOS())) {
            List<ProcedureInspectRecordSelectDTO.productBasicUnitDTO> lineSelectLists = selectDTO.getProductBasicUnitDTOS().stream().filter(dto -> dto.getWorkCenterType().equals(WorkCenterTypeEnum.LINE.getCode())).collect(Collectors.toList());
            List<ProcedureInspectRecordSelectDTO.productBasicUnitDTO> teamSelectLists = selectDTO.getProductBasicUnitDTOS().stream().filter(dto -> dto.getWorkCenterType().equals(WorkCenterTypeEnum.TEAM.getCode())).collect(Collectors.toList());
            List<ProcedureInspectRecordSelectDTO.productBasicUnitDTO> deviceSelectLists = selectDTO.getProductBasicUnitDTOS().stream().filter(dto -> dto.getWorkCenterType().equals(WorkCenterTypeEnum.DEVICE.getCode())).collect(Collectors.toList());
            List<Integer> procedureInspectRecordIds = new ArrayList<>();
            if (!CollectionUtils.isEmpty(lineSelectLists)) {
                List<Integer> ids = lineSelectLists.stream().map(ProcedureInspectRecordSelectDTO.productBasicUnitDTO::getId).collect(Collectors.toList());
                procedureInspectRecordIds.addAll(procedureInspectRecordBaseUnitRelationService.lambdaQuery().eq(ProcedureInspectRecordBaseUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.LINE.getCode())
                        .in(ProcedureInspectRecordBaseUnitRelationEntity::getProductionBasicUnitId, ids)
                        .list().stream()
                        .map(ProcedureInspectRecordBaseUnitRelationEntity::getProcedureInspectRecordId)
                        .collect(Collectors.toList()));
            }
            if (!CollectionUtils.isEmpty(teamSelectLists)) {
                List<Integer> ids = teamSelectLists.stream().map(ProcedureInspectRecordSelectDTO.productBasicUnitDTO::getId).collect(Collectors.toList());
                procedureInspectRecordIds.addAll(procedureInspectRecordBaseUnitRelationService.lambdaQuery().eq(ProcedureInspectRecordBaseUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.TEAM.getCode())
                        .in(ProcedureInspectRecordBaseUnitRelationEntity::getProductionBasicUnitId, ids)
                        .list().stream()
                        .map(ProcedureInspectRecordBaseUnitRelationEntity::getProcedureInspectRecordId)
                        .collect(Collectors.toList()));
            }
            if (!CollectionUtils.isEmpty(deviceSelectLists)) {
                List<Integer> ids = deviceSelectLists.stream().map(ProcedureInspectRecordSelectDTO.productBasicUnitDTO::getId).collect(Collectors.toList());
                procedureInspectRecordIds.addAll(procedureInspectRecordBaseUnitRelationService.lambdaQuery().eq(ProcedureInspectRecordBaseUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.DEVICE.getCode())
                        .in(ProcedureInspectRecordBaseUnitRelationEntity::getProductionBasicUnitId, ids)
                        .list().stream()
                        .map(ProcedureInspectRecordBaseUnitRelationEntity::getProcedureInspectRecordId)
                        .collect(Collectors.toList()));
            }
            if (CollectionUtils.isEmpty(procedureInspectRecordIds)) {
                wrapper.isNull(ProcedureInspectRecordEntity::getId);
            } else {
                wrapper.in(ProcedureInspectRecordEntity::getId, procedureInspectRecordIds);
            }
        }


        // 使用物料条件查询
        MaterialSkuEntitySelectDTO skuSelectDTO = MaterialSkuEntitySelectDTO.builder().materialFields(selectDTO.getMaterialFields()).build();
        MaterialSkuDTO skuDTO = materialService.codesAndSkuIdsByMaterialFields(skuSelectDTO);
        if (skuDTO.getUseConditions()) {
            List<String> materialCodes = skuDTO.getMaterialCodes();
            if (CollectionUtils.isEmpty(materialCodes)) {
                wrapper.isNull(ProcedureInspectRecordEntity::getId);
            } else {
                wrapper.in(ProcedureInspectRecordEntity::getMaterialCode, materialCodes);
            }
        }
        // 使用生产工单查询条件
        if (useWorkOrderQuery(selectDTO)) {
            LambdaQueryWrapper<WorkOrderEntity> workOrderWrapper = new LambdaQueryWrapper<>();
            workOrderWrapper.in(StringUtils.isNotBlank(selectDTO.getWorkCenterId()), WorkOrderEntity::getWorkCenterId, StringUtils.isNotBlank(selectDTO.getWorkCenterId()) ? selectDTO.getWorkCenterId().split(Constants.SEP) : null)
                    .like(StringUtils.isNotBlank(selectDTO.getSaleOrderNumber()), WorkOrderEntity::getSaleOrderNumber, selectDTO.getSaleOrderNumber())
                    .like(StringUtils.isNotBlank(selectDTO.getProductOrderNumber()), WorkOrderEntity::getProductOrderNumber, selectDTO.getProductOrderNumber())
                    .like(StringUtils.isNotBlank(selectDTO.getCustomerCode()), WorkOrderEntity::getCustomerCode, selectDTO.getCustomerCode())
                    .like(StringUtils.isNotBlank(selectDTO.getCustomerName()), WorkOrderEntity::getCustomerName, selectDTO.getCustomerName());
            workOrderWrapper.select(WorkOrderEntity::getWorkOrderNumber);
            List<String> workOrderNumbers = workOrderService.list(workOrderWrapper).stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(workOrderNumbers)) {
                wrapper.isNull(ProcedureInspectRecordEntity::getRecordCode);
            }else {
                wrapper.in(ProcedureInspectRecordEntity::getWorkOrderNumber, workOrderNumbers);
            }
        }
        // 工序检验项
        if (StringUtils.isNotBlank(selectDTO.getInspectionNames())) {
            List<String> inspectCodes = procedureInspectionConfigService.lambdaQuery()
                    .select(ProcedureInspectionConfigEntity::getInspectionCode)
                    .in(ProcedureInspectionConfigEntity::getInspectionName, StringUtils.isNotBlank(selectDTO.getInspectionNames()) ? selectDTO.getInspectionNames().split(Constants.SEP) : null)
                    .list().stream()
                    .map(ProcedureInspectionConfigEntity::getInspectionCode)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(inspectCodes)) {
                wrapper.isNull(ProcedureInspectRecordEntity::getRecordCode);
            }else {
                wrapper.in(ProcedureInspectRecordEntity::getInspectCode, inspectCodes);
            }
        }
        // 工序名称
        if (StringUtils.isNotBlank(selectDTO.getProcedureNames())) {
            List<Integer> craftProcedureIds = craftProcedureService.lambdaQuery()
                    .select(CraftProcedureEntity::getId)
                    .in(CraftProcedureEntity::getProcedureName, StringUtils.isNotBlank(selectDTO.getProcedureNames()) ? selectDTO.getProcedureNames().split(Constants.SEP) : null)
                    .list().stream()
                    .map(CraftProcedureEntity::getId)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(craftProcedureIds)) {
                wrapper.isNull(ProcedureInspectRecordEntity::getRecordCode);
            }else {
                wrapper.in(ProcedureInspectRecordEntity::getCraftProcedureId, craftProcedureIds);
            }
        }

        // 上报人
        if (StringUtils.isNotBlank(selectDTO.getReporterName())) {
            List<String> usernames = userService.lambdaQuery().like(SysUserEntity::getNickname, selectDTO.getReporterName())
                    .list().stream()
                    .map(SysUserEntity::getUsername)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(usernames)) {
                wrapper.isNull(ProcedureInspectRecordEntity::getRecordCode);
            }else {
                wrapper.in(ProcedureInspectRecordEntity::getReporter, usernames);
            }
        }
        // 上报时间
        wrapper.between(StringUtils.isNoneBlank(selectDTO.getReportStartTime(), selectDTO.getReportEndTime()), ProcedureInspectRecordEntity::getReportTime, selectDTO.getReportStartTime(), selectDTO.getReportEndTime());
        // 默认按上报时间倒序排序
        wrapper.orderByDesc(ProcedureInspectRecordEntity::getReportTime)
                .orderByDesc(ProcedureInspectRecordEntity::getId);
    }

    private boolean useWorkOrderQuery(ProcedureInspectRecordSelectDTO selectDTO) {
        return StringUtils.isNotBlank(selectDTO.getWorkCenterId()) || StringUtils.isNotBlank(selectDTO.getSaleOrderNumber()) ||
                StringUtils.isNotBlank(selectDTO.getProductOrderNumber()) || StringUtils.isNotBlank(selectDTO.getCustomerCode()) ||
                StringUtils.isNotBlank(selectDTO.getCustomerName());
    }

    /**
     * 显示名称
     */
    @Override
    public void showName(List<ProcedureInspectRecordEntity> records, List<String> queryAddition) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        // 查询用户名称
        List<String> reporters = records.stream().map(ProcedureInspectRecordEntity::getReporter).collect(Collectors.toList());
        Map<String, String> userNameNickMap = userService.getUserNameNickMap(reporters);
        // 查询工艺工序名称
        List<Integer> craftProcedureIds = records.stream().map(ProcedureInspectRecordEntity::getCraftProcedureId).collect(Collectors.toList());
        Map<Integer, String> procedureNameMap = craftProcedureService.lambdaQuery().in(CraftProcedureEntity::getId, craftProcedureIds)
                .list().stream()
                .collect(Collectors.toMap(CraftProcedureEntity::getId, CraftProcedureEntity::getProcedureName));
        // 查询生产基本单元名称
        List<Integer> procedureInspectRecordIds = records.stream().map(ProcedureInspectRecordEntity::getId).collect(Collectors.toList());
        Map<Integer, List<ProcedureInspectRecordBaseUnitRelationEntity>> procedureBasicListMap = procedureInspectRecordBaseUnitRelationService.lambdaQuery().in(ProcedureInspectRecordBaseUnitRelationEntity::getProcedureInspectRecordId, procedureInspectRecordIds)
                .list().stream().collect(Collectors.groupingBy(ProcedureInspectRecordBaseUnitRelationEntity::getProcedureInspectRecordId));
        // 工单
        Map<String, WorkOrderEntity> workOrderMap = new HashMap<>();
        if (queryAddition.contains("workOrderEntity")) {
            Set<String> workOrderNumbers = records.stream().map(ProcedureInspectRecordEntity::getWorkOrderNumber).collect(Collectors.toSet());
            List<WorkOrderEntity> workOrderEntities = workOrderService.simpleList(workOrderNumbers);
            workOrderMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, o -> o));
        }
        // 物料
        Map<String, MaterialEntity> materialMap = new HashMap<>();
        if (queryAddition.contains("materialFields")) {
            Set<String> materialCodes = records.stream().map(ProcedureInspectRecordEntity::getMaterialCode).collect(Collectors.toSet());
            materialMap = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list()
                    .stream().collect(Collectors.toMap(MaterialEntity::getCode, o -> o));
        }
        // 工序检验项
        Map<String, ProcedureInspectionEntity> inspectionMap = new HashMap<>();
        // 记录检验项
        Map<Integer, ProcedureInspectRecordInspectionEntity> recordInspectionMap = new HashMap<>();
        if (queryAddition.contains("inspectionEntity")) {
            Set<String> inspectCodes = records.stream().map(ProcedureInspectRecordEntity::getInspectCode).collect(Collectors.toSet());
            inspectionMap = procedureInspectionService.lambdaQuery().in(ProcedureInspectionEntity::getInspectionCode, inspectCodes).list()
                    .stream().collect(Collectors.toMap(ProcedureInspectionEntity::getInspectionCode, o -> o));
            // 查询记录检验项
            recordInspectionMap = procedureInspectRecordInspectionService.getRecordInspectionMap(procedureInspectRecordIds);
        }
        for (ProcedureInspectRecordEntity record : records) {
            // 查询关联工单
            WorkOrderEntity workOrderEntity = workOrderMap.get(record.getWorkOrderNumber());
            if (Objects.nonNull(workOrderEntity)) {
                //获取工单关联设备资源
                workOrderService.getRelevanceDeviceById(workOrderEntity);
                //获取工单关联班组资源
                workOrderService.getRelevanceTeamById(workOrderEntity);
                //获取工单关联制造单元资源
                workOrderService.getRelevanceLineById(workOrderEntity);
                record.setWorkOrderEntity(workOrderEntity);
            }
            // 关联物料
            record.setMaterialFields(materialMap.get(record.getMaterialCode()));
            // 检验项，先从记录检验项取，没有则从工序检验项取
            ProcedureInspectRecordInspectionEntity inspectionEntity = recordInspectionMap.get(record.getId());
            if (inspectionEntity == null) {
                inspectionEntity = JacksonUtil.convertObject(inspectionMap.get(record.getInspectCode()), ProcedureInspectRecordInspectionEntity.class);
            }
            record.setInspectionEntity(inspectionEntity);
            // 上报人名称
            record.setReporterName(userNameNickMap.get(record.getReporter()));
            // 工序名称
            record.setProcedureName(procedureNameMap.get(record.getCraftProcedureId()));
            // 展示生产基本单元名称
            List<ProcedureInspectRecordBaseUnitRelationEntity> baseUnitRelationEntities = procedureBasicListMap.get(record.getId());
            if (!CollectionUtils.isEmpty(baseUnitRelationEntities)) {
                record.setProductionBasicUnitName(baseUnitRelationEntities.stream().map(ProcedureInspectRecordBaseUnitRelationEntity::getProductionBasicUnitName).collect(Collectors.joining(Constants.SEP)));
            }
        }
    }

}
