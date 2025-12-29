package com.yelink.dfs.entity.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author Chensn
 * @date 2021/5/26 14:42
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceStateOverviewDTO {


    /**
     * 总计
     */
    private Integer total;

    /**
     * 运行总数
     */
    private Integer runCount;

    /**
     * 待机总数
     */
    private Integer pauseCount;

    /**
     * 停机总数
     */
    private Integer stopCount;
}
