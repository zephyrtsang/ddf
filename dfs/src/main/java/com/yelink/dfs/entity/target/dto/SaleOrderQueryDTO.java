package com.yelink.dfs.entity.target.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 销售订单查询入参
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SaleOrderQueryDTO {
    /**
     * 开始统计的时间
     */
    private Date startDate;

    /**
     * 结束统计的时间
     */
    private Date endDate;

    /**
     * 时间周期字段
     */
    private String cycleTimeField;

    /**
     * 原始传入的时间
     */
    private Date originDate;

}
