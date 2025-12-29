package com.yelink.dfs.entity.alarm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 告警处理返回实体类
 * @author: zengfu
 * @create: 2020-07-02 14:21
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SensorType {
    private int code;
    private String name;
}
