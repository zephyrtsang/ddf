
package com.yelink.dfscommon.common.unit.config;

import org.springframework.stereotype.Component;

/**
 * 默认的：直接返回原始值
 * @author idea
 */
@Component
public class DefaultUnitCodeFormatter implements UnitCodeFormatter {

    @Override
    public String format(String originCode) {
        return originCode;
    }
}
