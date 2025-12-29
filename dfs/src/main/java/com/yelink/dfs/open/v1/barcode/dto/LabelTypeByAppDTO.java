package com.yelink.dfs.open.v1.barcode.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LabelTypeByAppDTO {

    /**
     * 标签类型编码
     */
    @Schema(description = "标签类型编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String typeCode;

    /**
     * 标签类型名称
     */
    @Schema(description = "标签类型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String typeName;

    /**
     * 所属父类型编码
     *
     */
    @Schema(description = """
            所属父类型编码：
            单品打印
            批次打印
            单据标签打印
            其他类型""", requiredMode = Schema.RequiredMode.REQUIRED)
    private String parentTypeCode;

}
