package com.yelink.dfs.open.v2.valuation.dto;

import com.yelink.dfs.entity.valuation.dto.ValuationManualReportAddDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ValuationCalInsertListDTO {

    @Valid
    @Schema(description = "配置集合")
    private List<ValuationManualReportAddDTO> adds;
}
