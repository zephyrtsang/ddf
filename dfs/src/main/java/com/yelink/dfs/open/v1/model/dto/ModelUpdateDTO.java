package com.yelink.dfs.open.v1.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-03-02 14:17
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ModelUpdateDTO {

    /**
     * 主键
     */
    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Integer id;

    /**
     * 类型:area、grid、line、facility
     */
    @Schema(description = "模型类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模型类型不能为空")
    private String type;

    /**
     * 模型名称
     */
    @Schema(description = "模型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模型名称不能为空")
    private String name;

    /**
     * 模型图片
     */
    @Schema(description = "模型图片")
    private String modelImg;

    /**
     * 仿真图
     */
    @Schema(description = "仿真图")
    private String simulationImg;

    /**
     * 模型编号
     */
    @Schema(description = "模型编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模型编号不能为空")
    private String code;

    /**
     * 序号
     */
    @Schema(description = "序号")
    private Integer seq;

    /**
     * 父id
     */
    @Schema(description = "父id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "pid不能为空")
    private Integer pid;

    /**
     * 批次号
     */
    @Schema(description = "批次号")
    private String batchNumber;

    /**
     * 理论工作效率
     */
    @Schema(description = "理论工作效率")
    private Double theoryEfficiency;

    /**
     * 标准工时
     */
    @Schema(description = "标准工时")
    private Integer workingHours;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 告警定义编码
     */
    @Schema(description = "告警定义编码")
    private List<String> alarmDefinitionCodes;
}
