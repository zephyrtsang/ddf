package com.yelink.dfs.open.v2.unit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/9/23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UnitInsertDTO {

    /**
     * 单位名称
     */
    @Schema(description = "单位名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "单位名称不能为空")
    private String name;

    /**
     * 码值
     */
    @Schema(description = "码值")
    private String code;

    /**
     * 单位精度位数
     */
    @Schema(description = "单位精度位数")
    private String unit;

    /**
     * 值(多个按逗号分隔)
     */
    @Schema(description = "舍入类型\n进位--CEILING\n" +
            "舍位--FLOOR\n" +
            "四舍五入--HALF_UP")
    private String value;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String des;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

}
