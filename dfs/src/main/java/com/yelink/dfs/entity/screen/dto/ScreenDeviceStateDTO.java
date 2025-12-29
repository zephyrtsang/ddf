package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @date 2021/11/2 14:06
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ScreenDeviceStateDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private String inStateTime;
    private String deviceName;
    private String stateName;
    private Integer state;
}
