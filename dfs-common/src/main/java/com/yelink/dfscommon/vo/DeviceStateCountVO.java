package com.yelink.dfscommon.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhenghengqiu
 * @date 2022/7/11 16:42
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceStateCountVO {

    private Long stopCount;
    private Long runCount;
    private Long pauseCount;
    private Long faultCount;
    private Long maintainCount;
    private Long count;

}
