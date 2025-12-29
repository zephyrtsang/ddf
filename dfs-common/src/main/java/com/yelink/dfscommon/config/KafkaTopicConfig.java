package com.yelink.dfscommon.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author idea
 */
@Data
@Component
public class KafkaTopicConfig {

    @Value("${kafka.topic-suffix:}")
    private String value;
}
