package com.yelink.dfs.open.v2.bom.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description BOM详情查询DTO
 * @Date 2025-08-26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomDetailQueryDTO {

    /**
     * 附加查询信息
     */
    @Schema(description = """
            bomRawMaterialEntities:BOM子物料清单
            materialFields:物料字段信息
            """)
    private List<String> queryAddition;

    /**
     * BOM编号（优先使用）
     */
    @Schema(description = "BOM编号（优先使用）")
    private String bomNum;

    /**
     * BOM ID（编号为空时使用）
     */
    @Schema(description = "BOM ID（编号为空时使用）")
    private Integer bomId;

    /**
     * BOM版本（配合BOM编号使用，可选）
     */
    @Schema(description = "BOM版本（配合BOM编号使用，可选）")
    private String version;

}
