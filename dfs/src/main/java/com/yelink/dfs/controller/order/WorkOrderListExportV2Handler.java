package com.yelink.dfs.controller.order;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderExportDTO;
import com.yelink.dfs.filter.search.impl.WorkOrderSearchHandler;
import com.yelink.dfs.open.v2.order.vo.WorkOrderBasicUnitRelationVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderCraftProcedureRelationVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderDetailVO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfscommon.common.unit.UnitUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ExcelExportFormEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 生产工单列表数据导出
 *
 * @author Chensn
 * @Date 2023/7/5 11:18
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class WorkOrderListExportV2Handler implements ExportHandler<WorkOrderExportDTO> {
    public static final ExcelExportFormEnum EXPORT_FORM =  ExcelExportFormEnum.WORK_ORDER;

    private final CommonService commonService;
    private final WorkOrderSearchHandler workOrderSearchHandler;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final long EXPORT_MAX_ROWS = 1000000;

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("workOrder");
        String templateFileUrl = (String) param.getParameters().get("templateFileUrl");
        if (StringUtils.isNotBlank(templateFileUrl)) {
            // 模板文件是一个url地址
            commonService.initExcelContext(templateFileUrl, templateSheetName, cleanSheetNames, context, WorkOrderExportDTO.class, EXPORT_FORM.getFullPathCode());
        } else {
            commonService.initExcelContext(templateId,templateSheetName, cleanSheetNames, context, WorkOrderExportDTO.class, EXPORT_FORM.getFullPathCode());
        }
    }


    @Override
    public ExportPage<WorkOrderExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        QueryDTO<?> queryDTO = (QueryDTO<?>) param.getParameters().get(QueryDTO.class.getName());

        // 设置分页参数
        queryDTO.setCurrent(startPage);
        queryDTO.setSize(limit);

        // 通过workOrderSearchHandler获取数据
        WebPageResult<WorkOrderDetailVO> webPageResult = workOrderSearchHandler.webSearchRead(queryDTO);

        // 转换为导出DTO
        List<WorkOrderExportDTO> list = convertToExportDTO(webPageResult.getRecords());
        UnitUtil.formatObj(list);

        ExportPage<WorkOrderExportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(webPageResult.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(list);

        return result;
    }

    /**
     * 转换为导出DTO 直接将WorkOrderDetailVO列表转换为WorkOrderExportDTO列表
     */
    private List<WorkOrderExportDTO> convertToExportDTO(List<WorkOrderDetailVO> workOrderVOs) {
        if (CollectionUtils.isEmpty(workOrderVOs)) {
            return List.of();
        }

        List<WorkOrderExportDTO> result = new ArrayList<>();

        for (WorkOrderDetailVO detailVO : workOrderVOs) {
            WorkOrderExportDTO exportDTO = convertOrderToExportDTO(detailVO);
            exportDTO.buildUnitColumn();
            result.add(exportDTO);
        }

        return result;
    }

    /**
     * 将WorkOrderDetailVO列表转换为WorkOrderExportDTO
     */
    private WorkOrderExportDTO convertOrderToExportDTO(WorkOrderDetailVO detailVO) {
        WorkOrderExportDTO exportDTO = JacksonUtil.convertObject(detailVO, WorkOrderExportDTO.class);

        // 补充和修正字段映射
        if (exportDTO != null) {
            // 基础字段映射（大部分已通过JacksonUtil自动映射）
            // 注意：businessUnitCode, businessUnitName, saleOrderNumber, productOrderNumber 等字段会自动映射

            // 物料相关字段映射
            MaterialFieldVO materialEntity = detailVO.getMaterialFields();
            if (materialEntity != null) {
                exportDTO.setName(materialEntity.getName());
                exportDTO.setStandard(materialEntity.getStandard());
                exportDTO.setDrawingNumber(materialEntity.getDrawingNumber());
                exportDTO.setRawMaterial(materialEntity.getRawMaterial());
                exportDTO.setUnit(materialEntity.getComp());
                // 设置物料自定义字段
                exportDTO.setCustomFieldOne(materialEntity.getCustomFieldOneName());
                exportDTO.setCustomFieldTwo(materialEntity.getCustomFieldTwoName());
                exportDTO.setCustomFieldThree(materialEntity.getCustomFieldThreeName());
                exportDTO.setCustomFieldFour(materialEntity.getCustomFieldFourName());
                exportDTO.setCustomFieldFive(materialEntity.getCustomFieldFiveName());
                exportDTO.setCustomFieldSix(materialEntity.getCustomFieldSixName());
                exportDTO.setCustomFieldSeven(materialEntity.getCustomFieldSevenName());
                exportDTO.setCustomFieldEight(materialEntity.getCustomFieldEightName());
                exportDTO.setCustomFieldNine(materialEntity.getCustomFieldNineName());
                exportDTO.setCustomFieldTen(materialEntity.getCustomFieldTenName());
                exportDTO.setCustomFieldEleven(materialEntity.getCustomFieldElevenName());
            }

            // 客户相关字段映射
            if (detailVO.getWorkOrderCustomerVO() != null) {
                exportDTO.setCustomerCode(detailVO.getWorkOrderCustomerVO().getCustomerCode());
                exportDTO.setCustomerName(detailVO.getWorkOrderCustomerVO().getCustomerName());
            }

            // 客户物料相关字段映射
            if (detailVO.getWorkOrderCustomerMaterialVO() != null) {
                exportDTO.setCustomerMaterialCode(detailVO.getWorkOrderCustomerMaterialVO().getCustomerMaterialCode());
                exportDTO.setCustomerMaterialName(detailVO.getWorkOrderCustomerMaterialVO().getCustomerMaterialName());
                exportDTO.setCustomerSpecification(detailVO.getWorkOrderCustomerMaterialVO().getCustomerSpecification());
            }

            // 计划员信息映射
            if (detailVO.getWorkOrderMagVO() != null) {
                exportDTO.setMagNickname(detailVO.getWorkOrderMagVO().getMagNickname());
                exportDTO.setMagPhone(detailVO.getWorkOrderMagVO().getMagPhone());
            }

            // 库存相关字段映射
            if (detailVO.getWarehouse() != null) {
                exportDTO.setInventoryQuantity(detailVO.getWarehouse().getInventoryQuantity());
                exportDTO.setCurrentInventory(detailVO.getWarehouse().getCurrentInventory());
            }

            // 流转数量映射
            exportDTO.setFinStockCount(detailVO.getInStockCount());

            // 工时相关字段映射
            if (detailVO.getWorkOrderHours() != null) {
                exportDTO.setTheoryHour(detailVO.getWorkOrderHours().getTheoryHour());
                exportDTO.setProduceTheoryHour(detailVO.getWorkOrderHours().getProduceTheoryHour());
                exportDTO.setPlanTheoryHour(detailVO.getWorkOrderHours().getPlanTheoryHour());
            }

            // 生产时长映射（从WorkOrderDetailVO的theoreticalWorkingHours字段）
            exportDTO.setProductDuration(detailVO.getTheoreticalWorkingHours());

            // 名称组装
            String productionBasicUnitName = "";
            if (CollectionUtils.isNotEmpty(detailVO.getProductBasicUnits())) {
                productionBasicUnitName = detailVO.getProductBasicUnits().stream()
                        .map(WorkOrderBasicUnitRelationVO::getProductionBasicUnitName)
                        .collect(Collectors.joining(Constants.SEP));
            }

            // 生产基本单元相关信息映射
            if (CollectionUtils.isNotEmpty((detailVO.getProductBasicUnits()))) {
                String workCenterType = detailVO.getWorkCenter().getWorkCenterType();
                WorkOrderBasicUnitRelationVO basicUnitRelationVO = detailVO.getProductBasicUnits().getFirst();
                if (WorkCenterTypeEnum.LINE.getCode().equals(workCenterType)) {
                    exportDTO.setLineName(productionBasicUnitName);
                    exportDTO.setLineModelName(basicUnitRelationVO.getProductionBasicUnitTypeName());
                } else if (WorkCenterTypeEnum.DEVICE.getCode().equals(workCenterType)) {
                    exportDTO.setDeviceName(productionBasicUnitName);
                } else {
                    exportDTO.setTeamName(productionBasicUnitName);
                }
            }

            // 工艺工序信息映射
            if (detailVO.getCraftProcedure() != null && !detailVO.getCraftProcedure().isEmpty()) {
                StringBuilder procedureNames = new StringBuilder();
                StringBuilder procedureAliases = new StringBuilder();
                for (WorkOrderCraftProcedureRelationVO procedure : detailVO.getCraftProcedure()) {
                    if (!procedureNames.isEmpty()) {
                        procedureNames.append(Constants.SEP);
                        procedureAliases.append(Constants.SEP);
                    }
                    procedureNames.append(procedure.getProcedureName());
                    procedureAliases.append(procedure.getProcedureAlias());
                }
                exportDTO.setProcedureName(procedureNames.toString());
                exportDTO.setProcedureAlias(procedureAliases.toString());
            }

            // 批次相关信息映射
            if (detailVO.getBatch() != null) {
                exportDTO.setPlannedBatches(detailVO.getBatch().getPlannedBatches());
                exportDTO.setPlansPerBatch(detailVO.getBatch().getPlansPerBatch());
                exportDTO.setActualBatches(detailVO.getBatch().getActualBatches());
            }

            // 工单扩展字段映射
            if (detailVO.getWorkOrderExtendFieldVO() != null) {
                exportDTO.setWorkOrderExtendFieldOneName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderExtendFieldOneName());
                exportDTO.setWorkOrderExtendFieldTwoName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderExtendFieldTwoName());
                exportDTO.setWorkOrderExtendFieldThreeName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderExtendFieldThreeName());
                exportDTO.setWorkOrderExtendFieldFourName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderExtendFieldFourName());
                exportDTO.setWorkOrderExtendFieldFiveName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderExtendFieldFiveName());
                exportDTO.setWorkOrderExtendFieldSixName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderExtendFieldSixName());
                exportDTO.setWorkOrderExtendFieldSevenName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderExtendFieldSevenName());
                exportDTO.setWorkOrderExtendFieldEightName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderExtendFieldEightName());
                exportDTO.setWorkOrderExtendFieldNineName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderExtendFieldNineName());
                exportDTO.setWorkOrderExtendFieldTenName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderExtendFieldTenName());

                // 工单物料扩展字段映射
                exportDTO.setWorkOrderMaterialExtendFieldOneName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderMaterialExtendFieldOneName());
                exportDTO.setWorkOrderMaterialExtendFieldTwoName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderMaterialExtendFieldTwoName());
                exportDTO.setWorkOrderMaterialExtendFieldThreeName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderMaterialExtendFieldThreeName());
                exportDTO.setWorkOrderMaterialExtendFieldFourName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderMaterialExtendFieldFourName());
                exportDTO.setWorkOrderMaterialExtendFieldFiveName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderMaterialExtendFieldFiveName());
                exportDTO.setWorkOrderMaterialExtendFieldSixName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderMaterialExtendFieldSixName());
                exportDTO.setWorkOrderMaterialExtendFieldSevenName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderMaterialExtendFieldSevenName());
                exportDTO.setWorkOrderMaterialExtendFieldEightName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderMaterialExtendFieldEightName());
                exportDTO.setWorkOrderMaterialExtendFieldNineName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderMaterialExtendFieldNineName());
                exportDTO.setWorkOrderMaterialExtendFieldTenName(detailVO.getWorkOrderExtendFieldVO().getWorkOrderMaterialExtendFieldTenName());
            }
        }

        return exportDTO;
    }

    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", (long) Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<WorkOrderExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}
