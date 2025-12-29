package com.yelink.inner.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 调用iot料架点灯实体列
 * @author shenzm
 * @Date 2022-11-07 14:55
 */

@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ElectronicRackCommandEntity {

    /**
     * 设备id
     */
    private String devId;
    /**
     * 颜色
     */
    private Integer color;

    /**
     * 库位/灯位
     */
    private String storage;

    /**
     * 闪烁频率
     */
    private String cycle;
    /**
     * 保留字段
     */
    private String retain;
}
