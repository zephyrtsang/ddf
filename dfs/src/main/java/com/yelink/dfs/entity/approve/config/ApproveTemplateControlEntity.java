package com.yelink.dfs.entity.approve.config;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.entity.approve.config.dto.ApproveControlOptionDTO;
import com.yelink.dfscommon.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_approve_template_control")
public class ApproveTemplateControlEntity extends Model<ApproveTemplateControlEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 节点的全路径编码，父级编码.子级编码
     */
    @Schema(description = "节点的全路径编码，父级编码.子级编码")
    @TableField("full_path_code")
    private String fullPathCode;

    /**
     * 模板ID
     */
    @Schema(description = "模板ID")
    @TableField("template_id")
    private Integer templateId;

    /**
     * 控件类型
     */
    @Schema(description = "控件类型")
    @TableField("control")
    private String control;

    /**
     * 控件类型名称
     */
    @Schema(description = "控件类型名称")
    @TableField(exist = false)
    private String controlTypeName;

    /**
     * 控件类型2
     */
    @Schema(description = "控件类型2")
    @TableField("control_two")
    private String controlTwo;

    /**
     * 外部系统控件ID
     */
    @Schema(description = "外部系统控件ID")
    @TableField("outer_control_id")
    private String outerControlId;

    /**
     * 控件名称
     */
    @Schema(description = "控件名称")
    @TableField("name")
    private String name;

    /**
     * 控件说明
     */
    @Schema(description = "控件说明")
    @TableField("description")
    private String description;

    /**
     * 是否必填，0否1是
     */
    @Schema(description = "是否必填，0否1是")
    @TableField("is_require")
    private Integer isRequire;

    /**
     * 是否参与打印，0否1是。0-合并成一行打印，1-拆分成多行打印（明细控件）
     */
    @Schema(description = "是否参与打印，0否1是。0-合并成一行打印，1-拆分成多行打印（明细控件）")
    @TableField("is_print")
    private Integer isPrint;

    /**
     * 父控件ID
     */
    @Schema(description = "父控件ID")
    @TableField("parent_outer_control_id")
    private String parentOuterControlId;

    /**
     * 序号
     */
    @Schema(description = "序号")
    @TableField("seq")
    private Integer seq;

    /**
     * 可选值选项
     */
    @Schema(description = "可选值选项")
    @TableField("option_values")
    private String optionValues;

    /**
     * 模块编码
     */
    @Schema(description = "模块编码")
    @TableField("module_code")
    private String moduleCode;

    /**
     * 业务字段编码
     */
    @Schema(description = "业务字段编码")
    @TableField("field_code")
    private String fieldCode;

    /**
     * 业务字段名称
     */
    @Schema(description = "业务字段名称")
    @TableField(exist = false)
    private String fieldName;

    public String getKey() {
        if (StringUtils.isNotBlank(fieldCode)) {
            return fullPathCode + Constants.UNDER_LINE + moduleCode + Constants.UNDER_LINE + fieldCode;
        }
        return "";
    }

    /**
     * 是否是外部系统添加
     */
    @Schema(description = "是否是外部系统添加")
    @TableField("is_outer_add")
    private Boolean isOuterAdd;

    public Boolean getIsOuterAdd() {
        if (isOuterAdd == null) {
            return false;
        }
        return isOuterAdd;
    }

    /**
     * 可选值列表
     */
    @Schema(description = "可选值列表")
    @TableField(exist = false)
    private List<ApproveControlOptionDTO> options;

    /**
     * 子控件列表
     */
    @Schema(description = "子控件列表")
    @TableField(exist = false)
    private List<ApproveTemplateControlEntity> children;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
