package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.constant.target.ModelStatConfigItemSchemeEnum;
import com.yelink.dfs.constant.target.ModelStatConfigSchemeEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 模型统计的配置
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ModelStatConfigEditDTO {

    private Integer id;
    /**
     * 模型id 唯一的
     */
    @NotNull
    private Integer modelId;

    /**
     *  @see ModelStatConfigSchemeEnum
     * 配置方案
     */
    @NotEmpty
    private String scheme;

    /**
     *  @see ModelStatConfigItemSchemeEnum
     * 产出数方案
     */
    @NotEmpty
    private String produceScheme;

    /**
     * @see ModelStatConfigItemSchemeEnum
     * 不良数方案
     */
    @NotEmpty
    private String unqualifiedScheme;


}
