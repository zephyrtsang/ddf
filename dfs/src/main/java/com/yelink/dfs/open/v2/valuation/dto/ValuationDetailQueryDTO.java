package com.yelink.dfs.open.v2.valuation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 明细查询
 * @author idea
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ValuationDetailQueryDTO {

    @NotNull
    @Schema(description = "配置id")
    private Integer id;

}

























