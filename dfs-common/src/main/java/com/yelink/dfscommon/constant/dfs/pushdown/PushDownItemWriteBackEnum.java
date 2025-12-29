package com.yelink.dfscommon.constant.dfs.pushdown;

import lombok.Getter;

/**
 * 下推 内置项
 * @author idea
 */
public enum PushDownItemWriteBackEnum {

    /**
     * 生产订单 -> 工单, 订单自动完工
     */
    SALE_ORDER_TO_WORK_ORDER_AUTO_COMPLETE(PushDownConfigPath.PRODUCT_ORDER_2_WORK_ORDER, "autoComplete")
    ;
    @Getter
    private final String configPath;
    @Getter
    private final String code;


    PushDownItemWriteBackEnum(String configPath, String code) {
        this.configPath = configPath;
        this.code = code;
    }

}
