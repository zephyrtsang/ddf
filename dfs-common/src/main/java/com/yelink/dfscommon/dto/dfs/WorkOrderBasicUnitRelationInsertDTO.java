package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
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
public class WorkOrderBasicUnitRelationInsertDTO {

    @Schema(description = "工作中心id")
    private Integer workCenterId;

    @Schema(description = "生产基本单元id")
    private Integer productionBasicUnitId;

}