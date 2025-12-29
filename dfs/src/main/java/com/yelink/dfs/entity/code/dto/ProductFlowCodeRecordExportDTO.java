package com.yelink.dfs.entity.code.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordExtendEntity;
import com.yelink.dfscommon.utils.converter.AddOrDelBooleanConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2024/6/25 9:48
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeRecordExportDTO {

    @ExcelProperty("流水码")
    private String productFlowCode;

    /**
     * 关联单号
     */
    @ExcelProperty("生产工单号")
    private String relationNumber;
    /**
     * 生产订单编号
     */
    @ExcelProperty("生产订单编号")
    private String productOrderNumber;
    /**
     * 销售订单编号
     */
    @ExcelProperty("销售订单编号")
    private String saleOrderNumber;
    /**
     * 类型名称
     */
    @ExcelProperty("类型")
    private String typeName;
    /**
     * 物料编码
     */
    @ExcelProperty("物料编码")
    private String materialCode;
    /**
     * 物料名称
     */
    @ExcelProperty("物料名称")
    private String materialName;
    /**
     * 产线名称
     */
    @ExcelProperty("制造单元名称")
    private String lineName;
    /**
     * 工位名称
     */
    @ExcelProperty("工位名称")
    private String facName;
    /**
     * 工序名称
     */
    @ExcelProperty("工序名称")
    private String procedureName;

    @ExcelProperty("工作中心")
    private String workCenterName;
    /**
     * 上报人名称
     */
    @ExcelProperty("操作人")
    private String reportByName;
    /**
     * 状态名称
     */
    @ExcelProperty("状态")
    private String stateName;
    /**
     * 上报时间
     */
    @ExcelProperty("上报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;
    /**
     * 版本号
     */
    @ExcelProperty("版本")
    private Integer version;

    @ExcelProperty("关联批次")
    private String batch;


    @ExcelProperty(value = "是否补录", converter = AddOrDelBooleanConverter.class)
    private Boolean supplementaryReport;

    public static ProductFlowCodeRecordExportDTO convertTo(ProductFlowCodeRecordEntity entity) {
        ProductFlowCodeRecordExtendEntity extendEntity = entity.getCodeRecordExtendEntity() != null ? entity.getCodeRecordExtendEntity() : new ProductFlowCodeRecordExtendEntity();
        return ProductFlowCodeRecordExportDTO.builder()
                .productFlowCode(entity.getProductFlowCode())
                .relationNumber(entity.getRelationNumber())
                .productOrderNumber(entity.getProductOrderNumber())
                .saleOrderNumber(entity.getSaleOrderNumber())
                .typeName(entity.getTypeName())
                .materialCode(entity.getMaterialCode())
                .materialName(entity.getMaterialName())
                .lineName(entity.getLineName())
                .facName(entity.getFacName())
                .procedureName(entity.getProdureName())
                .workCenterName(entity.getWorkCenterName())
                .reportByName(entity.getReportByName())
                .stateName(entity.getStateName())
                .reportTime(entity.getReportTime())
                .version(entity.getVersion())
                .batch(entity.getBatch())
                .supplementaryReport(extendEntity.getSupplementaryReport())
                .build();
    }

}
