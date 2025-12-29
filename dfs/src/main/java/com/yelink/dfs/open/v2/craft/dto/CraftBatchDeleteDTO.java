package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
public class CraftBatchDeleteDTO {

    @Schema(description ="工艺集合", requiredMode = Schema.RequiredMode.REQUIRED)
    @Valid
    private List<CraftUnitDTO> deletes;
}
