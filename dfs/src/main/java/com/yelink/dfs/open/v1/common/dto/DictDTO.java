package com.yelink.dfs.open.v1.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
public class DictDTO {

    /**
     * 主键
     */
    @Schema(description = "主键id")
    @NotNull(message = "id不能为空")
    private Integer id;

    /**
     * 多个主键
     */
    @Schema(description = "多个主键id")
    private List<Integer> ids;

    /**
     * 码值
     */
    @Schema(description = "码值")
    private String code;

    /**
     * 名称
     */
    @Schema(description = "名称（模糊查询）")
    private String name;

    /**
     * 名称
     */
    @Schema(description = "名称(精准查询)")
    private String fullName;

    /**
     * 类型
     */
    @Schema(description = "类型")
    private String type;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String des;

    /**
     * 键
     */
    @Schema(description = "键")
    private String key;

    /**
     * 页码
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     * 页数
     */
    @Schema(description = "每页显示条数")
    private Integer size;

    /**
     * 是否启用
     */
    @Schema(description = "是否启用")
    private Boolean enable;

    /**
     * 上级id
     */
    @Schema(description = "上级id")
    private Integer pid;

    /**
     * 上级编码
     */
    @Schema(description = "上级编码")
    private String pCode;

    /**
     * 是否是工装品
     */
    @Schema(description = "是否是工装品")
    private Boolean isProcessAssembly;
}
