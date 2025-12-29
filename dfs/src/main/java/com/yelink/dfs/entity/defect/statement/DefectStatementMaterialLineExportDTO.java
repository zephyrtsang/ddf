package com.yelink.dfs.entity.defect.statement;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 *
 * @author yangyang
 * @Date 2021/10/11 21:02
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefectStatementMaterialLineExportDTO {
    /**
     * 物料编码
     */
    @ExcelProperty(value = "产品编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "产品名称")
    private String materialName;

    /**
     * 产线名称
     */
    @ExcelProperty(value = "产线")
    private String lineName;

    /**
     * 不良数量
     */
    @ExcelProperty(value = "不良数")
    private Double unqualifiedQuantity;


}
