package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfscommon.entity.wms.StockInventoryDetailEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-10 13:16
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomRawMaterialEntity {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    private Integer id;

    /**
     * 成品ID
     */
    @Schema(description = "成品ID")
    private Integer bomId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String code;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String bomDescribe;

    /**
     * 用量：分子
     * 所需物料数量
     */
    @Schema(description = "所需物料数量")
    private Double num;


    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private Integer type;

    /**
     * 参考数量
     */
    @Schema(description = "参考数量")
    private Double referenceNum;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    private Double planNum;

    /**
     * 计划数量 用于web端计划数量
     */
    @Schema(description = "计划数量")
    private Double planAmount;

    /**
     * 实际数量
     */
    @Schema(description = "实际数量")
    private Double actualNum;
    /**
     * 仓库总数量
     */
    @Schema(description = "仓库总数量")
    private Double allQuantity;


    /**
     * 物料Id
     */
    @Schema(description = "物料Id")
    private Integer materialId;

    /**
     * 领料申请数量
     */
    @Schema(description = "领料申请数量")
    private Double applyQuantity;
    /**
     * 领料数量
     */
    @Schema(description = "领料数量")
    private Double takeOutQuantity;
    /**
     * 退料数量
     */
    @Schema(description = "退料数量")
    private Double returnQuantity;
    /**
     * 当前领用数量
     */
    @Schema(description = "当前领用数量")
    private Double curUseQuantity;

    @Schema(description = "当前库存数量")
    private Double stockQuantity;

    @Schema(description = "物料数量扣除库存后是否齐套")
    private Boolean isComplete;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntity materialFields;

    /**
     * bom子项类型
     */
    @Schema(description = "bom子项类型")
    private String bomType;

    /**
     * bom子项类型名称
     */
    @Schema(description = "bom子项类型名称")
    private String bomTypeName;

    /**
     * 工序编号
     */
    @Schema(description = "工序编号")
    private String procedureCode;

    /**
     * bom单号
     */
    @Schema(description = "bom单号")
    private String bomNum;

    /**
     * bom版本
     */
    @Schema(description = "bom版本")
    private String version;

    /**
     * 固定损耗
     */
    @Schema(description = "固定损耗")
    private Double fixedDamage;

    /**
     * 用量：分母
     */
    @Schema(description = "用量：分母")
    private Double number;

    /**
     * 用量 = 系数num/分母number
     */
    @Schema(description = "用量")
    private Double useNum;

    /**
     * 所在仓库
     */
    @Schema(description = "所在仓库")
    private List<Integer> warehouseIds;

    @Schema(description = "库存明细")
    private List<StockInventoryDetailEntity> stockInventoryDetailEntities;

    /**
     * 多级bom的子bom
     *  生产订单[编辑、详情tab页] 展示多级bom
     */
    @Schema(description = "多级bom的子bom")
    private List<BomRawMaterialEntity> children;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 替代物id（多个则按逗号分隔）
     */
    @Schema(description = "替代物id（多个则按逗号分隔）")
    private String replaceMaterialId;

    /**
     * 通过父BOM的系数与该层系数换算而来的新的系数
     */
    @TableField(exist = false)
    private RationalDTO rational;

    /**
     * 扩展字段1
     */
    //@TableField(value = "extend_one")
    private String extendOne;

    /**
     * BOM物料行扩展字段2
     */
    @Schema(description = "BOM物料行扩展字段1")
    @TableField(value = "extend_one")
    private String bomMaterialExtendOne;


    public void setBomMaterialExtendOne(String bomMaterialExtendOne) {
        this.bomMaterialExtendOne = bomMaterialExtendOne;
        this.extendOne = bomMaterialExtendOne;
    }

    public void setExtendOne(String extendOne) {
        this.bomMaterialExtendOne = extendOne;
        this.extendOne = extendOne;
    }

    /**
     * BOM物料行扩展字段2
     */
    @Schema(description = "BOM物料行扩展字段2")
    @TableField(value = "bom_material_extend_two")
    private String bomMaterialExtendTwo;

    /**
     * BOM物料行扩展字段3
     */
    @Schema(description = "BOM物料行扩展字段3")
    @TableField(value = "bom_material_extend_three")
    private String bomMaterialExtendThree;

    /**
     * BOM物料行扩展字段4
     */
    @Schema(description = "BOM物料行扩展字段4")
    @TableField(value = "bom_material_extend_four")
    private String bomMaterialExtendFour;

    /**
     * BOM物料行扩展字段5
     */
    @Schema(description = "BOM物料行扩展字段5")
    @TableField(value = "bom_material_extend_five")
    private String bomMaterialExtendFive;

    /**
     * BOM物料行扩展字段6
     */
    @Schema(description = "BOM物料行扩展字段6")
    @TableField(value = "bom_material_extend_six")
    private String bomMaterialExtendSix;

    /**
     * BOM物料行扩展字段7
     */
    @Schema(description = "BOM物料行扩展字段7")
    @TableField(value = "bom_material_extend_seven")
    private String bomMaterialExtendSeven;

    /**
     * BOM物料行扩展字段8
     */
    @Schema(description = "BOM物料行扩展字段8")
    @TableField(value = "bom_material_extend_eight")
    private String bomMaterialExtendEight;

    /**
     * BOM物料行扩展字段9
     */
    @Schema(description = "BOM物料行扩展字段9")
    @TableField(value = "bom_material_extend_nine")
    private String bomMaterialExtendNine;

    /**
     * BOM物料行扩展字段10
     */
    @Schema(description = "BOM物料行扩展字段10")
    @TableField(value = "bom_material_extend_ten")
    private String bomMaterialExtendTen;
}
