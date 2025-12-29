package com.yelink.dfs.open.v2.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工单绑定的工艺工序列表
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderCraftProcedureRelationVO {

    @Schema(description = "工艺工序id")
    private Integer craftProcedureId;

    @Schema(description = "关联的工序定义id")
    private Integer procedureId;

    @Schema(description = "关联的工序定义名称")
    private String procedureName;

    @Schema(description = "工艺工序别名")
    private String procedureAlias;

    @Schema(description = "工艺工序关联的工作中心类型")
    private String workCenterType;

    @Schema(description = "工艺工序关联的工作中心id，多个按逗号分隔")
    private String workCenterIds;

    @Schema(description = "工艺工序关联的工作中心名称，多个按逗号分隔")
    private String workCenterNames;

    @Schema(description = "工位类型名称")
    private String facType;

}