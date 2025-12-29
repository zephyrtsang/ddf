package com.yelink.dfs.controller.product;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.dto.DetailBomExportDTO;
import com.yelink.dfs.filter.search.impl.BomSearchHandler;
import com.yelink.dfs.open.v2.bom.dto.BomExportReq;
import com.yelink.dfs.open.v2.bom.vo.BomDetailVO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfscommon.constant.ExcelExportFormEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * @author xuxinyu
 * @date 2025/10/17 10:15
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class BomDetailExportV2Handler implements ExportHandler<DetailBomExportDTO> {

    public static final ExcelExportFormEnum EXPORT_FORM =  ExcelExportFormEnum.BOM;

    private final BomSearchHandler bomSearchHandler;
    private final CommonService commonService;
    private final BomService bomService;


    /**
     * 导出数据最大不能超过100万行
     */
    public static final long EXPORT_MAX_ROWS = 1000000;

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        BomExportReq bomExportReq = (BomExportReq) param.getParameters().get(BomExportReq.class.getName());
        ExportContext context = (ExportContext) ctx;
        String templateSheetName = (String) param.getParameters().get("bom");
        commonService.initExcelContext(bomExportReq.getTemplateId(), templateSheetName, templateSheetName, context, DetailBomExportDTO.class, EXPORT_FORM.getFullPathCode());
    }

    @Override
    public ExportPage<DetailBomExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        BomExportReq queryDTO = (BomExportReq) param.getParameters().get(QueryDTO.class.getName());

        // 设置分页参数
        queryDTO.setCurrent(startPage);
        queryDTO.setSize(limit);

        // 确保查询包含物料信息
        if (queryDTO.getQueryAddition() == null) {
            queryDTO.setQueryAddition(new ArrayList<>());
        }
        if (!queryDTO.getQueryAddition().contains("materialFields")) {
            queryDTO.getQueryAddition().add("materialFields");
        }

        // 获取数据
        WebPageResult<BomDetailVO> webPageResult = bomSearchHandler.webSearchRead(queryDTO);

        // 先将查询结果转换为BomEntity（无论是否查询多级BOM都需要这个基础数据）
        List<BomEntity> baseBomEntities = JacksonUtil.convertArray(webPageResult.getRecords(), BomEntity.class);

        List<BomEntity> multiBomList;
        // 查询多级bom数据
        if (Boolean.TRUE.equals(queryDTO.getExportMultiLevelBom())) {
            // 需要多级BOM：进行BOM层级展开
            multiBomList = bomService.getMultiLevelBom2(webPageResult.getRecords());
        } else {
            // 不需要多级BOM：直接使用当前BOM数据，但仍需获取子物料信息
            multiBomList = baseBomEntities;
        }

        List<DetailBomExportDTO> list = bomService.convertToDetailBomExportDTO(multiBomList, queryDTO.getExportReplaceMaterial());

        // 转换为导出DTO
        //List<DetailBomExportDTO> list = convertToExportDTO(webPageResult.getRecords());

        ExportPage<DetailBomExportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(webPageResult.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(list);
        return result;
    }

    /**
     * 转换为导出DTO 直接将BomDetailVO列表转换为DetailBomExportDTO列表
     */
    private List<DetailBomExportDTO> convertToExportDTO(List<BomDetailVO> vos) {
        if (CollectionUtils.isEmpty(vos)) {
            return List.of();
        }

        List<DetailBomExportDTO> result = new ArrayList<>();

        for (BomDetailVO detailVO : vos) {
            DetailBomExportDTO exportDTO = convertOrderToExportDTO(detailVO);
            result.add(exportDTO);
        }

        return result;
    }

    /**
     * 将BomDetailVO列表转换为DetailBomExportDTO
     */
    private DetailBomExportDTO convertOrderToExportDTO(BomDetailVO detailVO) {
        DetailBomExportDTO exportDTO = JacksonUtil.convertObject(detailVO, DetailBomExportDTO.class);

        if (exportDTO != null ) {
            // 清除可能错误映射的字段
            exportDTO.setAuxiliaryAttrValues(null);

            // 正确设置sku名称
            if (detailVO.getSkuEntity() != null) {
                exportDTO.setAuxiliaryAttrValues(detailVO.getSkuEntity().getSkuName());
            }

            // 正确设置物料编码
            exportDTO.setMaterialCode(detailVO.getCode());

            // 正确设置物料名称
            if (detailVO.getMaterialFields() != null) {
                exportDTO.setMaterialName(detailVO.getMaterialFields().getName());
            }


        }

        return exportDTO;
    }

    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        ExportHandler.super.beforePerPage(ctx, param);
    }

    @Override
    public void afterPerPage(List<DetailBomExportDTO> list, ExportContext ctx, DataExportParam param) {
        ExportHandler.super.afterPerPage(list, ctx, param);
    }
}
