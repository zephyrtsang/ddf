package com.yelink.dfscommon.constant.dfs.config;

import org.apache.commons.lang3.StringUtils;

/**
 * bom拆分方式
 *
 * @author sunwu
 * @Date 2022/11/4 14:20
 */
public enum BomSplitTypeEnum {
    /**
     * bom拆分方式:不拆分(自身)、一级bom(过滤采购品)、多级bom(过滤采购品)、一级bom、多级bom
     */
    //NOT_SPLIT("notSplit", "不拆分(自身)"),
    NOT_SPLIT("notSplit", "物料本身"),
    FIRST_LEVEL_BOM("firstLevelBom", "一级bom(过滤采购品)"),
    MULTI_LEVEL_BOM("multiLevelBom", "多级bom(过滤采购品)"),
    FIRST_LEVEL_BOM_NOT_FILTER("firstLevelBomNotFilter", "一级bom"),
    MULTI_LEVEL_BOM_NOT_FILTER("multiLevelBomNotFilter", "多级bom"),
    FIRST_LEVEL_BOM_FILTER_SELF("firstLevelBomFilterSelf", "一级bom(过滤自身)"),
    MULTI_LEVEL_BOM_FILTER_SELF("multiLevelBomFilterSelf", "多级bom(过滤自身)"),
    ;

    private final String typeCode;
    private final String typeName;

    BomSplitTypeEnum(String typeCode, String typeName) {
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
            for (BomSplitTypeEnum typeEnum : BomSplitTypeEnum.values()) {
                if (typeEnum.getTypeCode().equals(code)) {
                    return typeEnum.getTypeName();
                }
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        if (StringUtils.isNotBlank(name)) {
            for (BomSplitTypeEnum typeEnum : BomSplitTypeEnum.values()) {
                if (typeEnum.getTypeName().equals(name)) {
                    return typeEnum.getTypeCode();
                }
            }
        }
        return null;
    }

}
