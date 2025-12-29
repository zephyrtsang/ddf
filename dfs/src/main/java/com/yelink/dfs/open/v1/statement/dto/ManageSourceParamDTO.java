package com.yelink.dfs.open.v1.statement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 报表api数据源查询参数(DfsManageSourceParam)实体类
 *
 * @author makejava
 * @since 2024-07-09 15:45:48
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ManageSourceParamDTO {
    /**
     * 字段编码
     */
    @Schema(description = "字段编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String paramCode;
    /**
     * 字段中文名
     */
    @Schema(description = "字段中文名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String paramName;
    /**
     * TableFieldTypeEnum
     * 字段类型,字符、日期
     */
    @Schema(description = "字段类型，int、double、varchar、datetime、date", requiredMode = Schema.RequiredMode.REQUIRED)
    private String paramType;
    /**
     * 日期类型查询，开始时间字段
     */
    @Schema(description = "日期类型查询，开始时间字段。字段类型为datetime、date时,必传")
    private String paramStartTimeField;
    /**
     * 日期类型查询，结束时间字段
     */
    @Schema(description = "日期类型查询，结束时间字段。字段类型为datetime、date时,必传")
    private String paramEndTimeField;
    /**
     * 备注
     */
    @Schema(description = "备注")
    private String paramRemark;
}
