package com.yelink.dfs.open.v2.procedure.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * 工序删除
 * @author idea
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureBatchAddDTO {

    @Valid
    @Schema(description = "工序集合")
    private List<ProcedureUpsertDTO> adds;

}

























