package com.yelink.dfscommon.dto.common.config;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.yelink.dfscommon.entity.dfs.FormOverallFieldMappingConfigEntity;
import com.yelink.dfscommon.entity.dfs.FormOverallFieldRuleConfigEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 字段选项配置dto
 *
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OverallFormFieldDetailVO implements Serializable {

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 全局配置自定义名称
     */
    @Schema(description = "全局配置自定义名称")
    @TableField(value = "field_custom_name")
    private String fieldCustomName;

    /**
     * 说明
     */
    @Schema(description = "说明")
    @TableField(value = "remark")
    private String remark;

    /**
     * 排序
     */
    @Schema(description = "排序")
    @TableField(value = "sort")
    private Integer sort;

    /**
     * 关联的全局规则
     */
    @TableField(exist = false)
    private List<FormOverallFieldRuleConfigEntity> ruleConfigEntities;

    /**
     * 取值配置
     */
    @TableField(exist = false)
    private FormFieldOptionDTO optionDTO;

    /**
     * 下推映射列表
     */
    @TableField(exist = false)
    private List<FormOverallFieldMappingConfigEntity> mappingConfigEntities;


}
