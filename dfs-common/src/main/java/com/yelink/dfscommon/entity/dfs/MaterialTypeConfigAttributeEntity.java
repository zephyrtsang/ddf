package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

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
@TableName("dfs_material_type_config_attribute")
public class MaterialTypeConfigAttributeEntity extends Model<MaterialTypeConfigAttributeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @Schema(description = "ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 物料类型id
     */
    @TableField(value = "material_type_id")
    @Schema(description = "物料类型id")
    private Integer materialTypeId;

    /**
     * 物料类型
     */
    @TableField(value = "material_type_name")
    @Schema(description = "物料类型")
    private String materialTypeName;

    /**
     * 物料属性编码
     */
    @Schema(description = "物料属性编码")
    @TableField(value = "attribute_code")
    private String attributeCode;

    /**
     * 物料属性名称
     */
    @Schema(description = "物料属性名称")
    @TableField(exist = false)
    private String attributeName;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）")
    @TableField(exist = false)
    private Integer state;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    protected String stateName;

    /**
     * 描述
     */
    @Schema(description = "描述")
    @TableField(exist = false)
    private String description;

    /**
     * 数据类型：number, string, boolean
     */
    @Schema(description = "数据类型")
    @TableField(exist = false)
    private String dataType;

    /**
     * 数据类型名称
     */
    @Schema(description = "数据类型名称")
    @TableField(exist = false)
    protected String dataTypeName;

    /**
     * 单位
     */
    @Schema(description = "单位")
    @TableField(exist = false)
    private String unit;

    /**
     * 输入框类型，单选，多选，输入框
     */
    @Schema(description = "输入框类型，单选，多选，输入框")
    @TableField(exist = false)
    private String inputType;

    /**
     * 输入框类型名称
     */
    @Schema(description = "输入框类型名称")
    @TableField(exist = false)
    protected String inputTypeName;

    /**
     * 值范围
     */
    @Schema(description = "值范围")
    @TableField(value = "value_range")
    private String valueRange;

    /**
     * 可选值，逗号分隔
     */
    @Schema(description = "可选值，逗号分隔")
    @TableField(value = "option_values")
    private String optionValues;

    /**
     * 默认值
     */
    @Schema(description = "默认值")
    @TableField(value = "value")
    private String value;

    /**
     * 父级分类编码
     */
    @Schema(description = "父级分类编码")
    @TableField(exist = false)
    private String parentCode;

    /**
     * 父级分类名称
     */
    @Schema(description = "父级分类名称")
    @TableField(exist = false)
    private String parentName;

    /**
     * 父级分类全路径编码，以"."拼接
     */
    @Schema(description = "父级分类全路径编码")
    @TableField(exist = false)
    private String fullParentCode;

    /**
     * 父级分类全路径名称，以"/"拼接
     */
    @Schema(description = "父级分类全路径名称")
    @TableField(exist = false)
    private String fullParentName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 更新人名称
     */
    @Schema(description = "更新人名称")
    @TableField(exist = false)
    private String updateByName;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    private String createByName;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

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
