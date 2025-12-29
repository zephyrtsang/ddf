package com.yelink.dfs.service.impl.code;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportException;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.mongodb.OperatorEnum;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.dto.CodeRelevanceDTO;
import com.yelink.dfs.entity.code.dto.CodeTypeDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.ProductFlowCodeSelectDTO;
import com.yelink.dfs.entity.product.dto.RelevanceSelectDTO;
import com.yelink.dfs.open.v1.mongodb.dto.ConditionDTO;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.mongodb.MongodbService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 流水码记录导出:导出数据最大不能超过100万行
 * @author: shuang
 * @time: 2023/7/3
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class ProductFlowCodeRelevanceExportHandler implements ExportHandler<List<String>> {


    private final ProductFlowCodeService productFlowCodeService;
    private final MongodbService mongodbService;
    private final MaterialService materialService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        RelevanceSelectDTO relevanceSelectDTO = (RelevanceSelectDTO) param.getParameters().get(RelevanceSelectDTO.class.getName());

        List<List<String>> head = new ArrayList<>();
        MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(relevanceSelectDTO.getMaterialCode());
        if (materialEntity == null) {
            throw new ExportException("导出主物料不存在");
        }
        head.add(Collections.singletonList(materialEntity.getName()));
        List<String> relevanceMaterialCodes = Arrays.asList(relevanceSelectDTO.getRelevanceMaterialCodes().split(Constants.SEP));
        List<String> relevanceMaterialNames = materialService.lambdaQuery().in(MaterialEntity::getCode, relevanceMaterialCodes).list()
                .stream().map(MaterialEntity::getName).collect(Collectors.toList());
        if (relevanceMaterialCodes.size() != relevanceMaterialNames.size()) {
            throw new ExportException("关联导出项错误，存在错误的物料编码");
        }
        for (String materialName : relevanceMaterialNames) {
            head.add(Collections.singletonList(materialName));
        }
        ExportContext context = (ExportContext) ctx;
        //此处的sheetNo会被覆盖，为了兼容一个文件多sheet导出
        WriteSheet sheet = EasyExcelFactory.writerSheet(0, "条码关联关系").head(head).build();
        context.setWriteSheet(sheet);
    }

    @Override
    public ExportPage<List<String>> exportData(int startPage, int limit, DataExportParam param) {
        RelevanceSelectDTO relevanceSelectDTO = (RelevanceSelectDTO) param.getParameters().get(RelevanceSelectDTO.class.getName());
        ProductFlowCodeSelectDTO productFlowCodeSelectDTO = ProductFlowCodeSelectDTO.builder()
                .materialCode(relevanceSelectDTO.getMaterialCode())
                .relationType(relevanceSelectDTO.getRelationType())
                .workOrder(relevanceSelectDTO.getRelationNumber())
                .productTimeStart(relevanceSelectDTO.getProductTimeStart())
                .productTimeEnd(relevanceSelectDTO.getProductTimeEnd()).build();
        productFlowCodeSelectDTO.setLimit(limit);
        IPage<ProductFlowCodeEntity> page = productFlowCodeService.exportList(productFlowCodeSelectDTO);
        ExportPage<List<String>> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        List<List<String>> resultList = new ArrayList<>();
        for (ProductFlowCodeEntity productFlowCodeEntity : page.getRecords()) {
            //在mongodb添加关联关系
            ConditionDTO conditionDTO = ConditionDTO.builder()
                    .field("target.code").operator(OperatorEnum.is.name()).value(productFlowCodeEntity.getProductFlowCode()).build();
            List<ConditionDTO> conditionlist = new ArrayList<>();
            conditionlist.add(conditionDTO);

            //单品关联属性
            Page mgPage = mongodbService.page(conditionlist, null, "dfs_code_relevance", null, null);
            List<CodeRelevanceDTO> codeRelevanceDTOList = JSONObject.parseArray(JSON.toJSONString(mgPage.getRecords()), CodeRelevanceDTO.class);
            for (CodeRelevanceDTO codeRelevanceDTO : codeRelevanceDTOList) {
                Map<String, String> codeMap = codeRelevanceDTO.getTarget().stream().collect(Collectors.toMap(CodeTypeDTO::getType, CodeTypeDTO::getCode,
                        (existingValue, newValue) -> existingValue));
                List<String> stringList = new ArrayList<>();
                stringList.add(productFlowCodeEntity.getProductFlowCode());
                String[] relevanceMaterialCodes = relevanceSelectDTO.getRelevanceMaterialCodes().split(Constants.SEP);
                for (String relevanceMaterialCode : relevanceMaterialCodes) {
                    stringList.add(codeMap.get(relevanceMaterialCode));
                }
                resultList.add(stringList);
            }
        }
        result.setRecords(resultList);
        return result;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<List<String>> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}
