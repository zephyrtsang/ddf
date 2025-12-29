package com.yelink.dfs.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2020/12/25 16:03
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SensorValueTemp {

    private String ename;
    private String name;
    private String unit;
    private String value;
}
