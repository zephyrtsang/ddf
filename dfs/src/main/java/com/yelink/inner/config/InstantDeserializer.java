package com.yelink.inner.config;

import java.lang.reflect.Type;
import java.time.Instant;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;

/**
 * Fastjson Instant反序列化器
 * 支持格式：{"seconds": xxx, "nanos": xxx}
 *
 * @author yelink
 */
public class InstantDeserializer implements ObjectDeserializer {

    @SuppressWarnings("unchecked")
    @Override
    public <T> T deserialze(DefaultJSONParser parser, Type type, Object fieldName) {
        Object value = parser.parse();
        
        if (value == null) {
            return null;
        }
        
        // 如果是JSONObject，解析 {seconds, nanos} 格式
        if (value instanceof JSONObject) {
            JSONObject jsonObject = (JSONObject) value;
            Long seconds = jsonObject.getLong("seconds");
            Integer nanos = jsonObject.getInteger("nanos");
            
            if (seconds == null) {
                return null;
            }
            
            return (T) Instant.ofEpochSecond(seconds, nanos != null ? nanos : 0);
        }
        
        // 如果是数字，当作时间戳处理（秒或毫秒）
        if (value instanceof Number) {
            long timestamp = ((Number) value).longValue();
            // 如果时间戳大于某个阈值，认为是毫秒，否则是秒
            if (timestamp > 100000000000L) {
                return (T) Instant.ofEpochMilli(timestamp);
            } else {
                return (T) Instant.ofEpochSecond(timestamp);
            }
        }
        
        // 如果是字符串，尝试解析ISO格式
        if (value instanceof String) {
            return (T) Instant.parse((String) value);
        }
        
        throw new IllegalArgumentException("Cannot deserialize Instant from: " + value);
    }

    @Override
    public int getFastMatchToken() {
        return 0;
    }
}
