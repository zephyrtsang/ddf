package com.yelink.dfs.entity.order.dto;

import lombok.Data;

/**
 * @description: 前端传产品id、数量实体类
 * @author: zengfu
 * @create: 2021-04-08 16:34
 **/
@Data
public class OrderProductDTO {

    private Integer productId;
    private String productCode;
    private Integer quantity;

}
