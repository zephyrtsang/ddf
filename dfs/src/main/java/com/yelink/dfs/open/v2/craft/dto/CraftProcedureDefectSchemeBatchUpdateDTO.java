package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
public class CraftProcedureDefectSchemeBatchUpdateDTO {

    @Schema(description = "工序质检方案集合")
    private List<CraftProcedureDefectSchemeUpdateDTO> updates;
}


