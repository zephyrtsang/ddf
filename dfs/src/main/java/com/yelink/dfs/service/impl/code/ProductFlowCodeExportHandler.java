package com.yelink.dfs.service.impl.code;

import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.product.dto.ProductFlowCodeSelectDTO;
import com.yelink.dfs.entity.supplier.SupplierEntity;
import com.yelink.dfs.open.v1.supplier.dto.SupplierSelectDTO;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.product.MaterialAttributeListService;
import com.yelink.dfs.service.supplier.SupplierService;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeEntity;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: 流水码记录导出:导出数据最大不能超过100万行
 * @author: shuang
 * @time: 2023/7/3
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class ProductFlowCodeExportHandler implements ExportHandler<List<String>> {


    private final ProductFlowCodeService productFlowCodeService;
    private final MaterialAttributeListService materialAttributeListService;
    private final SupplierService supplierService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ProductFlowCodeSelectDTO selectDTO = (ProductFlowCodeSelectDTO) param.getParameters().get(ProductFlowCodeSelectDTO.class.getName());
        List<List<String>> head = new ArrayList<>();
        head.add(Collections.singletonList("单品码"));
        head.add(Collections.singletonList("单品类型"));
        head.add(Collections.singletonList("物料编码"));
        head.add(Collections.singletonList("物料名称"));
        head.add(Collections.singletonList("物料分类"));
        head.add(Collections.singletonList("关联单据号"));
        head.add(Collections.singletonList("供应商编码"));
        head.add(Collections.singletonList("供应商名称"));
        head.add(Collections.singletonList("采购时间"));
        if (selectDTO.getMaterialType() != null) {
            List<MaterialAttributeEntity> materialAttributeEntities = materialAttributeListService.listByMaterialType(selectDTO.getMaterialType());
            for (MaterialAttributeEntity materialAttributeEntity : materialAttributeEntities) {
                head.add(Collections.singletonList(materialAttributeEntity.getAttributeName()));
            }
        }
        head.add(Collections.singletonList("创建人"));
        head.add(Collections.singletonList("创建时间"));
        ExportContext context = (ExportContext) ctx;
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        commonService.initExcelContext(selectDTO.getTemplateId(), selectDTO.getTemplateSheetName(), cleanSheetNames, context, head, null);
        //此处的sheetNo会被覆盖，为了兼容一个文件多sheet导出
        //WriteSheet sheet = EasyExcelFactory.writerSheet(0, "数据列表").head(head).build();
        //context.setWriteSheet(sheet);
    }

    @Override
    public ExportPage<List<String>> exportData(int startPage, int limit, DataExportParam param) {
        ProductFlowCodeSelectDTO productFlowCodeSelectDTO = (ProductFlowCodeSelectDTO) param.getParameters().get(ProductFlowCodeSelectDTO.class.getName());
        productFlowCodeSelectDTO.setLimit(limit);
        IPage<ProductFlowCodeEntity> page = productFlowCodeService.exportList(productFlowCodeSelectDTO);
        ExportPage<List<String>> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        List<MaterialAttributeEntity> materialAttributeEntities = new ArrayList<>();
        if (productFlowCodeSelectDTO.getMaterialType() != null) {
            materialAttributeEntities = materialAttributeListService.listByMaterialType(productFlowCodeSelectDTO.getMaterialType());
        }
        List<List<String>> resultList = new ArrayList<>();

        Map<String, SupplierEntity> supplierMap = new HashMap<>();
        // 查询供应商相关信息
        List<String> supplierCodes = page.getRecords().stream().map(ProductFlowCodeEntity::getSupplierCode).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(supplierCodes)) {
            Page<SupplierEntity> supplierPage = supplierService.supplierOpenPage(SupplierSelectDTO.builder().fullCodes(supplierCodes).build());
            if (!CollectionUtils.isEmpty(supplierPage.getRecords())) {
                supplierMap = supplierPage.getRecords().stream().collect(Collectors.toMap(SupplierEntity::getCode, o -> o));
            }
        }

        for (ProductFlowCodeEntity productFlowCodeEntity : page.getRecords()) {
            List<String> stringList = new ArrayList<>();
            stringList.add(productFlowCodeEntity.getProductFlowCode());
            stringList.add(ProductFlowCodeTypeEnum.getNameByCode(productFlowCodeEntity.getType()));
            stringList.add(productFlowCodeEntity.getMaterialCode());
            stringList.add(productFlowCodeEntity.getMaterialName());
            stringList.add(productFlowCodeEntity.getMaterialTypeName());
            stringList.add(productFlowCodeEntity.getRelationNumber());
            stringList.add(productFlowCodeEntity.getSupplierCode());

            // 设置供应商相关信息
            SupplierEntity supplierEntity = supplierMap.get(productFlowCodeEntity.getSupplierCode());
            stringList.add(Objects.isNull(supplierEntity) ? null : supplierEntity.getName());
            stringList.add(DateUtil.dateTimeStr(productFlowCodeEntity.getPurchaseTime()));
            Map<String, String> targetMap = productFlowCodeEntity.getTargetMap();
            //按顺序动态导出
            for (MaterialAttributeEntity materialAttributeEntity : materialAttributeEntities) {
                String targetValue = targetMap == null ? null : targetMap.get(materialAttributeEntity.getAttributeCode());
                stringList.add(StringUtils.isBlank(targetValue) ? null : targetValue);
            }
            stringList.add(productFlowCodeEntity.getCreateByNickName());
            stringList.add(DateUtil.format(productFlowCodeEntity.getCreateTime(), DateUtil.DATETIME_FORMAT));
            resultList.add(stringList);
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
