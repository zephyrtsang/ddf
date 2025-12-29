package com.yelink.dfs.filter.field.config;

import com.yelink.dfs.filter.model.AttendanceRecordQueryModel;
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
public class AttendanceRecordFieldConfig extends NoFieldConfig {

    @Override
    public boolean supports(Class<?> modelClass) {
        return AttendanceRecordQueryModel.class.equals(modelClass);
    }

    @Override
    public List<FieldConfigService.FormFieldConfigDTO> getFieldConfigs() {
        return new ArrayList<>(Arrays.asList(
                createLocalFieldConfig("userName", "用户名", "attendance.user.userName"),
                createLocalFieldConfig("nickName", "姓名", "attendance.user.nickName"),
                createLocalFieldConfig("startRecordTime", "上机时间", "startRecordTime"),
                createLocalFieldConfig("endRecordTime", "下机时间", "endRecordTime"),
                createLocalFieldConfig("submitterName", "提交人", "createBy"),
                createLocalFieldConfig("submitTime", "提交时间", "createTime"),
                createLocalFieldConfig("workOrderNumber", "生产工单号", "attendance.workOrderNumber"),
                createLocalFieldConfig("productOrderNumber", "生产订单号", "attendance.workOrder.productOrderNumber"),
                createLocalFieldConfig("saleOrderNumber", "销售订单号", "attendance.workOrder.saleOrderNumber"),
                createLocalFieldConfig("materialName", "产品名称", "attendance.workOrder.material.name"),
                createLocalFieldConfig("materialCode", "产品编码", "attendance.workOrder.materialCode"),
                createLocalFieldConfig("craftProcedureName", "工序名称", "attendance.workOrder.procedureDef"),
                createLocalFieldConfig("workCenterName", "工作中心", "attendance.workOrder.workCenter"),
                createLocalFieldConfig("productionBasicUnitName", "生产基本单元", "attendance.workOrder.productionBasicUnitName")
        ));
    }
}
