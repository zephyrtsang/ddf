package com.yelink.dfscommon.constant.dfs.config;

import org.apache.commons.lang3.StringUtils;

/**
 * 工艺拆分方式
 *
 * @author sunwu
 * @Date 2022/11/4 14:26
 */
public enum CraftSplitTypeEnum {
    /**
     * 工艺拆分方式：工作中心、工序
     */
    WORK_CENTER("workCenter", "工作中心"),
    PROCEDURE("procedure", "工序")
    ;

    private final String typeCode;
    private final String typeName;

    CraftSplitTypeEnum(String typeCode, String typeName) {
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
            for (CraftSplitTypeEnum typeEnum : CraftSplitTypeEnum.values()) {
                if (typeEnum.getTypeCode().equals(code)) {
                    return typeEnum.getTypeName();
                }
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        if (StringUtils.isNotBlank(name)) {
            for (CraftSplitTypeEnum typeEnum : CraftSplitTypeEnum.values()) {
                if (typeEnum.getTypeName().equals(name)) {
                    return typeEnum.getTypeCode();
                }
            }
        }
        return null;
    }

}
