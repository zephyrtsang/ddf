package com.yelink.dfs.entity.target.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/6/1 11:47
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TargetImportReqDTO {

    /**
     * 新增的指标
     */
    @Schema(description = "新增的指标")
    private List<TargetImportDTO> addTargets;

    /**
     * 删除的指标
     */
    @Schema(description = "删除的指标")
    private List<TargetImportDTO> deleteTargets;

    /**
     * 模型ID
     */
    @Schema(description = "模型ID")
    private Integer modelId;

}
