package com.yelink.dfs.open.v2.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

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
public class ModelBatchInsertDTO {

    @Schema(description = "模型类型(line-制造单元类型 device-设备类型)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模型类型不能为空")
    private String type;

    @Schema(description = "模型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模型名称不能为空")
    private String name;

    /**
     * 模型编码
     */
    @Schema(description = "模型编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模型编码不能为空")
    private String code;

//    /**
//     * 父级id
//     */
//    @Schema(hidden = true)
//    private Integer pId;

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
     * 序号
     */
    @Schema(description = "序号")
    private Integer seq;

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
     * 更新时间
     */
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    private String remark;

    /**
     * 父级Code
     */
    @Schema(description = "父级编码")
    @JsonProperty("pCode")
    private String pCode;
}
