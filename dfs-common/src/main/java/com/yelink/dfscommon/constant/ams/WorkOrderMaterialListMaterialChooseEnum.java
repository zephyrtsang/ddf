
package com.yelink.dfscommon.constant.ams;

/**
 * @description: 生产工单用料清单的物料选择
 * @author: zhuang
 * @time: 2021/5/28
 */
public enum WorkOrderMaterialListMaterialChooseEnum {

    /**
     * 生产工单用料清单的物料选择
     */
    WORK_ORDER_MATERIAL_BOM("workOrderMaterialBom", "BOM物料"),
    PROCEDURE_MATERIAL_USED("procedureMaterialUsed", "工序用料");

    private String code;
    private String name;

    WorkOrderMaterialListMaterialChooseEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }


}
