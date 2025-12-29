package com.yelink.dfs.open.v2.procedure.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.Valid;
import java.util.List;


/**
 * 工序删除
 * @author idea
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureBatchUpdateDTO {

    @Valid
    @Schema(description = "工序集合")
    private List<ProcedureUpsertDTO> updates;

}

























