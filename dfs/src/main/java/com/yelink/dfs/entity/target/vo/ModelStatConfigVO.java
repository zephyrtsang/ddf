package com.yelink.dfs.entity.target.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.target.ModelStatConfigItemSchemeEnum;
import com.yelink.dfs.constant.target.ModelStatConfigSchemeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * 模型统计的配置
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ModelStatConfigVO {


    private Integer id;

    /**
     * 模型id 唯一的
     */
    private Integer modelId;


    /**
     *  @see ModelStatConfigSchemeEnum
     * 配置方案
     */
    private String scheme;
    private String schemeName;

    /**
     *  @see ModelStatConfigItemSchemeEnum
     * 产出数方案
     */
    private String produceScheme;
    private String produceSchemeName;

    /**
     * @see ModelStatConfigItemSchemeEnum
     * 不良数方案
     */
    private String unqualifiedScheme;
    private String unqualifiedSchemeName;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

}
