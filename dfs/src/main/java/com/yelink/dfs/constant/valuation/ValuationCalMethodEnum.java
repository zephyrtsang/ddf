package com.yelink.dfs.constant.valuation;

import com.yelink.dfscommon.entity.CommonEnumInterface;
import lombok.Getter;

/**
 * 工资配置：计算方式
 * @author idea
 */
public enum ValuationCalMethodEnum implements CommonEnumInterface {


    /**
     *
     */
    AUTO( "自动计算"),
    MANUAL("接口导入"),
    ;
    @Getter
    private final String name;

    ValuationCalMethodEnum(String name) {
        this.name = name;
    }


    @Override
    public Object getCode() {
        return name();
    }

    public static ValuationCalMethodEnum fromCode(String code) {
        for(ValuationCalMethodEnum e : ValuationCalMethodEnum.values()) {
            if(e.getCode().equals(code)) {
                return e;
            }
        }
        return null;
    }
}
