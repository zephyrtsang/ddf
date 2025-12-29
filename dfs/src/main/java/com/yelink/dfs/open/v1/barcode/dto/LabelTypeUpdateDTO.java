package com.yelink.dfs.open.v1.barcode.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LabelTypeUpdateDTO {

    /**
     * 标签类型编号
     */
    @Schema(description = "标签类型编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String typeCode;

    /**
     * 标签类型名称
     */
    @Schema(description = "标签类型名称")
    private String typeName;

    /**
     * tag
     */
    private List<String> tags;

    /**
     * 调用对外接口路径
     */
    @Schema(description = "调用对外接口路径")
    private String openUrl;

}
