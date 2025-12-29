package com.yelink.dfs.entity.supplier;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.constant.supplier.SupplierMaterialStateEnum;
import com.yelink.dfs.entity.product.MaterialEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @Date 2021-04-07 15:26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_supplier_material")
// @LogTag(bean = "supplierMaterialServiceImpl", method = "getById", param = "id")
public class SupplierMaterialEntity extends Model<SupplierMaterialEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 供应商ID
     */
    @TableField(value = "supplier_id")
    private Integer supplierId;

    /**
     * 供应商编号
     */
    @TableField(value = "supplier_code")
    @OpLogField(name = "供应商编号", isKey = true)
    private String supplierCode;

    /**
     * 原料ID
     */
    @TableField(value = "material_id")
    private Integer materialId;

    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    @OpLogField(name = "物料编码", isKey = true)
    private String materialCode;

    /**
     * ERP关联物料行id
     */
    @Schema(description = "ERP关联物料行id")
    @TableField(value = "external_material_id")
    private String externalMaterialId;

    /**
     * 供应商物料编码
     */
    @TableField(value = "supplier_material_code")
    @OpLogField(name = "供应商物料编码")
    private String supplierMaterialCode;

    /**
     * 供应商物料名称
     */
    @TableField(value = "supplier_material_name")
    @OpLogField(name = "供应商物料名称")
    private String supplierMaterialName;

    /**
     * 供应商物料规格
     */
    @TableField(value = "supplier_material_standard")
    @OpLogField(name = "供应商物料规格")
    private String supplierMaterialStandard;

    /**
     * 状态
     */
    @TableField(value = "state")
    @OpLogField(name = "状态", enumClass = SupplierMaterialStateEnum.class)
    private Integer state;

    /**
     * 状态名称
     */
    @TableField(exist = false)
    private String stateName;

    /**
     * 物料相关字段
     */
    @TableField(exist = false)
    private MaterialEntity materialFields;

    @TableField(value = "supplier_material_extend_field_one", updateStrategy = FieldStrategy.ALWAYS)
    @OpLogField(name = "供应商物料扩展字段1")
    private String supplierMaterialExtendFieldOne;

    @TableField(value = "supplier_material_extend_field_two", updateStrategy = FieldStrategy.ALWAYS)
    @OpLogField(name = "供应商物料扩展字段2")
    private String supplierMaterialExtendFieldTwo;

    @TableField(value = "supplier_material_extend_field_three", updateStrategy = FieldStrategy.ALWAYS)
    @OpLogField(name = "供应商物料扩展字段3")
    private String supplierMaterialExtendFieldThree;

    @TableField(value = "supplier_material_extend_field_four", updateStrategy = FieldStrategy.ALWAYS)
    @OpLogField(name = "供应商物料扩展字段4")
    private String supplierMaterialExtendFieldFour;

    @TableField(value = "supplier_material_extend_field_five", updateStrategy = FieldStrategy.ALWAYS)
    @OpLogField(name = "供应商物料扩展字段5")
    private String supplierMaterialExtendFieldFive;

    @TableField(value = "supplier_material_extend_field_six", updateStrategy = FieldStrategy.ALWAYS)
    @OpLogField(name = "供应商物料扩展字段6")
    private String supplierMaterialExtendFieldSix;

    @TableField(value = "supplier_material_extend_field_seven", updateStrategy = FieldStrategy.ALWAYS)
    @OpLogField(name = "供应商物料扩展字段7")
    private String supplierMaterialExtendFieldSeven;

    @TableField(value = "supplier_material_extend_field_eight", updateStrategy = FieldStrategy.ALWAYS)
    @OpLogField(name = "供应商物料扩展字段8")
    private String supplierMaterialExtendFieldEight;

    @TableField(value = "supplier_material_extend_field_nine", updateStrategy = FieldStrategy.ALWAYS)
    @OpLogField(name = "供应商物料扩展字段9")
    private String supplierMaterialExtendFieldNine;

    @TableField(value = "supplier_material_extend_field_ten", updateStrategy = FieldStrategy.ALWAYS)
    @OpLogField(name = "供应商物料扩展字段10")
    private String supplierMaterialExtendFieldTen;
    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
