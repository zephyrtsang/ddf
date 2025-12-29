package com.yelink.dfs.open.v2.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeBatchDeleteDTO {

    /**
     * 条码
     */
    @Schema(description = "条码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty
    private List<String> codes;

}
