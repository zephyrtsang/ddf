package com.yelink.dfscommon.dto.common.config;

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
public class FormOverallInsertDTO implements Serializable {

    /**
     * 全局配置自定义名称
     */
    @Schema(description = "全局配置自定义名称")
    private String fieldCustomName;

    /**
     * 输入框类型，单选，多选
     */
    @Schema(description = "输入框类型，单选，多选")
    private String inputType;

    /**
     * 说明
     */
    @Schema(description = "说明")
    private String remark;

    /**
     * 排序
     */
    @Schema(description = "排序")
    private Integer sort;

    /**
     * 关联的全局规则
     */
    private List<FormOverallFieldRuleConfigEntity> ruleConfigEntities;

    /**
     * 取值配置
     */
    private FormFieldOptionDTO optionDTO;
}
