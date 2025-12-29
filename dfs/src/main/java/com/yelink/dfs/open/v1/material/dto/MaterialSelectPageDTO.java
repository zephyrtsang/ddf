package com.yelink.dfs.open.v1.material.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

/**
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialSelectPageDTO {

    /**
     * 当前页，默认1
     */
    @Schema(description = "当前页，默认1")
    private Integer current;

    /**
     * 每页显示条数，默认20
     */
    @Schema(description = "每页显示条数，默认20")
    private Integer size;

    public Integer getSize() {
        return size == null ? 100 : size;
    }

    public Integer getCurrent() {
        return current == null ? 1 : current;
    }

    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建开始时间 yyyy-MM-dd HH:mm:ss")
    private String createStartTime;
    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建结束时间 yyyy-MM-dd HH:mm:ss")
    private String createEndTime;
    /**
     * 更新时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "更新开始时间 yyyy-MM-dd HH:mm:ss")
    private String updateStartTime;
    /**
     * 更新时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "更新结束时间 yyyy-MM-dd HH:mm:ss")
    private String updateEndTime;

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
     * 分类（采购品-purchase  生产品-product）(多个逗号分割)
     */
    @Schema(description = "分类（采购品-purchase  生产品-product）(多个逗号分割)")
    protected String sorts;

    /**
     * 全量物料编码
     */
    @Schema(description = "全量物料编码")
    protected String fullCode;

    /**
     * 物料编码（根据生成规则生成或输入）
     */
    @Schema(description = "物料编码(支持模糊查询)")
    private String code;

    /**
     * 物料类型
     */
    @Schema(description = "物料类型")
    private Integer type;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称(支持模糊查询)")
    private String name;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格(支持模糊查询)")
    private String standard;

    /**
     * 单位
     */
    @Schema(hidden = true)
    private String comp;

    public void setComp(String comp) {
        if(StringUtils.isNotBlank(comp)){
            this.comp = comp;
            this.unitOne = comp;
        }
    }
    /**
     * 单位
     */
    @Schema(description = "单位,传单位名称(该单位需要在dfs中创建,支持模糊查询)")
    private String unitOne;


    /**
     * 单位2
     */
    @Schema(hidden = true)
    private String unit;
    public void setUnit(String unit) {
        if(StringUtils.isNotBlank(unit)){
            this.unit = unit;
            this.unitTwo = unit;
        }
    }
    /**
     * 单位2
     */
    @Schema(description = "单位2,支持模糊查询")
    private String unitTwo;
    /**
     * 版本
     */
    @Schema(description = "版本(支持模糊查询)")
    private String version;

    /**
     * 分类（采购品-purchase  生产品-product）
     */
    @Schema(description = "分类（purchase-采购品  product-生产品 outsourcing-委外品）")
    private String sort;

    /**
     * 物料等级
     */
    @Schema(description = "物料等级")
    private String level;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;


    /**
     * 是否为辅料
     */
    @Schema(description = "是否为辅料")
    private Boolean isAuxiliaryMaterial;

    /**
     * 图号
     */
    @Schema(description = "图号")
    private String drawingNumber;

    /**
     * 该物料单价
     */
    @Schema(description = "该物料单价")
    private Double materialPrice;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 材质
     */
    @Schema(description = "材质")
    private String rawMaterial;

    /**
     * 损耗率
     */
    @Schema(description = "损耗率")
    private Double loseRate;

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
