package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * 物料sku关联表
 *
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_material_auxiliary_attr_sku")
public class MaterialAuxiliaryAttrSkuEntity extends Model<MaterialAuxiliaryAttrSkuEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "物料编码不能为空")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * skuId
     */
    @Schema(description = "skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * skuCode
     */
    @Schema(description = "skuCode")
    @TableField(value = "sku_code")
    private String skuCode;

    /**
     * skuName
     */
    @Schema(description = "skuName")
    @TableField(value = "sku_name")
    private String skuName;

    /**
     * 特征参数编号
     */
    @Schema(description = "特征参数编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "特征参数编号不能为空")
    @TableField(value = "auxiliary_attr_code")
    private String auxiliaryAttrCode;

    /**
     * 特征参数名称
     */
    @Schema(description = "特征参数名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "特征参数名称不能为空")
    @TableField(value = "auxiliary_attr_name")
    private String auxiliaryAttrName;


    /**
     * 特征值编码
     */
    @Schema(description = "特征值编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "特征值编码不能为空")
    @TableField(value = "value_code")
    private String valueCode;

    /**
     * 特征值名称
     */
    @Schema(description = "特征值名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "特征值名称不能为空")
    @TableField(value = "value_name")
    private String valueName;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
