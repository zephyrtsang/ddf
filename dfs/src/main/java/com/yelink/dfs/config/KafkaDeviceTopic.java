package com.yelink.dfs.config;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.sensor.SensorProductEntity;
import com.yelink.dfs.service.sensor.SensorProductService;
import com.yelink.dfscommon.constant.Constants;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 各类设备kafka topic配置
 * @Author: zengzhengfu
 * @Date: 2021/5/26
 */
@Data
@Component
@AllArgsConstructor
public class KafkaDeviceTopic implements CommandLineRunner {
    private SensorProductService sensorProductService;
    private RedisTemplate<String, Object> redisTemplate;



    public Map<String,String> getBeanNameByProductKey() {
        //获取缓存内容
        Map<String,String> resultMap = (Map<String,String>)redisTemplate.opsForValue().get(RedisKeyPrefix.PRODUCT_KEY);
        if (resultMap == null) {
            Map<String, String> map = new HashMap<>(32);
            List<SensorProductEntity> list = sensorProductService.list();
            for (SensorProductEntity sensorProductEntity : list) {
                String productKey = sensorProductEntity.getProductKey();
                //组装map<productKey,sensorType>
                if (StringUtils.isNotBlank(productKey)) {
                    String[] keyArray = productKey.split(Constant.SEP);
                    for (String key : keyArray) {
                        map.put(key, sensorProductEntity.getSensorType());
                    }
                }
                //map.put(sensorProductEntity.getSensorType(), sensorProductEntity.getProductKey());
            }
            //存入redis
            redisTemplate.opsForValue().set(RedisKeyPrefix.PRODUCT_KEY, map);
            return map;
        }
        return resultMap;
    }

    @Override
    public void run(String... args) {
        redisTemplate.delete(RedisKeyPrefix.PRODUCT_KEY);
        //删除历史的消息自增id记录
        redisTemplate.delete(redisTemplate.keys(Constants.EVENT_ID_INCREASE + "*"));
    }
}
