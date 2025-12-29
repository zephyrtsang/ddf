package com.yelink.dfs.open.v2.procedure.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工序明细查询
 * @author idea
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureDetailQueryDTO {

    @Schema(description = "工序名称", example =  "名称或编码 二选一")
    private String procedureName;

    @Schema(description = "工序编码", example =  "名称或编码 二选一")
    private String procedureCode;
}

























