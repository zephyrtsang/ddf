package com.yelink.dfs.entity.defect.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2024/3/4 15:04
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefectDistributionVO {
    /**
     * 记录日期
     */
    @ExcelProperty(value = "日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称")
    private String materialName;

    /**
     * 不良类型编号
     */
    @ExcelProperty(value = "不良类型编号")
    private String defectTypeCode;
    /**
     * 不良类型名称
     */
    @ExcelProperty(value = "不良类型名称")
    private String defectTypeName;

    /**
     * 不良项id
     */
    @ExcelIgnore
    private Integer defectId;
    /**
     * 不良项名称
     */
    @ExcelProperty(value = "不良项名称")
    private String defectName;

    /**
     * 不良项记录数量: 流水码不去重
     */
    @ExcelProperty(value = "不良项记录数量")
    private Double unqualifiedRecordItemQuantity;

}
