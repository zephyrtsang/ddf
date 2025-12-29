package com.yelink.dfs.entity.defect.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StateEnumDTO {

    @Schema(description = "编码")
    private Integer code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "类型")
    private String type;

}
