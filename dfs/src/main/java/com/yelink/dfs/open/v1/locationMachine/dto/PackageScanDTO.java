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
public class PackageScanDTO {

    /**
     * 条码
     */
    @Schema(description = "条码")
    private String code;

    /**
     * 包装码
     */
    @Schema(description = "包装码")
    private String boxNumber;

    /**
     * 关联单据
     */
    @Schema(description = "关联单据")
    private String relateNumber;

    /**
     * 包装层级ID
     */
    @Schema(description = "包装层级ID")
    private Integer packageLevelId;

    /**
     * 工位ID
     */
    @Schema(description = "工位ID")
    private Integer fid;

}
