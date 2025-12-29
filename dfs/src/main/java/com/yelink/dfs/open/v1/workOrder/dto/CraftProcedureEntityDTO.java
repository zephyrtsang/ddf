package com.yelink.dfs.open.v1.workOrder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/11/9
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CraftProcedureEntityDTO {

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    private Integer id;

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
     * 工序名
     */
    @Schema(description = "工序名")
    private String procedureName;

}
