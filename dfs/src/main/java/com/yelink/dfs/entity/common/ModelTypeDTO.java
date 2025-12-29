package com.yelink.dfs.entity.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description: 级联选择器返回实体类
 * @author: zengfu
 * @create: 2020-07-02 14:21
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ModelTypeDTO {
    @Schema(description = "数值")
    private String value;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "标签")
    private String label;
    @Schema(description = "类型")
    private String type;
    @Schema(description = "编码")
    private String code;
    @Schema(description = "父id")
    private Integer pid;
    @Schema(description = "子节点列表")
    private List<ModelTypeDTO> children;
}
