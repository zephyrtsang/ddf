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
public class FlowCodeRecordExportDTO {
    

    /**
     * 生产流水码
     */
    @ExcelProperty(value = "流水码")
    private String productFlowCode;

    /**
     * 类型名称
     */
    @ExcelProperty(value = "类型")
    private String typeName;

    /**
     * 关联单号
     */
    @ExcelProperty(value = "生产工单")
    private String relationNumber;

    /**
     * 生产订单编号
     */
    @ExcelProperty(value = "生产订单")
    private String productOrderNumber;
    
    /**
     * 物料编码
     */
    @ExcelProperty(value = "产品编号")
    private String materialCode;
    
    /**
     * 物料名称
     */
    @ExcelProperty(value = "产品名称")
    private String materialName;
    
    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称")
    private String produreName;

    /**
     * 工序备注
     */
    @ExcelProperty(value = "工序备注")
    private String produreRemark;

    /**
     * 产线名称
     */
    @ExcelProperty(value = "制造单元")
    private String lineName;
    
    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "开始时间")
    private Date startTime;

    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "结束时间")
    private Date endTime;
    
    /**
     * 上报人
     */
    @ExcelProperty(value = "操作员")
    private String reportBy;



}
