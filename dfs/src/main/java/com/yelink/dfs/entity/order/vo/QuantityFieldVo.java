package com.yelink.dfs.entity.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 数字过滤Vo
 * @author: chenshuainan
 * @create: 2021-07-23 10:49
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class QuantityFieldVo {
    /**
     * 过滤字段
     * */
    private String id;
    /**
     * 过滤条件
     * */
    private String term;
    /**
     * 过滤字段值
     * */
    private String value;

}
