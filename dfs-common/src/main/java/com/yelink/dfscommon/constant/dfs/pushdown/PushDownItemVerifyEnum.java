package com.yelink.dfscommon.constant.dfs.pushdown;

import lombok.Getter;

/**
 * 下推 内置项
 * @author idea
 */
public enum PushDownItemVerifyEnum {

    /**
     * 生产订单 -> 工单， 数量校验
     * 已有工单计划数 + 本次增加的工单计划数 不能超出 订单计划数
     */
    PRODUCT_ORDER_TO_WORK_ORDER_NUM_LIMIT(PushDownConfigPath.PRODUCT_ORDER_2_WORK_ORDER, "numLimit"),

    /**
     * 销售订单 -> 生产订单， 数量校验
     * 已有生产订单计划数 + 本次增加的生产订单计划数 不能超出 销售订单计划数
     */
    SALE_ORDER_TO_PRODUCT_ORDER_NUM_LIMIT(PushDownConfigPath.SALE_ORDER_2_PRODUCT_ORDER, "numLimit")
    ;
    @Getter
    private final String configPath;
    @Getter
    private final String code;


    PushDownItemVerifyEnum(String configPath, String code) {
        this.configPath = configPath;
        this.code = code;
    }

}
