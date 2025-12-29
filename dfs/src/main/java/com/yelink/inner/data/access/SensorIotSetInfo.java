package com.yelink.inner.data.access;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 设备物联平台以及模块相关信息
 * 用于数据下发标准格式定义
 * @author: shuang
 * @time: 2020/8/11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorIotSetInfo {

    /**
     * 设备编码
     */
    private String eui;
    /**
     * 模块名称，用于定于设备数据下发的路由规则
     */
    private String modelName;
    /**
     * 设备在物联平台的分类
     */
    private String productId;
    /**
     * 物联平台与设备唯一id'
     */
    private String deviceId;
    /**
     * 下发数据。json数据格式
     */
    private String setData;
    /**
     * 操作者
     */
    private String operator;
}
