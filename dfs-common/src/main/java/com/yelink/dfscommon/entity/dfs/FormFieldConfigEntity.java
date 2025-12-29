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
@TableName("dfs_form_field_config")
public class FormFieldConfigEntity extends Model<FormFieldConfigEntity> {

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
     * 字段编码
     */
    @Schema(description = "字段编码")
    @TableField(value = "field_code")
    private String fieldCode;

    /**
     * 字段名称
     */
    @Schema(description = "字段名称")
    @TableField(value = "field_name")
    private String fieldName;

    /**
     * 类型编号
     */
    @Schema(description = "类型编号")
    @TableField(value = "type_code")
    private String typeCode;

    /**
     * 类型名称
     */
    @Schema(description = "类型名称")
    @TableField(value = "type_name")
    private String typeName;

    /**
     * 是否展示
     */
    @Schema(description = "是否展示")
    @TableField(value = "is_show")
    private Boolean isShow;

    /**
     * 模块编码
     */
    @Schema(description = "模块编码")
    @TableField(value = "module_code")
    private String moduleCode;

}
