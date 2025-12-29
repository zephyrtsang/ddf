package com.yelink.dfs.entity.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description: 工作中心可选产线实体
 * @Author: zhuang
 * @Date: 2022/3/3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkCenterRelevanceDTO {

    /**
     * 关联资源类型id
     */
    @Schema(description = "关联资源类型id")
    private Integer id;

    /**
     * 关联资源类型名称
     */
    @Schema(description = "关联资源类型名称")
    private String name;

    /**
     * 可选的生产基本单元实例
     */
    @Schema(description = "可选的生产基本单元实例")
    private List<ProductBasicUnitDTO> productBasicUnitList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProductBasicUnitDTO {

        /**
         * 关联资源id
         */
        @Schema(description = "关联资源id")
        private Integer id;

        /**
         * 关联资源名称
         */
        @Schema(description = "关联资源名称")
        private String name;

        /**
         * 关联的模型id
         */
        @Schema(description = "关联的模型id")
        private Integer modelId;

    }

}
