package com.yelink.dfs.entity.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 扫描批次后展示给前端的对象
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PackageCodePrintDTO {
    /**
     * 包装码
     */
    @Schema(description = "包装码")
    private String code;

    /**
     * 包装工单编号
     */
    @Schema(description = "包装工单编号")
    private String packageOrderNumber;

    /**
     * 标签规则id
     */
    @Schema(description = "标签规则id")
    private Integer ruleId;

}
