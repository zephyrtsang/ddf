package com.yelink.dfs.filter.field.config;

import com.yelink.dfs.filter.model.ProcedureInspectRecordQueryModel;
import com.yelink.filter.orm.config.FieldConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author zhenghengqiu
 * @Date 2025/9/6 16:02
 */
@Slf4j
@Component
public class ProcedureInspectRecordFieldConfig extends NoFieldConfig {

    @Override
    public boolean supports(Class<?> modelClass) {
        return ProcedureInspectRecordQueryModel.class.equals(modelClass);
    }

    @Override
    public List<FieldConfigService.FormFieldConfigDTO> getFieldConfigs() {
        ArrayList<FieldConfigService.FormFieldConfigDTO> fieldConfigs = new ArrayList<>(Arrays.asList(
                createLocalFieldConfig("recordCode", "记录号", "recordCode"),
                createLocalFieldConfig("flowCode", "流水号", "flowCode"),
                createLocalFieldConfig("workOrderNumber", "生产工单号", "workOrderNumber"),
                createLocalFieldConfig("procedureName", "工序名称", "procedureDef"),
                createLocalFieldConfig("inspectionName", "工序检验项", "inspectCode"),
                createLocalFieldConfig("inspectValue", "检验项实际值", "inspectValue"),
                createLocalFieldConfig("groupCode", "检验项目组", "recordInspection.groupCode"),
                createLocalFieldConfig("sampleNumber", "样次号", "sampleNumber"),
                createLocalFieldConfig("workCenterName", "工作中心", "workOrder.workCenter"),
                createLocalFieldConfig("productionBasicUnitName", "基本生产单元", "workOrder.productionBasicUnitName"),
                createLocalFieldConfig("productOrderNumber", "生产订单", "workOrder.productOrderNumber"),
                createLocalFieldConfig("saleOrderNumber", "销售订单", "workOrder.saleOrderNumber"),
                createLocalFieldConfig("customerCode", "客户编码", "workOrder.customer.customerCode"),
                createLocalFieldConfig("customerName", "客户名称", "workOrder.customer.customerName"),
                createLocalFieldConfig("reporterName", "上报人", "reporter"),
                createLocalFieldConfig("reportTime", "上报时间", "reportTime"),
                createLocalFieldConfig("code", "物料编码", "material.code"),
                createLocalFieldConfig("name", "物料名称", "material.name")
        ));
        // 获取旧物料字段配置
        fieldConfigs.addAll(getOldMaterialFieldConfigs("material"));
        return fieldConfigs;
    }

}
