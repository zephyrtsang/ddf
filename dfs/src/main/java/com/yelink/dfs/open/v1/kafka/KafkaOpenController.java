package com.yelink.dfs.open.v1.kafka;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.kafka.dto.WebsocketMessageContentDTO;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.inner.service.KafkaWebSocketPublisher;
import com.yelink.notice.entity.MessageContent;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: Kafka消息接口
 * @author: yejiarun
 * @time: 2020/12/09
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/kafkas")
@Tag(name = "配置中心/V1/websocket")
public class KafkaOpenController extends BaseController {

    private KafkaWebSocketPublisher kafkaWebSocketPublisher;

    /**
     * 发送websocket消息
     *
     * @param dto
     * @return
     */
    @Operation(summary = "发送websocket消息", hidden = true)
    @PostMapping("/send/websocket")
    public Result sendWebsocket(@RequestBody WebsocketMessageContentDTO dto) {
        kafkaWebSocketPublisher.sendMessage(dto.getWebsocketTopic(), MessageContent
                .builder()
                .message(dto.getMessage())
                .time(dto.getTime())
                .messageType(dto.getMessageType())
                .build());
        return Result.success();
    }

}
