
package com.yelink.dfscommon.constant.dfs.order;

/**
 * @description: 工艺类型枚举
 * @author: zhuang
 * @time: 2021/5/28
 */
public enum WorkOrderMaterialChooseEnum {

    /**
     * 工艺类型枚举
     */
    FINISH_PRODUCT("finishProduct", "成品"),
    PROCEDURE_MATERIAL("procedureMaterial", "工序物料");

    private String code;
    private String name;

    WorkOrderMaterialChooseEnum(String code, String name) {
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
        for (WorkOrderMaterialChooseEnum craftTypeEnum : WorkOrderMaterialChooseEnum.values()) {
            if (craftTypeEnum.code.equals(code)) {
                return craftTypeEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (WorkOrderMaterialChooseEnum craftTypeEnum : WorkOrderMaterialChooseEnum.values()) {
            if (craftTypeEnum.name.equals(name)) {
                return craftTypeEnum.code;
            }
        }
        return null;
    }

}
