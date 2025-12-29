package com.yelink.dfs.entity.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * socket返回消息实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SocketResponseDto {

    /**
     * 类型
     */
    String type;
    /**
     * Json格式消息
     */
    Object message;
}
