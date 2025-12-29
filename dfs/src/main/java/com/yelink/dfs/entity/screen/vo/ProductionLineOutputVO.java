package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 产线产量信息对象
 *
 * @author liangyurong
 * @date 2022-08-11
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ProductionLineOutputVO implements Serializable {

    /**
     * 产线名称
     */
    private String name;

    /**
     * 上一日数据
     */
    private Double lastValue;

    /**
     * 今日数据
     */
    private Double todayValue;

    /**
     * 某个时间段的产量总和
     */
    private Double sumValue;

}
