package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 表单字段配置表
 *
 * @author zhenghengqiu
 * @Date 2023-04-17 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_form_field_module_config")
public class FormFieldModuleConfigEntity extends Model<FormFieldModuleConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 配置的全路径编码，父级编码.子级编码
     */
    @Schema(description = "配置的全路径编码，父级编码.子级编码")
    @TableField(value = "full_path_code")
    private String fullPathCode;

    /**
     * 字段命名全路径编号
     */
    @Schema(description = "字段命名全路径编号")
    @TableField(value = "field_name_full_path_code")
    private String fieldNameFullPathCode;

    /**
     * 模块编码
     */
    @Schema(description = "模块编码")
    @TableField(value = "module_code")
    private String moduleCode;

    /**
     * 模块名称
     */
    @Schema(description = "模块名称")
    @TableField(value = "module_name")
    private String moduleName;

    /**
     * 父模块编码
     */
    @Schema(description = "父模块编码")
    @TableField(value = "parent_module_code")
    private String parentModuleCode;

    /**
     * 父模块名称
     */
    @Schema(description = "父模块名称")
    @TableField(value = "parent_module_name")
    private String parentModuleName;

    /**
     * 是否有保存按钮
     */
    @Schema(description = "是否有保存按钮")
    @TableField(value = "have_save_button")
    private Boolean haveSaveButton;

    /**
     * 是否有添加按钮
     */
    @Schema(description = "是否有添加按钮")
    @TableField(value = "have_add_button")
    private Boolean haveAddButton;

    /**
     * 排序
     */
    @Schema(description = "排序")
    @TableField(value = "sort")
    private Integer sort;

}
