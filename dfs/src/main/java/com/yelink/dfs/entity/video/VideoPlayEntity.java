package com.yelink.dfs.entity.video;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

/**
 * @description: 播放信息列表
 * @author: shuang
 * @time: 2022/1/19
 */
@Data
@Builder
@ToString
public class VideoPlayEntity {

    private String rtmpAddr;
    private String flvAddr;
    private String hlsAddr;
    private String deviceName;
    private String deviceCode;


}
