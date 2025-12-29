package com.yelink.dfscommon.entity.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * sku信息表
 *
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RationalDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 定义私有型分子
     */
    private double numerator = 0;

    /**
     * 定义私有性分母
     */
    private double denominator = 1;

}
