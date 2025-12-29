package com.yelink.dfscommon.constant.dfs.code;


import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @Description: 流水码类型枚举
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum FlowCodeTypeEnum {

    /**
     * 类型编码及描述
     */
    PRODUCT_FLOW_CODE("productFlowCode", "生产流水码"),
    PRODUCT_ORDER_FLOW_CODE("orderProductCode", "订单流水码"),
    FINISHED_PRODUCT_CODE("finishedProductCode", "生产成品码"),
    PURCHASE_SINGLE_PRODUCT_CODE("purchaseSingleProductCode", "采购单品码"),

    ;

    private String code;
    private String name;
    public static Map<String, String> map;

    FlowCodeTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByCode(String code) {
        if (code == null) {
            return null;
        }
        for (FlowCodeTypeEnum stateEnum : FlowCodeTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static FlowCodeTypeEnum getByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (FlowCodeTypeEnum rateEnum : FlowCodeTypeEnum.values()) {
            if (code.equals(rateEnum.getCode())) {
                return rateEnum;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (FlowCodeTypeEnum stateEnum : FlowCodeTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }


}
