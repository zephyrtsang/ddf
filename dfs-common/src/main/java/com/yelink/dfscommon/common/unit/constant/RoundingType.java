package com.yelink.dfscommon.common.unit.constant;

import com.yelink.dfscommon.entity.CommonEnumInterface;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 舍入类型
 * @author idea
 */
public enum RoundingType implements CommonEnumInterface {

    /**
     * 进位
     */
    CEILING("进位"),
    /**
     * 舍位
     */
    FLOOR("舍位"),
    /**
     * 四舍五入
     */
    HALF_UP("四舍五入"),
    ;

    RoundingType(String name) {
        this.name = name;
    }

    @Getter
    private final String name;

    public static RoundingType getByCode(String code) {
        if(StringUtils.isEmpty(code)) {
            return null;
        }
        for (RoundingType e : RoundingType.values()) {
            if (e.name().equals(code)) {
                return e;
            }
        }
        return null;
    }
    public static String getNameByCode(String code) {
        if(StringUtils.isEmpty(code)) {
            return null;
        }
        for (RoundingType e : RoundingType.values()) {
            if (e.name().equals(code)) {
                return e.name;
            }
        }
        return null;
    }

    @Override
    public String getCode() {
        return this.name();
    }

}
