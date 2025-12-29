package com.yelink.dfs.entity.screen.vo;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

/**
 * 每项 产线每小时直通数
 * @author shiqidi
 */
@Data
@Builder
@ToString
public class LineDirectAccessHourlyItemVO {

    private Integer lineId;

    private String lineName;
    /**
     * 直通率
     */
    private Double directAccessRate;

    /**
     * 产出数
     */
    private Double produceQuantity;

    /**
     * 不良数量
     */
    private Double unqualifiedQuantity;
    /**
     * 直通数
     */
    private Double directAccessQuantity;


}
