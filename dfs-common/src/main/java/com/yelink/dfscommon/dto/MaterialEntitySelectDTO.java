package com.yelink.dfscommon.dto;

import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用来代替 MaterialEntity 的物料查询条件
 * 意义:有的参数需要多选查询, 直接 MaterialEntity 接收参数存在问题
 *
 * @author sunwu
 * @Date 2022/8/16 9:47
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaterialEntitySelectDTO extends MaterialEntity {


    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）(多个逗号分割)
     * int -> string
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）(多个逗号分割) int -> string")
    protected String states;

    /**
     * 物料类型 (多选,多个逗号分割)
     * int -> string
     */
    @Schema(description = "物料类型 (多选,多个逗号分割) int -> string")
    protected String types;

    /**
     * 物料类型名称 (多选,多个逗号分割)
     */
    @Schema(description = "物料类型名称 (多选,多个逗号分割) ")
    protected String typeNames;

    /**
     * 分类（采购品-purchase  生产品-product）(多个逗号分割)
     */
    @Schema(description = "分类（采购品-purchase  生产品-product）(多个逗号分割)")
    protected String sorts;

    /**
     * 名称 (多个逗号分割)
     */
    @Schema(description = "名称 (多个逗号分割)")
    protected String names;

    /**
     * 排除的物料主键ID (多个逗号分割)
     */
    @Schema(description = "排除的物料主键ID (多个逗号分割)")
    protected String excludeIds;

    /**
     * 编码 (多个逗号分割)
     */
    @Schema(description = "编码 (多个逗号分割)")
    protected String codes;

    /**
     * 全量物料编码
     */
    @Schema(description = "全量物料编码")
    protected String fullCode;

    /**
     * 需要使用语句拼接的sql
     */
    @Schema(description = "需要使用语句拼接的sql")
    protected List<String> applyStrs;

}
