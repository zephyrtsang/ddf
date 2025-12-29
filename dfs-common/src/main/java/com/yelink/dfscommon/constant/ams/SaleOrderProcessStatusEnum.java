package com.yelink.dfscommon.constant.ams;

import java.util.Arrays;

/**
 * @description: 销售订单过程状态枚举
 * @author:
 * @time: 2023/1/6
 */
public enum SaleOrderProcessStatusEnum {

    /**
     *0-待计划、1-已计划、2-已排产、3-生产中、4-生产完成
     */
    BE_PLANE(0,"待计划"),
    PLANED(1,"已计划"),
    SCHEDULED_PRODUCTION(2,"已排产"),
    IN_PRODUCTION(3,"生产中"),
    PRODUCT_COMPLETE(4,"生产完成"),

    ;


    private Integer code;
    private String name;


    SaleOrderProcessStatusEnum(Integer sourceCode, String sourceName){
        this.code = sourceCode;
        this.name = sourceName;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static SaleOrderProcessStatusEnum getEnumByCode(Integer sourceCode){
        if(sourceCode == null){
            return null;
        }
        return Arrays.stream(SaleOrderProcessStatusEnum.values())
                .filter(saleOrderSourceEnum -> saleOrderSourceEnum.getCode().equals(sourceCode))
                .findAny()
                .orElse(null);
    }

    public static SaleOrderProcessStatusEnum getEnumByName(String sourceName){
        if(sourceName == null){
            return null;
        }
        return Arrays.stream(SaleOrderProcessStatusEnum.values())
                .filter(saleOrderSourceEnum -> saleOrderSourceEnum.getName().equals(sourceName))
                .findAny()
                .orElse(null);
    }
    public static String getNameByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (SaleOrderProcessStatusEnum stateEnum : SaleOrderProcessStatusEnum.values()) {
            if (stateEnum.code == code) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static Integer getCodeByName(String name) {
        if(name == null){
            return null;
        }
        for (SaleOrderProcessStatusEnum stateEnum : SaleOrderProcessStatusEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

}
