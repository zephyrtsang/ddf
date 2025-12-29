package com.yelink.dfs.entity.approve.config.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ApproveControlOptionDTO {

    /**
     * key
     */
    @Schema(description = "key")
    private String key;

    /**
     * 值
     */
    @Schema(description = "值")
    private String value;

}
