package com.yelink.inner.data.access;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author xiong
 * @Date 2021/5/24 16:52
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class JsonObjectEntity {
    /**
     * devName指采集设备的eui
     */
    private String devName;
    private String method;
    private String dataType;
    private String id;
    private String topic;
    private String version;
    private Long timestamp;
    private Date date;
    private String productKey;
    private JSONObject params;
    private String type;
}
