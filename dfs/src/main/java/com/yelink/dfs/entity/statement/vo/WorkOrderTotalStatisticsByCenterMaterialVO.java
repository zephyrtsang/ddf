package com.yelink.dfs.entity.statement.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderTotalStatisticsByCenterMaterialVO {

    /**
     * 统计时间
     */
    @ExcelProperty("统计时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    @ExcelIgnore
    private Integer workCenterId;

    @ExcelProperty(value = "工作中心")
    private String workCenterName;

    @ExcelProperty(value = "产品编码")
    private String materialCode;

    @ExcelProperty(value = "产品名称")
    private String materialName;

    @ExcelProperty("生产工单数量")
    private Double workOrderQuantity;


    @ExcelProperty("生产数量")
    private Double produceQuantity;

    /**
     * 不合格数
     */
    @ExcelProperty("不合格数")
    private Double unqualifiedQuantity;

    /**
     * 合格率
     */
    @ExcelProperty("工时")
    private Double actualWorkingHour;
}
