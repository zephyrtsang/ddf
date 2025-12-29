package com.yelink.dfs.entity.order.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/2/20 14:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderTraceBarcodeVO {
    /**
     * 成品码
     */
    @ExcelProperty(value = "成品码")
    private String barcode;

    /**
     * 投入工位ID
     */
    @ExcelIgnore
    private Integer inputFid;

    /**
     * 投入工位名称
     */
    @ExcelProperty(value = "投入工位")
    private String inputFname;

    /**
     * 投入时间
     */
    @ExcelProperty(value = "投入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date inputTime;

    /**
     * 产出工位ID
     */
    @ExcelIgnore
    private Integer produceFid;

    /**
     * 产出工位名称
     */
    @ExcelProperty(value = "产出工位")
    private String produceFname;

    /**
     * 产出时间
     */
    @ExcelProperty(value = "产出时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date produceTime;

}
