package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description 班组详情查询DTO
 * @Date 2025-08-19
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "班组详情查询DTO")
public class TeamDetailQueryDTO {

    /**
     * 班组编号
     */
    @Schema(description = "班组编号（优先使用）")
    private String teamCode;

    /**
     * 班组ID
     */
    @Schema(description = "班组ID（编码为空时使用）")
    private Integer teamId;

}
