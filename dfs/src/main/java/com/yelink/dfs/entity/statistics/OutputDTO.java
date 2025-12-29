package com.yelink.dfs.entity.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;


/**
 * @Description: web系统首页--产量区
 * @Author: zengzhengfu
 * @Date: 2021/3/10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OutputDTO {

    /**
     * 工单及时交付率
     * key为时间如：2021-02
     * value为值如：0.55
     */
    private List<Map> finishRate;
    /**
     * OEE率
     * key为时间如：2021-02
     * value为值如：0.55
     */
    private List<Map> oee;
    /**
     * 产品产量统计
     * key为时间如：2021-02
     * value为值如：265
     */
    private List<Map> output;

}

