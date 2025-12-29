package com.yelink.fakedata.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * @author xiong
 * @Date 2021/7/14 19:44
 */
@Builder
@Data
@AllArgsConstructor
public class DeviceTargetToKafkaDTO {
    private String productKey;
    private String devName;
    private Integer id;
    private String version;
    private String method;
    private Long time;
    private Map<String, Object> params;
}
