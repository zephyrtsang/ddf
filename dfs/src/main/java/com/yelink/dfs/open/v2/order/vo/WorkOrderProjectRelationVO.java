package com.yelink.dfs.open.v2.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工单绑定的合同列表
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderProjectRelationVO {

    @Schema(description = "合同ID")
    private String contractId;

    @Schema(description = "存在项目合同")
    private Boolean projectContract;

    @Schema(description = "项目定义ID")
    private String projectDefineId;

    @Schema(description = "项目名称")
    private String projectDefineName;

//    @Schema(description = "合同名称")
//    private String contractName;

}