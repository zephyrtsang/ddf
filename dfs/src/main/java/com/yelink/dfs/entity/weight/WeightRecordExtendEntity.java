package com.yelink.dfs.entity.weight;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * @description: 上料记录以及关联的工单信息
 * @author: shuang
 * @time: 2022/7/15
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class WeightRecordExtendEntity extends WeightRecordEntity {


    private static final long serialVersionUID = 1L;
    /**
     * 产品名称
     */
    @ExcelProperty(value = "产品名称")
    private String productName;

    /**
     * 产品编码
     */
    @ExcelProperty(value = "产品编码")
    private String productCode;

    /**
     * 计划数量
     */
    @ExcelProperty(value = "计划数量")
    private Double planQuantity;

    /**
     * 完成数量
     */
    @ExcelProperty(value = "完成数量")
    private Double finishCount;

    /**
     * 不良/不合格数量
     */
    @ExcelProperty(value = "不良数量")
    private Double unqualified;

    /**
     * 创建人姓名
     */
    @ExcelProperty(value = "上报人")
    private String createByName;

    /**
     * 更新人姓名
     */
    @ExcelIgnore
    private String updateByName;

}

