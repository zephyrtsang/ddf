package com.yelink.dfs.controller.order;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.order.dto.WorkOrderMaterialListExportDTO;
import com.yelink.dfs.filter.search.impl.WorkOrderMaterialListMaterialSearchHandler;
import com.yelink.dfs.filter.search.impl.WorkOrderMaterialListSearchHandler;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListMaterialVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListVO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.order.WorkOrderMaterialListMaterialService;
import com.yelink.dfs.service.order.WorkOrderMaterialListService;
import com.yelink.dfscommon.common.unit.UnitUtil;
import com.yelink.dfscommon.constant.ExcelExportFormEnum;
import com.yelink.dfscommon.constant.ams.ShowTypeEnum;
import com.yelink.dfscommon.entity.ams.dto.MaterialListSelectDTO;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 生产用料清单列表数据导出
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class WorkOrderMaterialListExportV2Handler implements ExportHandler<WorkOrderMaterialListExportDTO> {

    private final CommonService commonService;
    private final WorkOrderMaterialListMaterialSearchHandler workOrderMaterialListMaterialSearchHandler;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final long EXPORT_MAX_ROWS = 1000000;

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        String templateSheetName = (String) param.getParameters().get("templateSheetName");
        Integer templateId = (Integer) param.getParameters().get("templateId");
        commonService.initExcelContext(templateId, templateSheetName, cleanSheetNames, context, WorkOrderMaterialListExportDTO.class, ExcelExportFormEnum.WORK_ORDER_MATERIAL_LIST.getFullPathCode());
    }


    @Override
    public ExportPage<WorkOrderMaterialListExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        QueryDTO<?> queryDTO = (QueryDTO<?>) param.getParameters().get(QueryDTO.class.getName());

        // 设置分页参数
        queryDTO.setCurrent(startPage);
        queryDTO.setSize(limit);

        WebPageResult<WorkOrderMaterialListMaterialVO> webPageResult = workOrderMaterialListMaterialSearchHandler.webSearchRead(queryDTO);

        List<WorkOrderMaterialListExportDTO> exports = convertToExportDTO(webPageResult.getRecords());
        UnitUtil.formatObj(exports);
        ExportPage<WorkOrderMaterialListExportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(webPageResult.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(exports);
        return result;
    }

    /**
     * 转换为导出DTO 直接将SaleOrderMaterialVO列表转换为SaleOrderExportDTO列表
     */
    private List<WorkOrderMaterialListExportDTO> convertToExportDTO(List<WorkOrderMaterialListMaterialVO> materialVOs) {
        if (CollectionUtils.isEmpty(materialVOs)) {
            return List.of();
        }

        List<WorkOrderMaterialListExportDTO> result = new ArrayList<>();

        for (WorkOrderMaterialListMaterialVO materialVO : materialVOs) {
            WorkOrderMaterialListExportDTO exportDTO = convertMaterialToExportDTO(materialVO);
            exportDTO.buildUnitColumn();
            result.add(exportDTO);
        }

        return result;
    }


    /**
     * 将WorkOrderMaterialListMaterialVO转换为WorkOrderMaterialListExportDTO
     */
    private WorkOrderMaterialListExportDTO convertMaterialToExportDTO(WorkOrderMaterialListMaterialVO materialVO) {
        WorkOrderMaterialListExportDTO exportDTO = JacksonUtil.convertObject(materialVO, WorkOrderMaterialListExportDTO.class);

        // 补充和修正字段映射
        if (exportDTO != null) {
            // 物料编码
            exportDTO.setMaterialCode(materialVO.getMaterialCode());

            // 从关联的主对象信息中补充字段
            if (materialVO.getWorkOrderMaterialListVO() != null) {
                WorkOrderMaterialListVO workOrderMaterialListVO = materialVO.getWorkOrderMaterialListVO();
                exportDTO.setMaterialListCode(workOrderMaterialListVO.getMaterialListCode());
                exportDTO.setStateName(workOrderMaterialListVO.getStateName());
                exportDTO.setOrderTypeName(workOrderMaterialListVO.getOrderTypeName());
                exportDTO.setBusinessTypeName(workOrderMaterialListVO.getBusinessTypeName());
                exportDTO.setRelateTypeName(workOrderMaterialListVO.getRelateTypeName());
                exportDTO.setRelateNumber(workOrderMaterialListVO.getRelateNumber());
                exportDTO.setRelateMaterialCode(workOrderMaterialListVO.getRelateMaterialCode());
                exportDTO.setRelateQuantity(workOrderMaterialListVO.getRelateQuantity());
                exportDTO.setCreateName(workOrderMaterialListVO.getCreateName());
                exportDTO.setCreateTime(workOrderMaterialListVO.getCreateTime());
                exportDTO.setRemark(workOrderMaterialListVO.getRemark());
                exportDTO.setBusinessUnitCode(workOrderMaterialListVO.getBusinessUnitCode());
                exportDTO.setBusinessUnitName(workOrderMaterialListVO.getBusinessUnitName());

                // 设置生产工单用料清单扩展字段
                exportDTO.setMaterialListExtendFieldOne(workOrderMaterialListVO.getMaterialListExtendFieldOne());
                exportDTO.setMaterialListExtendFieldTwo(workOrderMaterialListVO.getMaterialListExtendFieldTwo());
                exportDTO.setMaterialListExtendFieldThree(workOrderMaterialListVO.getMaterialListExtendFieldThree());
                exportDTO.setMaterialListExtendFieldFour(workOrderMaterialListVO.getMaterialListExtendFieldFour());
                exportDTO.setMaterialListExtendFieldFive(workOrderMaterialListVO.getMaterialListExtendFieldFive());
                exportDTO.setMaterialListExtendFieldSix(workOrderMaterialListVO.getMaterialListExtendFieldSix());
                exportDTO.setMaterialListExtendFieldSeven(workOrderMaterialListVO.getMaterialListExtendFieldSeven());
                exportDTO.setMaterialListExtendFieldEight(workOrderMaterialListVO.getMaterialListExtendFieldEight());
                exportDTO.setMaterialListExtendFieldNine(workOrderMaterialListVO.getMaterialListExtendFieldNine());
                exportDTO.setMaterialListExtendFieldTen(workOrderMaterialListVO.getMaterialListExtendFieldTen());

                // 设置BOM相关字段
                if (workOrderMaterialListVO.getBomVO() != null) {
                    exportDTO.setBomNum(workOrderMaterialListVO.getBomVO().getBomNum());
                    exportDTO.setBomVersion(workOrderMaterialListVO.getBomVO().getVersion());
                }
            }

            // 如果有物料详细信息，设置物料相关字段
            if (materialVO.getMaterialFields() != null) {
                MaterialFieldVO materialEntity = materialVO.getMaterialFields();
                exportDTO.setMaterialName(materialEntity.getName());
                exportDTO.setStandard(materialEntity.getStandard());

                // 设置物料自定义字段
                exportDTO.setCustomFieldOne(materialEntity.getCustomFieldOne());
                exportDTO.setCustomFieldTwo(materialEntity.getCustomFieldTwo());
                exportDTO.setCustomFieldThree(materialEntity.getCustomFieldThree());
                exportDTO.setCustomFieldFour(materialEntity.getCustomFieldFour());
                exportDTO.setCustomFieldFive(materialEntity.getCustomFieldFive());
                exportDTO.setCustomFieldSix(materialEntity.getCustomFieldSix());
                exportDTO.setCustomFieldSeven(materialEntity.getCustomFieldSeven());
                exportDTO.setCustomFieldEight(materialEntity.getCustomFieldEight());
                exportDTO.setCustomFieldNine(materialEntity.getCustomFieldNine());
                exportDTO.setCustomFieldTen(materialEntity.getCustomFieldTen());
                exportDTO.setCustomFieldEleven(materialEntity.getCustomFieldEleven());
            }

            // 设置生产工单用料清单物料相关字段
            exportDTO.setPlanQuantity(materialVO.getPlanQuantity());
            exportDTO.setActualQuantity(materialVO.getActualQuantity());
            exportDTO.setBomNumerator(materialVO.getBomNumerator());
            exportDTO.setBomDenominator(materialVO.getBomDenominator());
            exportDTO.setReferenceQuantity(materialVO.getReferenceQuantity());
            exportDTO.setTotalMaterialIssued(materialVO.getTotalMaterialIssued());
            exportDTO.setReturnQuantity(materialVO.getReturnQuantity());
            exportDTO.setSubTypeName(materialVO.getSubTypeName());
            exportDTO.setReplaceQuantity(materialVO.getReplaceQuantity());
//            exportDTO.setMainMaterialCode(materialVO.getMainMaterialCode());

            // 设置生产工单用料清单物料扩展字段
            exportDTO.setMaterialListMaterialExtendFieldOne(materialVO.getMaterialListMaterialExtendFieldOne());
            exportDTO.setMaterialListMaterialExtendFieldTwo(materialVO.getMaterialListMaterialExtendFieldTwo());
            exportDTO.setMaterialListMaterialExtendFieldThree(materialVO.getMaterialListMaterialExtendFieldThree());
            exportDTO.setMaterialListMaterialExtendFieldFour(materialVO.getMaterialListMaterialExtendFieldFour());
            exportDTO.setMaterialListMaterialExtendFieldFive(materialVO.getMaterialListMaterialExtendFieldFive());
            exportDTO.setMaterialListMaterialExtendFieldSix(materialVO.getMaterialListMaterialExtendFieldSix());
            exportDTO.setMaterialListMaterialExtendFieldSeven(materialVO.getMaterialListMaterialExtendFieldSeven());
            exportDTO.setMaterialListMaterialExtendFieldEight(materialVO.getMaterialListMaterialExtendFieldEight());
            exportDTO.setMaterialListMaterialExtendFieldNine(materialVO.getMaterialListMaterialExtendFieldNine());
            exportDTO.setMaterialListMaterialExtendFieldTen(materialVO.getMaterialListMaterialExtendFieldTen());
        }

        return exportDTO;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        ExportHandler.super.beforePerPage(ctx, param);
    }

    @Override
    public void afterPerPage(List<WorkOrderMaterialListExportDTO> list, ExportContext ctx, DataExportParam param) {
        ExportHandler.super.afterPerPage(list, ctx, param);
    }
}
