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

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ProductionLineUpdateDTO {

    /**
     * 生产线id
     */
    @Schema(description = "生产线id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "生产线id不能为空")
    private Integer productionLineId;

    /**
     * 生产线编号
     */
    @Schema(description = "生产线编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "生产线编号不能为空")
    private String productionLineCode;

    /**
     * 厂区id
     */
    @Schema(description = "厂区id")
    private Integer aid;

    /**
     * 车间id
     */
    @Schema(description = "车间id")
    private Integer gid;

    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    private Integer workCenterId;


    /**
     * 产线类型ID
     */
    @Schema(description = "产线类型ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "产线类型ID不能为空")
    private Integer modelId;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "产线名称不能为空")
    private String name;

    /**
     * 位置
     */
    @Schema(description = "位置")
    private String place;

    /**
     * 负责人账户
     */
    @Schema(description = "负责人账户", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "负责人账户不能为空")
    private String magName;

    /**
     * 负责人真实姓名
     */
    @Schema(description = "负责人真实姓名")
    private String magNickname;

    /**
     * 负责人电话
     */
    @Schema(description = "负责人电话")
    private String magPhone;

    /**
     * 是否计算oee
     */
    @Schema(description = "是否计算oee")
    private Boolean isCalOee;

    @Schema(description = "是否计算节拍")
    private Boolean isCalBeat;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

}
