package com.yelink.dfs.entity.reporter.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author idea
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CodeReportGroupVO {

    /**
     * 关联单据号
     */
    @Schema(description = "关联单据号")
    private String relationNumber;


    @Schema(description = "计数")
    private Integer total;


}

