package com.yelink.dfs.filter.field.config;

import com.yelink.dfs.filter.model.ProductFlowCodeQueryModel;
import com.yelink.filter.orm.config.FieldConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author Generated
 * @Date 2025/9/6 16:02
 */
@Slf4j
@Component
public class ProductFlowCodeFieldConfig extends NoFieldConfig {

    @Override
    public boolean supports(Class<?> modelClass) {
        return ProductFlowCodeQueryModel.class.equals(modelClass);
    }

    @Override
    public List<FieldConfigService.FormFieldConfigDTO> getFieldConfigs() {
        ArrayList<FieldConfigService.FormFieldConfigDTO> fieldConfigs = new ArrayList<>(Arrays.asList(
                createLocalFieldConfig("productFlowCode", "条码", "productFlowCode"),
                createLocalFieldConfig("state", "状态", "state"),
                createLocalFieldConfig("maintainState", "维修状态", "maintainState"),
                createLocalFieldConfig("qualityState", "质检状态", "qualityState"),
                createLocalFieldConfig("type", "类型", "type"),
                createLocalFieldConfig("relationType", "关联单据类型", "relationType"),
                createLocalFieldConfig("relationNumber", "关联单号", "relationNumber"),
                createLocalFieldConfig("materialName", "物料名称", "materialName"),
                createLocalFieldConfig("materialCode", "物料编码", "materialCode"),
                createLocalFieldConfig("materialType", "物料类型", "materialType"),
                createLocalFieldConfig("version", "版本号", "version"),
                createLocalFieldConfig("createTime", "创建时间", "createTime"),
                createLocalFieldConfig("skuId", "特征参数skuId", "skuId"),
                createLocalFieldConfig("isPrint", "是否已打印", "isPrint"),
                createLocalFieldConfig("batch", "关联批次", "batch"),
                createLocalFieldConfig("supplierCode", "供应商编码", "supplierCode"),
                createLocalFieldConfig("purchaseTime", "采购时间", "purchaseTime"),
                createLocalFieldConfig("customerCode", "客户编号", "customerCode"),
                createLocalFieldConfig("customerName", "客户名称", "customerName"),
                createLocalFieldConfig("customerMaterialCode", "客户物料编码", "customerMaterialCode"),
                createLocalFieldConfig("customerMaterialName", "客户物料名称", "customerMaterialName"),
                createLocalFieldConfig("supplierMaterialCode", "供应商物料编码", "supplierMaterialCode"),
                createLocalFieldConfig("supplierMaterialName", "供应商物料名称", "supplierMaterialName"),
                createLocalFieldConfig("createByName", "创建人", "createBy"),
                createLocalFieldConfig("innerExtendFieldOne", "是否成品入库", "codeExtend.innerExtendFieldOne"),
                createLocalFieldConfig("innerExtendFieldTwo", "入库状态", "codeExtend.innerExtendFieldTwo"),
                createLocalFieldConfig("innerExtendFieldThree", "最新过站工序", "codeExtend.innerExtendFieldThree")
        ));
        // 获取旧物料字段配置
        fieldConfigs.addAll(getOldMaterialFieldConfigs("material"));
        return fieldConfigs;
    }

}
