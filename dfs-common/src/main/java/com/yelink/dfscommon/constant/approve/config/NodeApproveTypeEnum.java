package com.yelink.dfscommon.constant.approve.config;

/**
 * 节点审批方式
 *
 * @author wzp
 * @Date 2024-06-16 15:49
 */
public enum NodeApproveTypeEnum {

    OR_SIGN(1, "或签"),
    COUNTERSIGN(2, "会签"),
    ;

    private final Integer code;
    private final String name;

    NodeApproveTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (NodeApproveTypeEnum stateEnum : NodeApproveTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static Integer getCodeByName(String name) {
        for (NodeApproveTypeEnum stateEnum : NodeApproveTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

    public static NodeApproveTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (NodeApproveTypeEnum stateEnum : NodeApproveTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum;
            }
        }
        return null;
    }

}
