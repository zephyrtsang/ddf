package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2022/6/20 14:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductionLineExportDTO {
    // 制造单元名称	制造单元编号	制造单元类型	工作中心	负责人姓名	手机号

    @ExcelProperty(value = "制造单元名称")
    private String name;

    @ExcelProperty(value = "制造单元编号")
    private String productionLineCode;

    @ExcelProperty(value = "制造单元类型")
    public String modelName;

    @ExcelProperty(value = "工作中心")
    private String workCenterName;

    @ExcelProperty(value = "负责人姓名")
    private String magNickname;

    @ExcelProperty(value = "手机号")
    private String magPhone;


    public static ProductionLineExportDTO convertToExportDTO(ProductionLineEntity productionLine) {
        return ProductionLineExportDTO.builder()
                .name(productionLine.getName())
                .productionLineCode(productionLine.getProductionLineCode())
                .modelName(productionLine.getModelName())
                .workCenterName(productionLine.getWorkCenterName())
                .magNickname(productionLine.getMagNickname())
                .magPhone(productionLine.getMagPhone())
                .build();
    }
}
