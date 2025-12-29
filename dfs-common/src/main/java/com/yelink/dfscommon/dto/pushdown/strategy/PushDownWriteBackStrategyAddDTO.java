package com.yelink.dfscommon.dto.pushdown.strategy;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PushDownWriteBackStrategyAddDTO {

    @Schema(description = "策略名称")
    @NotEmpty
    private String name;

    /**
     * 调用接口
     */
    @Schema(description = "调用接口")
    @NotEmpty
    private String url;

    @Schema(description = "描述")
    private String description;
}
