package com.yelink.dfscommon.dto.dfs.push;

import lombok.Data;
import lombok.ToString;

/**
 * 按工艺路线下推工单的设备对象
 *
 * @author sunwu
 * @Date 2024/9/10 9:22
 */
@Data
@ToString
public class DeviceVO {
    /**
     * 设备id
     */
    private Integer deviceId;
    /**
     * 设备名称
     */
    private String deviceName;

}
