package com.yelink.fakedata.service;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.fakedata.constant.DeviceAndTargetEnum;
import com.yelink.fakedata.entity.DeviceTargetToKafkaDTO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 10:59
 */
@Slf4j
@Service
@AllArgsConstructor
public class TestService {
    private KafkaTemplate kafkaTemplate;


    public void counterReport(Integer count) {
        HashMap<String, Object> messageMap = new HashMap<>(2);
        messageMap.put("count", count);
        messageMap.put("name", "color_1");
        long time = System.currentTimeMillis();
        DeviceTargetToKafkaDTO build = DeviceTargetToKafkaDTO.builder()
                .productKey(DeviceAndTargetEnum.COUNTER.getProductKey())
                .devName(DeviceAndTargetEnum.COUNTER.getDevName())
                .id(null)
                .version("1.0")
                .time(time)
                .method("fakeDate")
                .params(messageMap)
                .build();
        kafkaTemplate.send(Constants.COUNTER_TOPIC, JSONObject.toJSONString(build));
    }
}
