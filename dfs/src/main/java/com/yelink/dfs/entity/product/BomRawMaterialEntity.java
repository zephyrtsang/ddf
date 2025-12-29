package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.common.validate.FieldValueValidate;
import com.yelink.dfscommon.entity.dfs.RationalDTO;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.utils.Rational;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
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
// @LogTag(bean = "bomRawMaterialServiceImpl", method = "getById", param = "id")
@TableName("dfs_bom_raw_material")
public class BomRawMaterialEntity extends Model<BomRawMaterialEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    @OpLogField(name = "id", isKey = true)
    private Integer id;

    /**
     * bomId
     */
    @Schema(description = "bomId")
    @TableField(value = "bom_id")
    private Integer bomId;

    /**
     * 自己的bomId
     */
    @Schema(description = "子物料的bomId")
    @TableField(exist = false)
    private Integer relatedBomId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "code")
    // @LogTag(isKey = true, name = "物料编码")
    @OpLogField(name = "物料编码", isKey = true)
    private String code;

    /**
     * 描述
     */
    @Schema(description = "描述")
    @TableField(value = "bom_describe")
    @OpLogField(name = "描述")
    private String bomDescribe;


    /**
     * 用量：分子
     */
    @Schema(description = "用量：分子")
    @TableField(value = "num")
    // @LogTag(name = "用量：分子")
    @OpLogField(name = "用量：分子")
    private BigDecimal num;


    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    // @LogTag(name = "备注")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    private Integer type;

    /**
     * 参考数量
     */
    @Schema(description = "参考数量")
    @TableField(exist = false)
    private Double referenceNum;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    @TableField(exist = false)
    private Double planNum;

    /**
     * 实际数量
     */
    @Schema(description = "实际数量")
    @TableField(exist = false)
    private Double actualNum;
    /**
     * 仓库总数量
     */
    @Schema(description = "仓库总数量")
    @TableField(exist = false)
    private Double allQuantity;

    /**
     * 物料Id
     */
    @Schema(description = "物料Id")
    @TableField(exist = false)
    private Integer materialId;

    /**
     * 领料申请数量
     */
    @Schema(description = "领料申请数量")
    @TableField(exist = false)
    private Double applyQuantity;
    /**
     * 领料数量
     */
    @Schema(description = "领料数量")
    @TableField(exist = false)
    private Double takeOutQuantity;
    /**
     * 退料数量
     */
    @Schema(description = "退料数量")
    @TableField(exist = false)
    private Double returnQuantity;
    /**
     * 当前领用数量
     */
    @Schema(description = "当前领用数量")
    @TableField(exist = false)
    private Double curUseQuantity;
    /**
     * 当前库存数量
     */
    @Schema(description = "当前库存数量")
    @TableField(exist = false)
    private Double stockQuantity;

    @Schema(description = "物料数量扣除库存后是否齐套")
    @TableField(exist = false)
    private Boolean isComplete;

    /**
     * 多级bom的子bom
     */
    @Schema(description = "多级bom的子bom")
    @TableField(exist = false)
    private List<BomRawMaterialEntity> children;

    /**
     * 生产工单多级bom对应的物料数量
     */
    @Schema(description = "生产工单多级bom对应的物料数量")
    @TableField(exist = false)
    private BigDecimal workOrderMaterialQuantity;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;


    /**
     * bom子项类型
     */
    @Schema(description = "bom子项类型")
    @TableField(value = "bom_type")
    // @LogTag(name = "bom子项类型")
    @OpLogField(name = "bom子项类型")
    private String bomType;

    /**
     * bom子项类型名称
     */
    @TableField(exist = false)
    private String bomTypeName;

    /**
     * 工序编号
     */
    @Schema(description = "工序编号")
    @TableField(value = "procedure_code")
    // @LogTag(name = "工序编号")
    @OpLogField(name = "工序编号")
    private String procedureCode;

    /**
     * bom单号
     */
    @Schema(description = "bom单号")
    @TableField(value = "bom_num")
    // @LogTag(name = "bom单号")
    @OpLogField(name = "bom单号")
    private String bomNum;

    /**
     * bom版本
     */
    @Schema(description = "bom版本")
    @TableField(value = "version")
    // @LogTag(name = "bom版本")
    @OpLogField(name = "bom版本")
    private String version;

    /**
     * 固定损耗
     */
    @Schema(description = "固定损耗")
    @TableField(value = "fixed_damage")
    // @LogTag(name = "固定损耗")
    @OpLogField(name = "固定损耗")
    private Double fixedDamage;

    /**
     * 预估损耗率
     */
    @Schema(description = "预估损耗率")
    @TableField(value = "loss_rate")
    // @LogTag(name = "损耗率")
    @OpLogField(name = "损耗率")
    private Double lossRate;

    /**
     * 用量：分母
     */
    @Schema(description = "用量：分母")
    @TableField(value = "number")
    // @LogTag(name = "用量：分母")
    @OpLogField(name = "用量：分母")
    private BigDecimal number;

    /**
     * 用量 = 系数num/分母number
     */
    @Schema(description = "用量")
    @TableField(exist = false)
    private Double useNum;

    /**
     * 替代物id（多个则按逗号分隔）
     */
    @Schema(description = "替代物id（多个则按逗号分隔）")
    @TableField(exist = false)
    @FieldValueValidate(regex = "\\d+")
    private String replaceMaterialId;

    /**
     * 特征参数
     */
    @Schema(description = "特征参数")
    @TableField(exist = false)
    private SkuEntity skuEntity;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 扩展字段1
     */
    @TableField(exist = false)
    private String extendOne;

    /**
     * BOM物料行扩展字段1
     */
    @Schema(description = "BOM物料行扩展字段1")
    @TableField(value = "extend_one")
    @OpLogField(name = "BOM物料行扩展字段1")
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
    @OpLogField(name = "BOM物料行扩展字段2")
    private String bomMaterialExtendTwo;

    /**
     * BOM物料行扩展字段3
     */
    @Schema(description = "BOM物料行扩展字段3")
    @TableField(value = "bom_material_extend_three")
    @OpLogField(name = "BOM物料行扩展字段3")
    private String bomMaterialExtendThree;

    /**
     * BOM物料行扩展字段4
     */
    @Schema(description = "BOM物料行扩展字段4")
    @TableField(value = "bom_material_extend_four")
    @OpLogField(name = "BOM物料行扩展字段4")
    private String bomMaterialExtendFour;

    /**
     * BOM物料行扩展字段5
     */
    @Schema(description = "BOM物料行扩展字段5")
    @TableField(value = "bom_material_extend_five")
    @OpLogField(name = "BOM物料行扩展字段5")
    private String bomMaterialExtendFive;

    /**
     * BOM物料行扩展字段6
     */
    @Schema(description = "BOM物料行扩展字段6")
    @TableField(value = "bom_material_extend_six")
    @OpLogField(name = "BOM物料行扩展字段6")
    private String bomMaterialExtendSix;

    /**
     * BOM物料行扩展字段7
     */
    @Schema(description = "BOM物料行扩展字段7")
    @TableField(value = "bom_material_extend_seven")
    @OpLogField(name = "BOM物料行扩展字段7")
    private String bomMaterialExtendSeven;

    /**
     * BOM物料行扩展字段8
     */
    @Schema(description = "BOM物料行扩展字段8")
    @TableField(value = "bom_material_extend_eight")
    @OpLogField(name = "BOM物料行扩展字段8")
    private String bomMaterialExtendEight;

    /**
     * BOM物料行扩展字段9
     */
    @Schema(description = "BOM物料行扩展字段9")
    @TableField(value = "bom_material_extend_nine")
    @OpLogField(name = "BOM物料行扩展字段9")
    private String bomMaterialExtendNine;

    /**
     * BOM物料行扩展字段10
     */
    @Schema(description = "BOM物料行扩展字段10")
    @TableField(value = "bom_material_extend_ten")
    @OpLogField(name = "BOM物料行扩展字段10")
    private String bomMaterialExtendTen;

    /**
     * BOM物料行扩展字段1
     */
    @Schema(description = "BOM物料行扩展字段1名称")
    @TableField(exist = false)
    private String bomMaterialExtendOneName;

    /**
     * BOM物料行扩展字段2
     */
    @Schema(description = "BOM物料行扩展字段2名称")
    @TableField(exist = false)
    private String bomMaterialExtendTwoName;

    /**
     * BOM物料行扩展字段3
     */
    @Schema(description = "BOM物料行扩展字段3名称")
    @TableField(exist = false)
    private String bomMaterialExtendThreeName;

    /**
     * BOM物料行扩展字段4
     */
    @Schema(description = "BOM物料行扩展字段4名称")
    @TableField(exist = false)
    private String bomMaterialExtendFourName;

    /**
     * BOM物料行扩展字段5
     */
    @Schema(description = "BOM物料行扩展字段5名称")
    @TableField(exist = false)
    private String bomMaterialExtendFiveName;

    /**
     * BOM物料行扩展字段6
     */
    @Schema(description = "BOM物料行扩展字段6名称")
    @TableField(exist = false)
    private String bomMaterialExtendSixName;

    /**
     * BOM物料行扩展字段7
     */
    @Schema(description = "BOM物料行扩展字段7名称")
    @TableField(exist = false)
    private String bomMaterialExtendSevenName;

    /**
     * BOM物料行扩展字段8
     */
    @Schema(description = "BOM物料行扩展字段8名称")
    @TableField(exist = false)
    private String bomMaterialExtendEightName;

    /**
     * BOM物料行扩展字段9
     */
    @Schema(description = "BOM物料行扩展字段9名称")
    @TableField(exist = false)
    private String bomMaterialExtendNineName;

    /**
     * BOM物料行扩展字段10
     */
    @Schema(description = "BOM物料行扩展字段10名称")
    @TableField(exist = false)
    private String bomMaterialExtendTenName;

    /**
     * 通过父BOM的系数与该层系数换算而来的新的系数
     */
    @TableField(exist = false)
    private RationalDTO rational;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    /**
     * 父BOM的分子分母和该对象的分子分母进行通分，获得新的分子分母,组装成rational
     */
    public void calRational(Rational rational) {
        Rational thisRational = new Rational(this.getNum().doubleValue(), this.getNumber().doubleValue());
        Rational mulitiply = rational.mulitiply(thisRational);
        this.rational = RationalDTO.builder().numerator(mulitiply.getNumerator()).denominator(mulitiply.getDenominator()).build();
    }

}
