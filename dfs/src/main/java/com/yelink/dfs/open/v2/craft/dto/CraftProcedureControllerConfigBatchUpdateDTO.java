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
public class CraftProcedureControllerConfigBatchUpdateDTO {

    @Schema(description = "工序控制集合")
    private List<CraftProcedureControllerConfigUpdateDTO> updates;
}


