package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 生产工单和物料信息
 *
 * @author yangyang
 * @Date 2021/10/11 21:02
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CodeRecordExportDTO {


    /**
     * 生产流水码
     */
    @ExcelProperty(value = "流水码")
    private String productFlowCode;

    /**
     * 关联单号
     */
    @ExcelProperty(value = "生产工单号")
    private String relationNumber;

    /**
     * 生产订单编号
     */
    @ExcelProperty(value = "生产订单编号")
    private String productOrderNumber;

    /**
     * 销售订单号
     */
    @ExcelProperty(value = "销售订单号")
    private String saleOrderNumber;

    /**
     * 客户名称
     */
    @ExcelProperty(value = "客户名称")
    private String customer;

    /**
     * 类型名称
     */
    @ExcelProperty(value = "类型名称")
    private String typeName;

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
     * 产线名称
     */
    @ExcelProperty(value = "制造单元名称")
    private String lineName;

    /**
     * 工位名称
     */
    @ExcelProperty(value = "工位名称")
    private String facName;

    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称")
    private String produreName;


    /**
     * 上报时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "上报时间")
    private Date reportTime;


    public static CodeRecordExportDTO convertToExportDTO(ProductFlowCodeRecordDTO productFlowCodeRecord) {
        return CodeRecordExportDTO.builder()
                .productFlowCode(productFlowCodeRecord.getProductFlowCode())
                .relationNumber(productFlowCodeRecord.getRelationNumber())
                .productOrderNumber(productFlowCodeRecord.getProductOrderNumber())
                .saleOrderNumber(productFlowCodeRecord.getSaleOrderNumber())
                .customer(productFlowCodeRecord.getCustomer())
                .typeName(productFlowCodeRecord.getTypeName())
                .materialCode(productFlowCodeRecord.getMaterialCode())
                .materialName(productFlowCodeRecord.getMaterialName())
                .lineName(productFlowCodeRecord.getLineName())
                .facName(productFlowCodeRecord.getFacName())
                .produreName(productFlowCodeRecord.getProdureName())
                .reportTime(productFlowCodeRecord.getReportTime())
                .build();
    }
}
