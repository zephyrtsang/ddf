package com.yelink.dfs.entity.sys.dto;

import cn.hutool.core.util.StrUtil;
import com.yelink.dfs.constant.common.config.TableColumnDefineEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Optional;

/**
 * @description: 表结构创建对象
 * @author:
 * @time:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class TableFieldDTO {

    /**
     * 唯一标识
     */
    @Schema(description = "唯一标识")
    private Integer id;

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
    @Schema(description = "字段长度", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer fieldLength;

    /**
     * 小数点
     */
    @Schema(description = "小数点", requiredMode = Schema.RequiredMode.REQUIRED)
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

    /**
     * 外部映射字段
     */
    @Schema(description = "外部映射字段")
    private String fieldMapping;

    /**
     * 组装建表时所需的字段sql
     */
    @Schema(hidden = true)
    private String fieldSql;

    @Schema(description = "字段定义")
    private TableColumnDefineEnum fieldDefine;

    public String getFieldDefineName() {
        return Optional.ofNullable(fieldDefine).map(TableColumnDefineEnum::getName).orElse(null);
    }



    /**
     * 自动转换外部映射（默认下划线转驼峰）
     */
    public String calFieldMapping() {
        return Optional.ofNullable(fieldMapping).orElse(StrUtil.toCamelCase(this.fieldCode));
    }
}
