package com.yelink.inner.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Chensn
 * @description
 * @Date 2023/03/09
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JzMsgResponseDTO {
    private static final long serialVersionUID = 1L;

    private String operation;
    private Object data;
    /**
     * 密钥，如果不为空，则不处理精制发送的消息，避免和精制的套娃
     */
    private String accessKeyId;

}

