package com.yelink.dfs.entity.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 前端传合格率实体类
 * @author: zhuangwq
 * @create: 2021-07-23 10:49
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PassRateVO {

    private Integer deviceId;
    private String deviceName;
    private Double passRate;

}
