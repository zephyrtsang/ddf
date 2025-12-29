package com.yelink.dfs.open.v2.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工单绑定的工艺工序列表
 *
 * 支持两种方式指定工艺工序：
 * 1. 优先使用工艺工序id（craftProcedureId）- 如果提供了此字段，则不需要填写工序编码和工序名称
 * 2. 使用工序编码（procedureCode）和工序名称（procedureName）- 当未提供工艺工序id时，这两个字段必填
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderCraftProcedureRelationUpdateDTO {

    @Schema(description = "工艺工序id (优先使用此字段，如果提供了工艺工序id，则不需要填写工序编码和工序名称)")
    private Integer craftProcedureId;

    @Schema(description = "工序编码 (当未提供工艺工序id时必填，需要与工序名称一起使用)")
    private String procedureCode;

    @Schema(description = "工序名称 (当未提供工艺工序id时必填，需要与工序编码一起使用)")
    private String procedureName;

}