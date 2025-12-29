package com.yelink.dfscommon.constant.dfs.file;


import org.apache.commons.lang3.StringUtils;

/**
 * @Description: 附件类型枚举
 * @Author: zhuangwq
 * @Date: 2020/12/5
 */
public enum FileTypeEnum {

    /**
     */
    PRODUCT_ORDER_FILE("productOrderCode", "生产订单附件"),
    WORK_ORDER_FILE("workOrderCode", "生产工单附件"),

    ;


    private String code;
    private String name;

    FileTypeEnum(String code, String name) {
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
        if (StringUtils.isNotBlank(code)) {
            for (FileTypeEnum stateEnum : FileTypeEnum.values()) {
                if (stateEnum.code.equals(code)) {
                    return stateEnum.name;
                }
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        if (StringUtils.isNotBlank(name)) {
            for (FileTypeEnum stateEnum : FileTypeEnum.values()) {
                if (name.equals(stateEnum.name)) {
                    return stateEnum.code;
                }
            }
        }
        return null;
    }
}
