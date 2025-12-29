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
 * @Description 物料可配置字段表
 * @Date 2022/5/6 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_material_config_field")
@Deprecated
public class MaterialConfigFieldEntity extends Model<MaterialConfigFieldEntity> {
    private static final long serialVersionUID = 1L;


    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 字段编码
     */
    @TableField(value = "field_code")
    private String fieldCode;

    /**
     * 默认字段名
     */
    @TableField(value = "default_field_name")
    private String defaultFieldName;

    /**
     * 字段名称
     */
    @TableField(value = "field_name")
    private String fieldName;

    /**
     * 字段类型
     */
    @TableField(value = "field_type")
    private String fieldType;

    /**
     * 是否启用
     */
    @TableField(value = "is_using")
    private Boolean isUsing;

    /**
     * 是否必填
     */
    @TableField(value = "is_not_null")
    private Boolean isNotNull;

    /**
     * 是否可修改
     */
    @TableField(value = "is_change")
    private Boolean isChange;

    /**
     * 默认值
     */
    @TableField(value = "default_value")
    private String defaultValue;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 备注
     */
    @TableField(value = "remark")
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


    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
