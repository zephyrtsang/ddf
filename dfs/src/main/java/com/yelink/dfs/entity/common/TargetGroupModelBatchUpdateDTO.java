package com.yelink.dfs.entity.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 指标组批量更新对象
 * @author: zwq
 * @create: 2024-07-30 14:21
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TargetGroupModelBatchUpdateDTO {
    @Schema(description = "编码")
    private String code;
    @Schema(description = "频率")
    private Integer frequency;
    @Schema(description = "频率单位")
    private String frequencyUnit;
    @Schema(description = "状态")
    private Boolean enable;
}
