package com.yelink.dfs.open.v1.statement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 报表数据源字段表(DfsManageSourceField)实体类
 *
 * @author makejava
 * @since 2024-07-09 15:45:47
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ManageSourceFieldDTO {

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
     * TableFieldTypeEnum
     * 字段类型
     */
    @Schema(description = "字段类型：int、double、varchar、datetime、date", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fieldType;
    /**
     * 字段长度
     */
    @Schema(description = "字段长度")
    private Integer fieldLength;
    /**
     * 小数点
     */
    @Schema(description = "小数点")
    private Integer fieldPoint;
    /**
     * 默认值
     */
    @Schema(description = "默认值")
    private String fieldDefaultValue;
    /**
     * 字段注释
     */
    @Schema(description = "字段注释")
    private String fieldRemark;
}
