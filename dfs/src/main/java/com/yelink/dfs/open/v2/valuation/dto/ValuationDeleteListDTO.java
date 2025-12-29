package com.yelink.dfs.open.v2.valuation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ValuationDeleteListDTO {

    @Schema(description = "id集合")
    private List<Integer> ids;
}
