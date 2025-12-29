package com.yelink.dfs.open.v2.material.vo;

// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag
public class MaterialTypeVO {

    @Schema(description = "物料类型id")
    private Integer id;

    @Schema(description = "物料类型编码")
    private String code;

    @Schema(description = "物料类型名称")
    private String name;

    @Schema(description = "描述")
    private String des;

    @Schema(description = "默认单位名称")
    private String unitName;

    @Schema(description = "绑定的默认工艺模板列表")
    private List<DefaultCraft> bindDefaultCrafts;

    @Schema(description = "质量等级(多个按逗号分隔)")
    private String qualityLevel;

    @Schema(description = "是否是工装品")
    private Boolean isProcessAssembly;

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class DefaultCraft {
        @Schema(description = "工艺模板id")
        private Integer craftId;
        @Schema(description = "工艺模板编码")
        private String craftCode;
    }
}
