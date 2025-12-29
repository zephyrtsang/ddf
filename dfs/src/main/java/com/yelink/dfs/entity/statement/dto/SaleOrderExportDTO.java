package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.dfs.order.OrderStateEnum;
import com.yelink.dfscommon.entity.ams.SaleOrderMaterialEntity;
import com.yelink.dfscommon.entity.ams.dto.SaleOrderVO;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.utils.converter.DoubleToPercentConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 销售订单和物料信息
 *
 * @author yangyang
 * @Date 2021/10/11 21:02
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaleOrderExportDTO extends MaterialTypeConfigFieldExportDTO {
    // 销售订单号	状态	优先级	客户编码	客户名称	客户电话	客户地址	下单日期	交货日期	物料名称	物料编码	单位	计划数量	单价	总价	计划生产数量	排产数量	生产数量
    // 出货申请数量	出库数量	发货数量	发货日期	销售员	销售员联系方式	 备注	创建人	创建时间	物料规格	图号	材料
    // xx 交货日期 发货数量 发货日期

    @ExcelProperty(value = "销售订单号")
    private String orderNumber;

    @ExcelProperty(value = "状态")
    private String stateName;

    @ExcelProperty(value = "客户编码")
    private String customerCode;

    @ExcelProperty(value = "客户名称")
    private String customerName;

    @ExcelProperty(value = "客户电话")
    private String customerMobile;

    @ExcelProperty(value = "客户地址")
    private String customerAddr;

    @ExcelProperty(value = "客户合同号")
    private String customerContractNo;

    @ExcelProperty(value = "下单日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date orderDate;

    /**
     * 要货日期
     */
    @ExcelProperty("要货日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date requireGoodsDate;

    @ExcelProperty(value = "发货日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date deliveryDate;

    @ExcelProperty(value = "销售数量")
    private Double salesQuantity;

    @ExcelProperty(value = "单价")
    private Double price;

    @ExcelProperty(value = "总价")
    private Double totalPrice;

    @ExcelProperty(value = "计划生产数量")
    private Double plannedProductionQuantity;

    @ExcelProperty(value = "排产数量")
    private Double scheduledProductionQuantity;

    @ExcelProperty(value = "生产数量")
    private Double productionQuantity;

    /**
     * 不合格数(关联的非取消状态的生产工单的不合格数之和)
     * 最后一个工序的工单
     */
    @ExcelProperty("不合格数量")
    private Double unqualifiedQuantity;

    /**
     * 合格率
     */
    @ExcelProperty(value = "合格率", converter = DoubleToPercentConverter.class)
    private Double passRate;

    /**
     * 完成率
     */
    @ExcelProperty(value = "完成率", converter = DoubleToPercentConverter.class)
    private Double completionRate;

    @ExcelProperty(value = "出货申请数量")
    private Double appliedShipmentQuantity;

    /**
     * 出货数量
     */
    @ExcelProperty(value = "出货数量")
    private Double appliedQuantity;

    @ExcelProperty(value = "出库数量")
    private Double outStockQuantity;

    @ExcelProperty(value = "销售员编号")
    private String salesmanCode;

    @ExcelProperty(value = "销售员名称")
    private String salesmanName;

    @ExcelProperty(value = "销售员电话")
    private String salesmanMobile;

    /**
     * 优先级（1-正常、2-优先、3-加急、4-特急）
     */
    @ExcelProperty(value = "优先级")
    private String priority;

    @ExcelProperty(value = "包装方式")
    private String packingMethod;

    @ExcelProperty(value = "辅材型号")
    private String auxiliaryMaterialModel;

    @ExcelProperty(value = "创建人")
    private String createByName;

    @ExcelProperty(value = "订单创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ExcelProperty(value = "销售订单物料行号")
    private Integer lineNumber;

    @ExcelProperty(value = "物料编码")
    private String code;

    @ExcelProperty(value = "物料名称")
    private String name;

    @ExcelProperty(value = "单位")
    private String unit;

    @ExcelProperty(value = "图号")
    private String drawingNumber;

    @ExcelProperty(value = "物料规格")
    private String standard;

    @ExcelProperty(value = "材质")
    private String rawMaterial;

    @ExcelProperty(value = "销售订单备注")
    private String remark;

    @ExcelProperty(value = "销售订单物料备注")
    private String materialRemark;

    public static SaleOrderExportDTO convertToSaleOrderExportDTO(SaleOrderVO orderEntity, SaleOrderMaterialEntity saleOrderMaterial, MaterialEntity materialFields) {
        SaleOrderExportDTO build = SaleOrderExportDTO.builder()
                .orderNumber(orderEntity.getSaleOrderNumber())
                .stateName(OrderStateEnum.getNameByCode(orderEntity.getState()))
                .orderDate(saleOrderMaterial.getOrderDate())
                .createTime(orderEntity.getCreateTime())
                .createByName(orderEntity.getCreateName())
                .customerCode(orderEntity.getCustomerCode())
                .customerName(orderEntity.getCustomerName())
                .customerMobile(orderEntity.getCustomerMobile())
                .customerAddr(orderEntity.getCustomerAddr())
                .customerContractNo(orderEntity.getCustomerContractNo())
                .salesmanCode(orderEntity.getSalesmanCode())
                .salesmanName(orderEntity.getSalesmanName())
                .salesmanMobile(orderEntity.getSalesmanMobile())
                .priority(saleOrderMaterial.getPriority())
                .packingMethod(saleOrderMaterial.getPackingMethod())
                .auxiliaryMaterialModel(saleOrderMaterial.getAuxiliaryMaterialModel())
                .remark(orderEntity.getRemark())
                .unit(materialFields.getComp())
                .salesQuantity(saleOrderMaterial.getSalesQuantity())
                .requireGoodsDate(saleOrderMaterial.getRequireGoodsDate())
                .plannedProductionQuantity(saleOrderMaterial.getPlannedProductionQuantity())
                .scheduledProductionQuantity(saleOrderMaterial.getScheduledProductionQuantity())
                .productionQuantity(saleOrderMaterial.getProductionQuantity())
                .unqualifiedQuantity(saleOrderMaterial.getUnqualifiedQuantity())
                .passRate(saleOrderMaterial.getPassRate())
                .completionRate(saleOrderMaterial.getCompletionRate())
                .appliedShipmentQuantity(saleOrderMaterial.getAppliedShipmentQuantity())
                .appliedQuantity(saleOrderMaterial.getAppliedQuantity())
                .outStockQuantity(saleOrderMaterial.getOutStockQuantity())
                .materialRemark(saleOrderMaterial.getMaterialRemark())
                .price(saleOrderMaterial.getPrice())
                .totalPrice(saleOrderMaterial.getTotalPrice())
                .deliveryDate(saleOrderMaterial.getDeliveryDate())
                .code(materialFields.getCode())
                .name(materialFields.getName())
                .drawingNumber(materialFields.getDrawingNumber())
                .standard(materialFields.getStandard())
                .rawMaterial(materialFields.getRawMaterial())
                .lineNumber(saleOrderMaterial.getLineNumber())
                .build();
        MaterialTypeConfigFieldExportDTO.setMaterialFieldVale(build, materialFields);
        return build;
    }
}
