package com.yelink.dfs.entity.notice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2020-12-10 21:05
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SocketSelectDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 主题
     */
    @Schema(description = "主题")
    private String topic;
    /**
     * 主题列表
     */
    @Schema(description = "主题列表")
    private List<String> topicList;

    @Schema(description = "页数")
    private Integer current;

    @Schema(description = "页数大小")
    private Integer  size;

    /**
     * 是否过滤用户消息
     */
    @Schema(description = "是否过滤用户消息")
    private Boolean checkSelf;
}
