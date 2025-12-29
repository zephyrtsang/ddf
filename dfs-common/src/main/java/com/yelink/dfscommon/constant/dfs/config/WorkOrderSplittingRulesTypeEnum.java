package com.yelink.dfscommon.constant.dfs.config;

import org.apache.commons.lang3.StringUtils;

/**
 * 工艺拆分方式
 *
 * @author sunwu
 * @Date 2022/11/4 14:26
 */
public enum WorkOrderSplittingRulesTypeEnum {
    /**
     * 工单拆分规则(选工作中心生效)：工作中心拆分、并行工序单独拆分（合并工序前置）、并行工序单独拆分（合并工序后置）、合并工序独立拆分
     */
    WORK_CENTER("workCenter", "工作中心拆分"),
    PROCEDURE("procedure", "合并工序独立拆分"),
    PRE_MERGE_OPERATION("preMergeOperation", "并行工序单独拆分（合并工序前置）"),
    POST_MERGE_OPERATION("postMergeOperation", "并行工序单独拆分（合并工序后置））")
    ;

    private final String typeCode;
    private final String typeName;

    WorkOrderSplittingRulesTypeEnum(String typeCode, String typeName) {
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
            for (WorkOrderSplittingRulesTypeEnum typeEnum : WorkOrderSplittingRulesTypeEnum.values()) {
                if (typeEnum.getTypeCode().equals(code)) {
                    return typeEnum.getTypeName();
                }
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        if (StringUtils.isNotBlank(name)) {
            for (WorkOrderSplittingRulesTypeEnum typeEnum : WorkOrderSplittingRulesTypeEnum.values()) {
                if (typeEnum.getTypeName().equals(name)) {
                    return typeEnum.getTypeCode();
                }
            }
        }
        return null;
    }

}
