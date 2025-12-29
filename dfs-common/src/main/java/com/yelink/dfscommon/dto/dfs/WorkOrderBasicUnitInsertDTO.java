package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderBasicUnitInsertDTO {

    @Schema(description = "生产工单号")
    private String workOrderNumber;

    @Schema(description = "关联的生产基本单元列表")
    private List<WorkOrderBasicUnitRelationInsertDTO> productBasicUnits;

}