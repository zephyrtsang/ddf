package com.yelink.dfs.entity.common.config.dto;

import org.apache.commons.lang3.StringUtils;

/**
 * 业务配置响应枚举
 *
 * @author sunwu
 * @Date 2022/11/4 14:26
 */
public enum BusinessConfigRespEnum {
    /**
     * 下推实体
     */
    PUSH_DOWN_CONFIG("pushDownConfig", PushDownConfigDTO.class),
    LIST_CONFIG("listConfig", ListConfigDTO.class),
    SHOW_CONFIG("showConfig", ShowConfigDTO.class),
    WORK_ORDER_ASSIGNMENT_CONFIG("workOrderAssignmentConfig", WorkOrderAssignmentConfigDTO.class),
    PRODUCT_FLOW_CODE_CONFIG("productFlowCodeConfig", ProductFlowCodeConfigDTO.class),
    LIST_COLOR_CONFIG("listColorConfig", ListColorConfigDTO.class),
    ;

    private final String className;
    private final Class classPath;

    BusinessConfigRespEnum(String className, Class classPath) {
        this.className = className;
        this.classPath = classPath;
    }

    public String getClassName() {
        return className;
    }

    public Class getClassPath() {
        return classPath;
    }

    public static Class getClassPathByClassName(String className) {
        if (StringUtils.isNotBlank(className)) {
            for (BusinessConfigRespEnum typeEnum : BusinessConfigRespEnum.values()) {
                if (typeEnum.getClassName().equals(className)) {
                    return typeEnum.getClassPath();
                }
            }
        }
        return null;
    }

}
