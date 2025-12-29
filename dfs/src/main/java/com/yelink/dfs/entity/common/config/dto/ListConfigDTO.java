package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 业务配置-列表配置
 *
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ListConfigDTO implements Serializable {
    ///**
    // * {@link OperationObjectConstant}
    // * 单据类型,销售订单、生产订单
    // */
    //private String orderType;

    /**
     * 配置的全路径编码
     */
    private String fullPathCode;

    /**
     * 标识生产数量满足发货
     */
    private Boolean markMeetDelivery;

    /**
     * 标识已排产（不满足发货）
     */
    private Boolean markNotMeetDelivery;
    /**
     * 标识排产数量大于计划数量
     */
    private Boolean markOutputGtPlanQuantity;

    /**
     * 临近计划发货日期-是否标识
     */
    private Boolean nearPlanDeliveryDateFlag;
    /**
     * 临近计划发货日期-临近天数(非负整数)
     */
    private Double nearPlanDeliveryDateFlagNearDay;

}
