package com.yelink.dfscommon.common.unit;

import cn.hutool.extra.spring.SpringUtil;
import com.yelink.dfscommon.common.unit.constant.RoundingType;
import com.yelink.dfscommon.common.unit.entity.UnitEntity;
import com.yelink.dfscommon.common.unit.service.UnitFormatService;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 单位工具
 * @author idea
 */
public class UnitUtil {

    public static BigDecimal formatAccuracy(BigDecimal v, UnitEntity unit) {
        if(unit == null || unit.getAccuracy() == null || v == null) {
            return v;
        }
        // 舍入类型
        RoundingType roundingType = RoundingType.getByCode(unit.getRoundingType());
        if(roundingType == null) {
            return v;
        }
        // 精度
        int accuracy = unit.getAccuracy();
        switch (roundingType) {
            case HALF_UP:
                return v.setScale(accuracy, RoundingMode.HALF_UP);
            case CEILING:
                return v.setScale(accuracy, RoundingMode.CEILING);
            case FLOOR:
                return v.setScale(accuracy, RoundingMode.FLOOR);
            default:
                return v;
        }
    }
    public static Double formatDouble(BigDecimal v) {
        if(v == null) {
            return null;
        }
        return v.doubleValue();
    }

    public static void formatObj(Object obj) {
        UnitFormatService unitFormatService = SpringUtil.getBean(UnitFormatService.class);
        if(unitFormatService != null) {
            unitFormatService.formatObject(obj);
        }
    }

}
