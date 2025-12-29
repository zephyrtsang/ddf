package com.yelink.dfscommon.pojo.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-04-07 21:21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class NewMessageEntity<T> {

    /**
     * 最新内容
     */
    @Schema(description = "最新内容")
    private T latestContent;

}
