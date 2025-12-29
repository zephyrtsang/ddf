package com.yelink.dfscommon.dto.pushdown.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 下推节点位置更新DTO
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PushDownNodeLocationUpdateDTO {

    /**
     * 节点位置列表
     */
    @Schema(description = "节点位置列表")
    @NotEmpty(message = "节点位置列表不能为空")
    private List<NodeLocation> nodes;

    /**
     * 节点位置
     */
    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NodeLocation {

        /**
         * 节点id，对应配置的全路径编码
         */
        @Schema(description = "节点id，对应配置的全路径编码")
        private String id;

        /**
         * 横坐标
         */
        @Schema(description = "横坐标")
        private Double x;

        /**
         * 纵坐标
         */
        @Schema(description = "纵坐标")
        private Double y;
    }
}

