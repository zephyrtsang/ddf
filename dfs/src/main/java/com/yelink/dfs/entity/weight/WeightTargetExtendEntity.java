package com.yelink.dfs.entity.weight;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @description: 称重统计记录类
 * @author: shuang
 * @time: 2022/7/14
 */
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
public class WeightTargetExtendEntity extends WeightTargetEntity {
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
     * 工单名称
     */
    @ExcelIgnore
    private String workOrderName;
    /**
     * 工单计划时间
     */
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planStartTime;

    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planEndTime;
}
