package com.yelink.dfs.entity.video.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2022/12/13 16:08
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class YelinkVideoDeviceStreamInfoDTO {
    /**
     * 在线人数
     */
    private Integer onlineNums;
    /**
     * 入口带宽（单位：kbps）
     */
    private Integer recvBandwidth;
    /**
     * 出口带宽（单位：kbps）
     */
    private Integer sendBandwidth;
}
