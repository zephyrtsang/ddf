package com.yelink.dfs.open.v1.metrics.vo;

import com.yelink.dfs.constant.sys.TableFieldTypeEnum;
import com.yelink.dfs.open.v1.metrics.dto.TableFieldCreateDTO;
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
public class TableFieldCreateVO {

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
    private TableFieldTypeEnum fieldType;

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
     * 小数点
     */
    @Schema(description = "小数点, 字段类型为数值型时必填")
    private Integer fieldPoint;

    public TableFieldCreateDTO covert() {
        TableFieldCreateDTO result = TableFieldCreateDTO.builder()
                .fieldCode(fieldCode)
                .fieldName(fieldName)
                .fieldPoint(fieldPoint)
                .fieldDefaultValue(fieldDefaultValue)
                .fieldRemark(fieldRemark)
                // 映射
                .fieldType(fieldType.getType())
                .fieldLength(fieldType.getDefaultLength())
                .build();
        if(fieldPoint == null && TableFieldTypeEnum.isNumberType(result.getFieldType())) {
            result.setFieldPoint(fieldType.getDefaultPoint());
        }
        return result;
    }
}
