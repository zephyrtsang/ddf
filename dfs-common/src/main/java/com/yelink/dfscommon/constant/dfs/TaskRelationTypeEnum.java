package com.yelink.dfscommon.constant.dfs;

import org.apache.commons.lang3.StringUtils;

/**
 * 单据大类枚举，方便后续数据调整时统一修改引用的地方
 * @author zhuang
 * @date 2021/8/27 17:17
 */
public enum TaskRelationTypeEnum {
    /**
     * 单据大类枚举
     */
    WORK_ORDER_REPORT("workOrderReport", "工单报工"),
    ;

    private String typeCode;
    private String typeName;

    TaskRelationTypeEnum(String typeCode, String typeName) {
        this.typeCode = typeCode;
        this.typeName = typeName;
    }

    public String getTypeCode() {
        return typeCode;
    }

    public String getTypeName() {
        return typeName;
    }


    public static String getNameByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (TaskRelationTypeEnum recoveryTypeEnum : TaskRelationTypeEnum.values()) {
                if (recoveryTypeEnum.getTypeCode().equals(code)) {
                    return recoveryTypeEnum.getTypeName();
                }
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (TaskRelationTypeEnum recoveryTypeEnum : TaskRelationTypeEnum.values()) {
            if (recoveryTypeEnum.getTypeName().equals(name)) {
                return recoveryTypeEnum.getTypeCode();
            }
        }
        return null;
    }
}
