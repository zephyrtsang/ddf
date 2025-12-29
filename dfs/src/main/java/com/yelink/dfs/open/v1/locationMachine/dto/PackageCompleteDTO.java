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
public class PackageCompleteDTO {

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
     * 工位ID
     */
    @Schema(description = "工位ID")
    private Integer fid;

    /**
     * 关联类型
     */
    @Schema(description = "关联类型", hidden = true)
    private String relateType;

    /**
     * 操作人
     */
    @Schema(description = "操作人")
    private String username;

}
