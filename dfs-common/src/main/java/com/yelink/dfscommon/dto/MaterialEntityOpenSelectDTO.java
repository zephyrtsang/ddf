package com.yelink.dfscommon.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 用于对外接口，替换MaterialEntitySelectDTO类，去除了无用多余字段
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialEntityOpenSelectDTO {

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
     * 编码 (多个逗号分割)
     */
    @Schema(description = "编码 (多个逗号分割)")
    protected String codes;

    /**
     * 物料编码（根据生成规则生成或输入）
     */
    @Schema(description = "物料编码（支持模糊查询）")
    private String code;

    /**
     * 物料类型
     */
    @Schema(description = "物料类型")
    private Integer type;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称（支持模糊查询）")
    private String name;

    /**
     * 物料英文名称
     */
    @Schema(description = "物料英文名称（支持模糊查询）")
    @TableField(value = "name_english")
    protected String nameEnglish;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格（支持模糊查询）")
    private String standard;

    /**
     * 版本
     */
    @Schema(description = "版本（支持模糊查询）")
    private String version;

    /**
     * 分类（采购品-purchase  生产品-product）
     */
    @Schema(description = "分类（purchase-采购品  product-生产品 outsourcing-委外品）")
    private String sort;

    /**
     * 图号
     */
    @Schema(description = "图号（支持模糊查询）")
    private String drawingNumber;

    /**
     * 材质
     */
    @Schema(description = "材质（支持模糊查询）")
    private String rawMaterial;

    /**
     * 有无bom
     */
    @Schema(description = "有无bom")
    private Boolean haveBom;

    /**
     * 有无工艺：0-无，1-已关联工艺，2-已关联工艺模板
     */
    @Schema(description = "有无工艺：0-无，1-已关联工艺，2-已关联工艺模板")
    private Integer haveCraft;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    private Object customFieldOne;
    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    private Object customFieldTwo;
    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    private Object customFieldThree;
    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    private Object customFieldFour;
    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    private Object customFieldFive;
    /**
     * 扩展字段6
     */
    @Schema(description = "扩展字段6")
    private Object customFieldSix;
    /**
     * 扩展字段7
     */
    @Schema(description = "扩展字段7")
    private Object customFieldSeven;
    /**
     * 扩展字段8
     */
    @Schema(description = "扩展字段8")
    private Object customFieldEight;
    /**
     * 扩展字段9
     */
    @Schema(description = "扩展字段9")
    private Object customFieldNine;
    /**
     * 扩展字段10
     */
    @Schema(description = "扩展字段10")
    private Object customFieldTen;
    /**
     * 扩展字段11
     */
    @Schema(description = "扩展字段11")
    private Object customFieldEleven;

}
