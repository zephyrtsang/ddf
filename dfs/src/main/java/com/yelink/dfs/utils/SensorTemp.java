package com.yelink.dfs.utils;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author 叶家润
 * @description:
 * @date 2020/12/15 19:32
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SensorTemp implements Serializable {

    /**
     * 传感器编号
     */
    private String eui;
    /**
     * 计数器每次的计数
     */
    private double count;
    /**
     * 时间的毫秒值
     */
    private long time;
    /**
     * 状态：1：正常；0：暂停
     */
    private int state;
    /**
     * 状态改变时的时间
     */
    private long beChange;
    /**
     * 状态持续时间
     */
    private long interval;
}
