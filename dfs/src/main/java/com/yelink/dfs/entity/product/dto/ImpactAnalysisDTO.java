package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @Description 工艺数据分析返回dto
 * @Date 2023/2/1 16:05
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ImpactAnalysisDTO {

    /**
     * 单据类型
     */
    @ExcelProperty(value = "单据类型")
    private String orderType;

    /**
     * 单据编号
     */
    @ExcelProperty(value = "单据编号")
    private String orderCode;

    /**
     * 单据状态
     */
    @ExcelProperty(value = "单据状态")
    private String orderStateName;

    /**
     * 工序编码
     */
    @ExcelProperty(value = "工序编码")
    private String procedureCode;

    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称")
    private String procedureName;

}
