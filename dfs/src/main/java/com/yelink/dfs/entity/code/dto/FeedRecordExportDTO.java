package com.yelink.dfs.entity.code.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/8/23 16:16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FeedRecordExportDTO {
    
//关联工序,开始时间,产线,物料名称,物料编号,物料码,供应商,操作时间
    /**
     * 工序名称
     */
    @ExcelProperty(value = "关联工序")
    private String produreName;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "开始时间")
    private Date startTime;

    /**
     * 产线名称
     */
    @ExcelProperty(value = "产线")
    private String lineName;


    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称")
    private String materialName;

    /**
     * 关联物料
     */
    @ExcelProperty(value = "物料编号")
    private String relevanceMaterialCode;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料码")
    private String materialCode;

    /**
     * 供应商名称
     */
    @ExcelProperty(value = "供应商")
    private String supplierName;
    
    /**
     * 供应商名称
     */
    @ExcelProperty(value = "操作时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date feedTime;




}
