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
public class PackageBoxOpenSelectDTO {
    /**
     * 包装码，模糊搜索
     */
    @Schema(description = "包装码，模糊搜索")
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
     * 状态，逗号分隔
     */
    @Schema(description = "状态，逗号分隔")
    private String states;

    /**
     * 关联类型
     */
    @Schema(description = "关联类型", hidden = true)
    private String relateType;

}
