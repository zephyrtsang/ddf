package com.yelink.dfs.controller.product;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.yelink.dfs.entity.product.dto.DetailBomExportDTO;
import com.yelink.dfs.entity.product.dto.SimpleBomExportDTO;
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
 * @date 2025/10/17 16:21
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class BomSimpleExportV2Handler implements ExportHandler<SimpleBomExportDTO> {

    public static final ExcelExportFormEnum EXPORT_FORM =  ExcelExportFormEnum.BOM;

    private final BomSearchHandler bomSearchHandler;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final long EXPORT_MAX_ROWS = 1000000;

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        BomExportReq bomExportReq = (BomExportReq) param.getParameters().get(BomExportReq.class.getName());
        ExportContext context = (ExportContext) ctx;
        String templateSheetName = (String) param.getParameters().get("bom");
        commonService.initExcelContext(bomExportReq.getTemplateId(), templateSheetName, templateSheetName, context, SimpleBomExportDTO.class, EXPORT_FORM.getFullPathCode());
    }

    @Override
    public ExportPage<SimpleBomExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        QueryDTO<?> queryDTO = (QueryDTO<?>) param.getParameters().get(QueryDTO.class.getName());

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


        // 查询多级bom数据


        // 转换为导出DTO
        List<SimpleBomExportDTO> list = convertToExportDTO(webPageResult.getRecords());

        ExportPage<SimpleBomExportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(webPageResult.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(list);
        return result;
    }

    /**
     * 转换为导出DTO 直接将BomDetailVO列表转换为DetailBomExportDTO列表
     */
    private List<SimpleBomExportDTO> convertToExportDTO(List<BomDetailVO> vos) {
        if (CollectionUtils.isEmpty(vos)) {
            return List.of();
        }

        List<SimpleBomExportDTO> result = new ArrayList<>();

        for (BomDetailVO detailVO : vos) {
            SimpleBomExportDTO exportDTO = convertOrderToExportDTO(detailVO);
            result.add(exportDTO);
        }

        return result;
    }

    /**
     * 将BomDetailVO列表转换为DetailBomExportDTO
     */
    private SimpleBomExportDTO convertOrderToExportDTO(BomDetailVO detailVO) {
        SimpleBomExportDTO exportDTO = JacksonUtil.convertObject(detailVO, SimpleBomExportDTO.class);

        if (exportDTO != null ) {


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
    public void afterPerPage(List<SimpleBomExportDTO> list, ExportContext ctx, DataExportParam param) {
        ExportHandler.super.afterPerPage(list, ctx, param);
    }
}
