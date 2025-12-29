package com.yelink.dfs.open.v1.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class FacilitiesBindDTO {

    /**
     * 工位id
     */
    @Schema(description = "工位id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "工位id不能为空")
    private Integer fid;

    /**
     * 采集器，逗号拼接
     */
    @Schema(description = "采集器，逗号拼接", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "采集器不能为空")
    private String euis;
}
