package com.yelink.inner.data.access;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description: 机器手环数据
 * @Author: zhengfu
 * @Date: 2020/10/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class WristbandData {

    private long ts;
    private WristbandProperties properties;
}
