package com.yelink.dfs.constant.target;

import com.yelink.dfscommon.entity.CommonEnumInterface;
import lombok.Getter;

/**
 * 模型统计的子项配置 类型
 * @author idea
 */
public enum ModelStatConfigItemSchemeEnum implements CommonEnumInterface {


    /**
     *
     */
    FLOW_CODE_SCAN("flow_code_scan", "流水码管理"),
    DEVICE_AND_REPORT("device_and_report", "设备采集+人工上报"),
    ;
    @Getter
    private final String code;
    @Getter
    private final String name;

    ModelStatConfigItemSchemeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }
    public static ModelStatConfigItemSchemeEnum fromCode(String code) {
        for(ModelStatConfigItemSchemeEnum e : ModelStatConfigItemSchemeEnum.values()) {
            if(e.code.equals(code)) {
                return e;
            }
        }
        return null;
    }
}
