package com.yelink.dfs.constant.code;

import com.yelink.dfscommon.entity.CommonEnumInterface;
import org.apache.commons.lang3.StringUtils;

/**
 * @author yangyang
 * @Date 2022/4/1 9:50
 */
public enum ScanCodeRuleResolverTypeEnum implements CommonEnumInterface {

    SUBSTRING("substring", "截取"),
    REPLACE("replace", "替换"),
    SPLIT("split", "分割"),
    ;

    private String code;
    private String name;

    ScanCodeRuleResolverTypeEnum(String code, String name) {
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
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (ScanCodeRuleResolverTypeEnum stateEnum : ScanCodeRuleResolverTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (ScanCodeRuleResolverTypeEnum stateEnum : ScanCodeRuleResolverTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }
}
