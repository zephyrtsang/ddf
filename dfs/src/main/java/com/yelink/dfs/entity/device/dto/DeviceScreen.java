package com.yelink.dfs.entity.device.dto;

import com.yelink.dfs.entity.device.DeviceEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @description: 设备大屏
 * @author: zengfu
 * @create: 2021-05-06 18:20
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceScreen {
    /**
     * 类型
     */
    private Integer type;
    /**
     * 类型
     */
    private String typeName;
    /**
     * 正常
     */
    private Integer running;
    /**
     * 停止
     */
    private Integer stop;
    /**
     * 异常
     */
    private Integer unusual;

    /**
     * 设备列表
     */
    private List<DeviceEntity> list;

}
