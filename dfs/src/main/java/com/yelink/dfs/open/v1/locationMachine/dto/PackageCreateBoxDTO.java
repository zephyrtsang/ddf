package com.yelink.dfs.open.v1.locationMachine.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PackageCreateBoxDTO {
    /**
     * 包装码
     */
    @Schema(description = "包装码")
    private String boxNumber;

    /**
     * 包装工单号
     */
    @Schema(description = "包装工单号")
    private String relateNumber;

    /**
     * 包装层级ID
     */
    @Schema(description = "包装层级ID")
    private Integer packageLevelId;

    /**
     * 规则ID
     */
    @Schema(description = "规则ID")
    private Integer ruleId;

    /**
     * 操作人
     */
    @Schema(description = "操作人")
    private String username;

    /**
     * 关联类型
     */
    @Schema(description = "关联类型", hidden = true)
    private String relateType;

}
