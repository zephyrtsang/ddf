package com.yelink.dfs.entity.reporter.dto;


import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 报工记录-请求DTO
 *
 * @author liangyurong
 * @date 2022-08-22
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporterRecordPrintSelectDTO {

    /**
     * 标签规则id
     */
    @Schema(description = "标签规则id")
    private Integer ruleId;

    /**
     * 报工记录id
     */
    @Schema(description = "报工记录id")
    private Integer reportLineId;

    /**
     * 是否预览
     */
    @Schema(description = "是否预览")
    private Boolean isPreview;

}

