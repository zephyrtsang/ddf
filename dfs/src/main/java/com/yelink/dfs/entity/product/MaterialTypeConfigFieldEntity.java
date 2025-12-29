package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.ApiTransformEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangxiaocheng
 * @Description 物料类型可配置字段配置表
 * @Date 2022/5/6 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_material_type_config_field")
public class MaterialTypeConfigFieldEntity extends Model<MaterialTypeConfigFieldEntity> {
    private static final long serialVersionUID = 1L;


    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键id")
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
     * 字段编码
     */
    @TableField(value = "field_code")
    @Schema(description = "字段编码")
    private String fieldCode;

    /**
     * 字段名称
     */
    @TableField(value = "field_name")
    @Schema(description = "字段名称")
    private String fieldName;

    /**
     * 字段类型
     */
    @TableField(value = "field_type")
    @Schema(description = "字段类型")
    private String fieldType;

    /**
     * 是否启用
     */
    @TableField(value = "is_using")
    @Schema(description = "是否启用")
    private Boolean isUsing;

    /**
     * 是否必填
     */
    @TableField(value = "is_not_null")
    @Schema(description = "是否必填")
    private Boolean isNotNull;

    /**
     * 是否可修改
     */
    @TableField(value = "is_change")
    @Schema(description = "是否可修改")
    private Boolean isChange;


    /**
     * 默认值
     */
    @TableField(value = "default_value")
    @Schema(description = "默认值")
    private String defaultValue;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @Schema(description = "备注")
    private String remark;

    /**
     * 输入框类型，单选，多选，输入框
     * select，select-multiple，input
     */
    @Schema(description = "输入框类型，单选，多选，输入框 \n" +
            "对应为 select，select-multiple，input")
    @TableField(value = "input_type")
    private String inputType;

    /**
     * 可选值来源类型，接口、枚举、公式
     * 对应为api、table、formula
     */
    @Schema(description = "可选值来源类型，接口、枚举、公式\n" +
            "对应为api、table、formula")
    @TableField(value = "option_values_type")
    private String optionValuesType;

    /**
     * 关联API编码
     */
    @Schema(description = "关联API编码")
    @TableField(value = "related_api_code")
    private String relatedApiCode;

    @Schema(description = "关联API对象")
    @TableField(exist = false)
    private ApiTransformEntity relatedApiEntity;

    /**
     * 全选值
     */
    @Schema(description = "全选值")
    @TableField(value = "all_option")
    private String allOption;

    /**
     * 取值公式
     */
    @Schema(description = "取值公式")
    @TableField(value = "formula")
    private String formula;

    @Schema(description = "子项类型")
    @TableField(value = "sub_type")
    private String subType;

    /**
     * 关联的物料扩展字段是否启用
     */
    @Schema(description = "关联的物料扩展字段是否启用")
    @TableField(exist = false)
    private Boolean relatedFieldEnable;

    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
