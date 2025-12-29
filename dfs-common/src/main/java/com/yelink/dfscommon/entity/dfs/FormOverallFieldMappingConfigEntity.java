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
 * 全局表单字段配置关联规则表
 *
 * @author zhuangwq
 * @Date 2024-11-08 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_form_overall_field_mapping_config")
public class FormOverallFieldMappingConfigEntity extends Model<FormOverallFieldMappingConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 全局配置关联的id
     */
    @Schema(description = "全局配置关联的id")
    @TableField(value = "relate_overall_id")
    private Integer relateOverallId;

    /**
     * 单据所属表单路由
     */
    @Schema(description = "单据所属表单路由")
    @TableField(value = "route")
    private String route;

    /**
     * 字段所属的对应单据类型编码
     */
    @Schema(description = "字段所属的对应单据类型编码")
    @TableField(value = "order_type")
    private String orderType;

    /**
     * 字段所属的对应单据类型
     */
    @Schema(description = "字段所属的对应单据类型名称")
    @TableField(value = "order_type_name")
    private String orderTypeName;

    /**
     * 单据字段编码
     */
    @Schema(description = "单据字段编码")
    @TableField(value = "field_code")
    private String fieldCode;

    /**
     * 单据字段源名称
     */
    @Schema(description = "单据字段源名称")
    @TableField(value = "field_name")
    private String fieldName;

}
