package com.yelink.dfs.entity.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @description: 前端传
 * @author: zhuangwq
 * @create: 2021-09-06 12:34
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialStockVO {

    private Date timestamp;
    private Double num;
    private Double ratio;


}
