package com.yelink.dfs.entity.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 工艺文件对象
 * @Date 2021/12/5 16:05
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftFileDTO {
    /**
     * 文件名称
     */
    @Schema(description = "文件名称")
    private String name;
    /**
     * 文件地址
     */
    @Schema(description = "文件地址")
    private String url;
}
