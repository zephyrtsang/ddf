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
@TableName("dfs_form_overall_field_rule_config")
public class FormOverallFieldRuleConfigEntity extends Model<FormOverallFieldRuleConfigEntity> {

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
     * 规则所属类型（列表list/编辑-创建态edit-create/编辑-其他态edit-other/详情detail）
     */
    @Schema(description = "规则所属类型（列表list/编辑-创建态edit-create/编辑-其他态edit-other/详情detail）")
    @TableField(value = "type")
    private String type;

    /**
     * 是否显示
     */
    @Schema(description = "是否显示")
    @TableField(value = "is_show")
    private Boolean isShow;

    /**
     * 是否必填
     */
    @Schema(description = "是否必填")
    @TableField(value = "is_need")
    private Boolean isNeed;

    /**
     * 是否可编辑
     */
    @Schema(description = "是否可编辑")
    @TableField(value = "is_edit")
    private Boolean isEdit;

}
