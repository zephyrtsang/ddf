package com.yelink.dfs.open.v2.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工单绑定的包装方案列表
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderPackageSchemeRelationVO {

    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码")
    private String schemeCode;

    /**
     * 包装方案名称
     */
    @Schema(description = "包装方案名称")
    private String schemeName;

}