package com.yelink.dfs.entity.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 能力标签查询条件对象
 * @author idea
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CapacityLabelResourceVO {

    /**
     * 生产资源类型
     */
    @Schema(description = "生产资源类型")
    private String productionBasicUnitType;

    /**
     * 生产资源类型
     */
    @Schema(description = "生产资源类型名称")
    private String productionBasicUnitTypeName;

    /**
     * 生产资源列表
     */
    private List<ResourceVO> resourceVOs;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ResourceVO {

        /**
         * 生产基本单元id
         */
        @Schema(description = "生产基本单元id")
        private Integer productionBasicUnitId;

        /**
         * 生产基本单元名称
         */
        @Schema(description = "生产基本单元名称")
        private String productionBasicUnitName;
    }
}
