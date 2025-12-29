package com.yelink.dfs.entity.trace;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FeedingInfoExcelDTO {

    /**
     * 产线id
     */
    @ExcelProperty(value = "产线名称")
    private String lineName;

    /**
     * 工位id
     */
    @ExcelProperty(value = "工位名称")
    private String facName;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编号")
    private String materialCode;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称")
    private String materialName;

    /**
     * 物料数量
     */
    @ExcelProperty(value = "数量")
    private Double materialNum;

    /**
     * 批次号
     */
    @ExcelProperty(value = "批次号")
    private String batchNumber;

    /**
     * 供应商名称
     */
    @ExcelProperty(value = "供应商名称")
    private String supplierName;

    /**
     * 上料时间
     */
    @ExcelProperty(value = "上料时间")
    private Date feedTime;


}
