package com.yelink.dfs.service.statement.impl;

import com.alibaba.fastjson.JSON;
import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.yelink.dfs.entity.statement.dto.SaleOrderExportDTO;
import com.yelink.dfs.open.v1.aksk.ams.ExtSaleOrderInterface;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ams.ShowTypeEnum;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderSelectOpenDTO;
import com.yelink.dfscommon.entity.ams.SaleOrderMaterialEntity;
import com.yelink.dfscommon.entity.ams.dto.SaleOrderVO;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.pojo.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 销售订单导出
 *
 * @author sunwu
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class SaleOrderExportHandler implements ExportHandler<SaleOrderExportDTO> {

    private final ExtSaleOrderInterface extSaleOrderInterface;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;

        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("saleOrder");
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        String templateFileUrl = (String) param.getParameters().get("templateFileUrl");
        if (StringUtils.isNotBlank(templateFileUrl)) {
            // 模板文件是一个url地址
            commonService.initExcelContext(templateFileUrl, templateSheetName, cleanSheetNames, context, SaleOrderExportDTO.class, null);
        } else {
            commonService.initExcelContext(templateId,templateSheetName, cleanSheetNames, context, SaleOrderExportDTO.class, null);
        }
    }

    @Override
    public ExportPage<SaleOrderExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        String filterFieldValue = (String)param.getParameters().get(this.getClass().getName());
        SaleOrderSelectOpenDTO selectDTO = StringUtils.isEmpty(filterFieldValue) ? new SaleOrderSelectOpenDTO() : JSON.parseObject(filterFieldValue, SaleOrderSelectOpenDTO.class);
        // 前端传的是用逗号拼接的字符串,这里要转一下
        if (CollectionUtils.isNotEmpty(selectDTO.getCustomerCodes())) {
            selectDTO.setCustomerCodes(Arrays.asList(selectDTO.getCustomerCodes().get(0).split(Constants.SEP)));
        }
        selectDTO.setCurrent(startPage);
        selectDTO.setSize(limit);
        selectDTO.setShowType(ShowTypeEnum.MATERIAL.getType());
        PageResult<SaleOrderVO> page = extSaleOrderInterface.getPage(selectDTO);

        List<SaleOrderExportDTO> exportList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(page.getRecords())) {
            exportList = page.getRecords().stream().map((SaleOrderVO orderEntity) -> {
                SaleOrderMaterialEntity saleOrderMaterial = orderEntity.getSaleOrderMaterial();
                MaterialEntity materialFields = saleOrderMaterial.getMaterialFields() != null ? saleOrderMaterial.getMaterialFields() : new MaterialEntity();
                return SaleOrderExportDTO.convertToSaleOrderExportDTO(orderEntity, saleOrderMaterial, materialFields);
            }).collect(Collectors.toList());
        }
        ExportPage<SaleOrderExportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(exportList);
        return result;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<SaleOrderExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}
