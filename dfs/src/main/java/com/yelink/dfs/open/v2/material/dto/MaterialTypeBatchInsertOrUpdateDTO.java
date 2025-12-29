package com.yelink.dfs.open.v2.material.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
public class MaterialTypeBatchInsertOrUpdateDTO {

    @Schema(description = "物料类型编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "物料类型编码不能为空")
    private String code;

    @Schema(description = "物料类型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "物料类型名称不能为空")
    private String name;

    @Schema(description = "描述")
    private String des;

    @Schema(description = "默认单位名称")
    private String unitName;

    @Schema(description = "绑定的默认工艺模板编码")
    private List<String> bindDefaultCraftCodes;

    @Schema(description = "质量等级(多个按英文逗号分隔)")
    private String qualityLevel;

    @Schema(description = "是否是工装品,不填默认为否")
    private Boolean isProcessAssembly = false;

}
