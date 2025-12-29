package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description 班组批量更新DTO
 * @Date 2025-08-19
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "班组批量更新DTO")
public class TeamBatchUpdateDTO {

    /**
     * 班组列表
     */
    @Schema(description = "班组列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "班组列表不能为空")
    @Valid
    private List<TeamInsertOrUpdateDTO> teams;

}
