package com.yelink.dfs.entity.target.metrics.dto;

import com.yelink.dfs.entity.datax.DataxSaleOrderEntity;
import com.yelink.dfs.entity.datax.DataxSaleOrderMaterialEntity;
import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderMaterialDailyEntity;
import com.yelink.dfscommon.constant.ams.SaleOrderProcessStatusEnum;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * '生产订单-物料 每日统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MetricsSaleOrderMaterialMonthDTO{

    /**
     * 销售订单号
     */
    private String saleOrderNumber;

    /**
     * 产品编码
     */
    private String materialCode;

    /**
     * 产品名称
     */
    private String materialName;

    /**
     * 销售数量
     */
    private Double salesQuantity;

    /**
     * 交货日期
     */
    private Date requireGoodsDate;

    /**
     * 排产数量
     */
    private Double scheduledProductionQuantity;

    /**
     * 生产数量
     */
    private Double productionQuantity;

    /**
     * 完成率:生产数量除以计划数量
     */
    private Double qualifiedRate;

    /**
     * 当月产出
     */
    private Double monthQuantity;

    /**
     * 未完成数:计划数量-生产数量
     */
    private Double unfinishedQuantity;

    /**
     * 完成日期:发货日期
     */
    private Date deliveryDate;

    /**
     * 状态
     */
    private String stateName;

    public static MetricsSaleOrderMaterialMonthDTO setSaleOrderMaterial(MetricsSaleOrderMaterialDailyEntity metricsSaleOrderMaterialDailyEntity,
                                                                              DataxSaleOrderMaterialEntity saleOrderMaterialEntity, DataxSaleOrderEntity saleOrderEntity) {
        return  MetricsSaleOrderMaterialMonthDTO.builder()
                .saleOrderNumber(metricsSaleOrderMaterialDailyEntity.getSaleOrderNumber())
                .materialCode(metricsSaleOrderMaterialDailyEntity.getMaterialCode())
                .materialName(metricsSaleOrderMaterialDailyEntity.getMaterialName())
                .salesQuantity(saleOrderMaterialEntity.getSalesQuantity())
                .requireGoodsDate(saleOrderMaterialEntity.getRequireGoodsDate())
                .scheduledProductionQuantity(saleOrderMaterialEntity.getScheduledProductionQuantity())
                .productionQuantity(saleOrderMaterialEntity.getProductionQuantity())
                .qualifiedRate(MathUtil.divideDouble(saleOrderMaterialEntity.getProductionQuantity(), saleOrderMaterialEntity.getPlannedProductionQuantity(), 2))
                .monthQuantity(metricsSaleOrderMaterialDailyEntity.getMonthQuantity())
                .unfinishedQuantity(saleOrderMaterialEntity.getPlannedProductionQuantity()-saleOrderMaterialEntity.getProductionQuantity())
                .deliveryDate(saleOrderMaterialEntity.getDeliveryDate())
                .stateName(SaleOrderProcessStatusEnum.getNameByCode(saleOrderEntity.getState()))
                .build();
    }

}
