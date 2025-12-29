package com.yelink.dfs.open.v1.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/14
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DefaultCraftMaterialDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> materialCodes;


}
