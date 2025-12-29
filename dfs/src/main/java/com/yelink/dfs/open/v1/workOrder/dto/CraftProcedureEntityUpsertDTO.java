package com.yelink.dfs.open.v1.workOrder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工艺工序更新插入DTO
 *
 * 支持两种方式指定工艺工序：
 * 1. 优先使用工艺工序id（craftProcedureId）- 如果提供了此字段，则不需要填写工序编码和工序名称
 * 2. 使用工序编码（procedureCode）和工序名称（procedureName）- 当未提供工艺工序id时，这两个字段必填
 *
 * @Description: 工艺工序更新插入DTO
 * @Author: zengzhengfu
 * @Date: 2022/11/9
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CraftProcedureEntityUpsertDTO {

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id，优先使用此字段，如果提供了工艺工序id，则不需要填写工序编码和工序名称")
    private Integer craftProcedureId;

    /**
     * 工序编码
     */
    @Schema(description = "工序编码，当未提供工艺工序id时必填，需要与工序名称一起使用")
    private String procedureCode;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称，当未提供工艺工序id时必填，需要与工序编码一起使用")
    private String procedureName;

}
