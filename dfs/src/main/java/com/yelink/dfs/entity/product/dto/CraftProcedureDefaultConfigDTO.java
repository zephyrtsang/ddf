package com.yelink.dfs.entity.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2022/5/10 12:19
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureDefaultConfigDTO {

    /**
     * 工艺id
     */
    @Schema(description = "工艺id")
    private Integer craftId;

    /**
     * 工序id
     */
    @Schema(description = "工序id")
    private Integer procedureId;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    private Integer craftProcedureId;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

}
