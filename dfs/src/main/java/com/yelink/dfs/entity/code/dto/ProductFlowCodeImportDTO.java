package com.yelink.dfs.entity.code.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yangyang
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeImportDTO {


    /**
     * 生产流水码
     */
    @ExcelProperty(value = "序列号")
    private String productFlowCode;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String stateName;


    /**
     * 关联单号
     */
    @ExcelProperty(value = "关联单号")
    private String relationNumber;

    /**
     * 工序过站状态
     */
    @ExcelProperty("工序过站状态")
    private String recordStateName;
    /**
     * 维修状态
     */
    @ExcelProperty("维修状态")
    private String maintainStateName;


    /**
     * 质检状态
     */
    @ExcelProperty("质检状态")
    private String qualityStateName;

    /**
     * 关联条码
     */
    @ExcelProperty("关联条码")
    private String codeRelevance;

    /**
     * 创建人
     */
    @ExcelProperty(value = "创建人")
    private String createByNickName;


    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


}
