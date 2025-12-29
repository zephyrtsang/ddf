package com.yelink.dfs.open.v2.defect.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @author zhenghengqiu
 */
@Data
@ToString
public class RecordWorkOrderUnqualifiedBatchDeleteDTO {

    @Valid
    @NotEmpty(message = "质检记录id列表不能为空")
    @Schema(description = "质检记录ID列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Integer> ids;
}
