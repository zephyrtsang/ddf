package com.yelink.dfs.open.v2.defect.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class DefectSchemeDetailQueryDTO {

    /**
     * 方案id
     */
    @Schema(description = "方案id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer schemeId;

}
