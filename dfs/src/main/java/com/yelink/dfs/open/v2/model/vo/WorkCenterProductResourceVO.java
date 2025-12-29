package com.yelink.dfs.open.v2.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * 工作中心生产资源对象
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkCenterProductResourceVO {

    @Schema(description = "生产资源类型(line-制造单元 device-设备 team-班组)")
    private String type;

    @Schema(description = "生产资源实例")
    private List<InstanceType> instanceTypes;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class InstanceType {

        @Schema(description = "生产资源模型id")
        private Integer modelId;

        @Schema(description = "生产资源模型名称")
        private String modelName;

        @Schema(description = "生产资源实例")
        private List<Instance> instances;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Instance {

        @Schema(description = "生产资源id")
        private Integer id;

        @Schema(description = "生产资源编码")
        private String code;

        @Schema(description = "生产资源名称")
        private String name;

        @Schema(description = "生产资源状态名称（当前只有设备才有状态，制造单元/班组无此字段）")
        private String stateName;

        @Schema(hidden = true)
        private Integer modelId;

    }

}
