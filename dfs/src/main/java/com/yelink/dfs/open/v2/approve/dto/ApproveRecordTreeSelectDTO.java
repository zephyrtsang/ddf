package com.yelink.dfs.open.v2.approve.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ApproveRecordTreeSelectDTO {

    /**
     * 配置的全路径编码
     */
    @Schema(description = "配置的全路径编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty
    private List<String> fullPathCodes;

    @Schema(description = "单据编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String orderNumber;

}
