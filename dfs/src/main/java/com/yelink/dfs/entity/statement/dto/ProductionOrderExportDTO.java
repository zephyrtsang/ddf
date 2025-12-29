package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.dfs.order.OrderStateEnum;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderMaterialEntity;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.utils.converter.DoubleToPercentConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/8/23 16:16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductionOrderExportDTO extends MaterialTypeConfigFieldExportDTO {
    // xx 不良数量 不良率 实际生产开始时间 实际生产完成时间 根生产订单数量 销售订单数量

    @ExcelProperty(value = "生产订单号")
    private String orderNumber;

    @ExcelProperty(value = "状态")
    private String stateName;

    @ExcelProperty(value = "是否合单")
    private String mergedState;

    /**
     * 计划数量
     */
    @ExcelProperty(value = "计划数量")
    private Double planQuantity;


    /**
     * 完成数量（工单同步至订单）
     */
    @ExcelProperty(value = "完成数量")
    private Double finishCount;

    @ExcelProperty(value = "排产数量")
    private Double scheduledProductionQuantity;


    /**
     * 进度（完成率）
     */
    @ExcelProperty(value = "完成率", converter = DoubleToPercentConverter.class)
    private Double progress;


    /**
     * 工序进度
     */
    @ExcelProperty(value = "工序进度")
    private Double procedureProcess;

    /**
     * 工序进度详情
     */
    @ExcelProperty(value = "工序进度详情")
    private String procedureProcessDetail;

    /**
     * 计划生产开始时间
     * plannedDeliveryDate
     */
    @ExcelProperty(value = "计划生产开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date planProductionStartTime;

    /**
     * 计划生产完成时间
     * endDate
     */
    @ExcelProperty(value = "计划生产完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date planProductionEndTime;


    /**
     * 发货日期
     * 实际交货时间
     */
    @ExcelProperty(value = "发货日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date deliveryDate;

    /**
     * 要货日期
     * 计划交货时间
     */
    @ExcelProperty(value = "要货日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date requireGoodsDate;

    /**
     * 根生产订单
     */
    @ExcelProperty(value = "根生产订单")
    private String relatedRootOrderNum;

    /**
     * 上级生产订单
     */
    @ExcelProperty(value = "上级生产订单")
    private String relatedOrderNum;

    /**
     * 销售订单号
     */
    @ExcelProperty(value = "销售订单号")
    private String saleOrderCode;

    @ExcelProperty(value = "客户名称")
    private String customerName;

    @ExcelProperty(value = "下单日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date orderDate;

    @ExcelProperty(value = "订单创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ExcelProperty(value = "创建人")
    private String createName;


    @ExcelProperty(value = "物料编码")
    private String code;

    @ExcelProperty(value = "物料名称")
    private String name;

    @ExcelProperty(value = "图号")
    private String drawingNumber;

    @ExcelProperty(value = "物料规格")
    private String standard;

    @ExcelProperty(value = "材质")
    private String rawMaterial;


    @ExcelProperty(value = "单位")
    private String unit;

    @ExcelProperty(value = "单价")
    private Double price;

    @ExcelProperty(value = "总价")
    private Double totalPrice;

    @ExcelProperty(value = "生产订单备注")
    private String remark;

    @ExcelProperty(value = "生产订单物料备注")
    private String materialRemark;

    @ExcelProperty(value = "成品率", converter = DoubleToPercentConverter.class)
    private Double yield;

    @ExcelProperty(value = "实际开始生产时间")
    private Date actualProductStartTime;

    @ExcelProperty(value = "实际生产完成时间")
    private Date actualProductEndTime;

    @ExcelProperty(value = "排程状态")
    private String schedulingStatusName;

    /**
     * 关联销售订单创建时间
     */
    @ExcelProperty(value = "销售订单创建时间")
    private Date orderCreateTime;

    /**
     * 销售数量
     */
    @ExcelProperty(value = "销售数量")
    private Double salesQuantity;


    /**
     * 不合格数
     */
    @ExcelProperty("不合格数")
    private Double unqualifiedCount;

    /**
     * 合格率
     */
    @ExcelProperty(value = "合格率", converter = DoubleToPercentConverter.class)
    private Double passRate;

    @ExcelProperty(value = "生产状态")
    private String processStatusName;

    @ExcelProperty(value = "车间名称")
    private String gridName;


    public static ProductionOrderExportDTO buildProductionOrderExportDTO(ProductOrderEntity orderEntity, ProductOrderMaterialEntity productOrderMaterial, MaterialEntity material) {
        ProductionOrderExportDTO build = ProductionOrderExportDTO.builder()
                .orderNumber(orderEntity.getProductOrderNumber())
                .stateName(OrderStateEnum.getNameByCode(orderEntity.getState()))
                .createTime(orderEntity.getCreateTime())
                .createName(orderEntity.getCreateName())
                .remark(orderEntity.getRemark())
                .relatedRootOrderNum(orderEntity.getRelatedRootOrderNum())
                .relatedOrderNum(orderEntity.getRelatedOrderNum())
                .customerName(orderEntity.getCustomerName())
                .mergedState(productOrderMaterial.getMergedState() == null || productOrderMaterial.getMergedState() == 0 ? "否" : productOrderMaterial.getMergedState() == 1 ? "被合" : "合")
                .planQuantity(productOrderMaterial.getPlanQuantity())
                .finishCount(productOrderMaterial.getFinishCount())
                .scheduledProductionQuantity(productOrderMaterial.getScheduledProductionQuantity())
                .unqualifiedCount(productOrderMaterial.getUnqualifiedCount())
                .passRate(productOrderMaterial.getPassRate())
                .progress(productOrderMaterial.getProgress())
                .procedureProcess(productOrderMaterial.getProcedureProcess())
                .procedureProcessDetail(productOrderMaterial.getProcedureProcessDetail())
                .planProductionStartTime(productOrderMaterial.getPlanProductStartTime())
                .planProductionEndTime(productOrderMaterial.getPlanProductEndTime())
                .deliveryDate(productOrderMaterial.getDeliveryDate())
                .requireGoodsDate(productOrderMaterial.getRequireGoodsDate())
                .orderDate(productOrderMaterial.getOrderDate())
                .saleOrderCode(productOrderMaterial.getSaleOrderCode())
                .price(productOrderMaterial.getPrice())
                .totalPrice(productOrderMaterial.getTotalPrice())
                .materialRemark(productOrderMaterial.getRemark())
                .unit(material.getComp())
                .code(material.getCode())
                .name(material.getName())
                .drawingNumber(material.getDrawingNumber())
                .standard(material.getStandard())
                .rawMaterial(material.getRawMaterial())
                .yield(orderEntity.getYield())
                .actualProductStartTime(productOrderMaterial.getActualProductStartTime())
                .actualProductEndTime(productOrderMaterial.getActualProductEndTime())
                .schedulingStatusName(productOrderMaterial.getSchedulingStatusName())
                .processStatusName(productOrderMaterial.getProcessStatusName())
                .orderCreateTime(orderEntity.getOrderCreateTime())
                .salesQuantity(orderEntity.getSalesQuantity())
                .gridName(productOrderMaterial.getGridName())
                .build();
        MaterialTypeConfigFieldExportDTO.setMaterialFieldVale(build, material);
        return build;
    }

}
