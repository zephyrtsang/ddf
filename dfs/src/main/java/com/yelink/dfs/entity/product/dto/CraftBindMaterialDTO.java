package com.yelink.dfs.entity.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @description 工艺物料对象
 * @Date 2021/6/8
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftBindMaterialDTO {

    @Schema(description = "工艺编码")
    private String craftCode;
    @Schema(description = "物料编码")
    private List<String> materialCodes;

}
