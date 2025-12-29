package com.yelink.dfscommon.pojo.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @description: dfs消息接口标准接口
 * @author: shuang
 * @time: 2022/2/16
 */
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KafkaMessageResult<T> implements Serializable {

    /**
     * 消息发送唯一跟踪key，默认为消息实体类主键
     */
    @Schema(description = "消息发送唯一跟踪key，默认为消息实体类主键")
    private String id;

    /**
     * 消息模块.类型（如workOrder.update，表示工单更新消息），具体值看接口说明
     *
     */
    @Schema(description = "消息模块.类型（如workOrder.update，表示工单更新消息），具体值看接口说明")
    private String method;

    /**
     * 消息体
     */
    @Schema(description = "消息体")
    private T params;

    /**
     * 发送时间，格式yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "发送时间，格式yyyy-MM-dd HH:mm:ss")
    private String date;

    /**
     * 消息版本，默认1.0
     */
    @Schema(description = "消息版本，默认1.0")
    private String version;

    /**
     * 构造操作成功数据包
     *
     * @return
     */
    public static KafkaMessageResult success() {
        KafkaMessageResult responseData = new KafkaMessageResult();
        return responseData;
    }
}
