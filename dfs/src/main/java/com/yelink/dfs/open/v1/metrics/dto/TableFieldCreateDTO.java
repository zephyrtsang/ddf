package com.yelink.dfs.open.v1.metrics.dto;

import com.yelink.dfs.constant.common.config.TableColumnDefineEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author idea
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class TableFieldCreateDTO {

    /**
     * 字段编码
     */
    @Schema(description = "字段编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fieldCode;

    /**
     * 字段中文名
     */
    @Schema(description = "字段中文名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fieldName;

    /**
     * 字段类型
     */
    @Schema(description = "字段类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fieldType;

    /**
     * 字段长度
     */
    @Schema(description = "字段长度, 字段类型为时间时不填")
    private Integer fieldLength;

    /**
     * 小数点
     */
    @Schema(description = "小数点, 字段类型为数值型时必填")
    private Integer fieldPoint;

    /**
     * 字段默认值
     */
    @Schema(description = "字段默认值")
    private String fieldDefaultValue;

    /**
     * 字段注释
     */
    @Schema(description = "字段注释")
    private String fieldRemark;

    @Schema(description = "字段定义, DIMENSION-维度, TARGET-指标，ATTACHMENT-附属信息")
    private TableColumnDefineEnum fieldDefine;


}
