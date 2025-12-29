package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class CraftProcedureProcessParameterConfigBatchUpsertDTO extends BaseCraftProcedureConfigDTO {

    @Schema(description ="工艺工序参数集合")
    @Valid
    private List<CraftProcedureProcessParameterConfigDTO> configUnits;
}


