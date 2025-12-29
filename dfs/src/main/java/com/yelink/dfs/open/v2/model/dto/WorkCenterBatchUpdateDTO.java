package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description 工作中心批量更新DTO
 * @Date 2025-08-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkCenterBatchUpdateDTO {

    /**
     * 工作中心更新列表
     */
    @Schema(description = "工作中心更新列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "工作中心更新列表不能为空")
    @Valid
    private List<WorkCenterInsertOrUpdateDTO> workCenters;

}
