package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhuang
 * @description
 * @Date 2023/2/14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class KafkaDTO {
    /**
     * uuid
     */
    private String uuid;
    /**
     * 对象
     */
    private Object object;
}
