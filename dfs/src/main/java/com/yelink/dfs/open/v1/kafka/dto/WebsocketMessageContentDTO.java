package com.yelink.dfs.open.v1.kafka.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 用户订阅websocket消息格式,前端后台socket消息协议
 * @author xiong
 * @Date 2021/12/8 18:28
 */
@Data
@Builder
@ToString
public class WebsocketMessageContentDTO {

    /**
     * websocket消息主题，非kafka的topic
     */
    @Schema(description = "websocket消息主题，非kafka的topic", requiredMode = Schema.RequiredMode.REQUIRED)
    private String websocketTopic;

    /**
     * 时间
     */
    @Schema(description = "时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    /**
     * 发送消息体
     */
    @Schema(description = "发送消息体", requiredMode = Schema.RequiredMode.REQUIRED)
    private Object message;

    /**
     * 消息类型
     */
    @Schema(description = "消息类型")
    private String messageType;

}
