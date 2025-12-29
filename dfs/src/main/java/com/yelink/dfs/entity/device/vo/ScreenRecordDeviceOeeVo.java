package com.yelink.dfs.entity.device.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @date 2021/12/28 14:42
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScreenRecordDeviceOeeVo {
    /**
     * 合格率
     */
    private Double yield;
    /**
     * 时间开动率
     */
    private Double timeEfficiency;
    /**
     * 性能开动率
     */
    private Double performance;
    /**
     * OEE
     */
    private Double oee;
}
