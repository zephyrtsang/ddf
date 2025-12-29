package com.yelink.dfs.constant.valuation;

import com.yelink.dfscommon.entity.CommonEnumInterface;
import lombok.Getter;

/**
 * 工资计算数据源类型
 * @author idea
 */
public enum ValuationCalResourceTypeEnum implements CommonEnumInterface {


    /**
     * 物料
     */
    REPORT( "报工"),
    FLOW_CODE("扫码"),
    ATTENDANCE( "打卡"),
    ;
    @Getter
    private final String name;

    ValuationCalResourceTypeEnum( String name) {
        this.name = name;
    }


    @Override
    public Object getCode() {
        return name();
    }
}
