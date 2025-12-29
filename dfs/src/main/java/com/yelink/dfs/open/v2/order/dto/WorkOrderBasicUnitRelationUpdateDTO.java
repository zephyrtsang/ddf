package com.yelink.dfs.open.v2.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工单绑定的生产基本单元列表
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderBasicUnitRelationUpdateDTO {

    @Schema(description = "工作中心id")
    private Integer workCenterId;

    @Schema(description = "生产基本单元id")
    private Integer productionBasicUnitId;

}