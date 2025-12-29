package com.yelink.dfs.open.v2.defect.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;


/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class RecordWorkOrderUnqualifiedSumInsertDTO {

    /**
     * 不良追溯码
     */
    @Schema(description = "不良追溯码")
    @TableField("sequence_id")
    private String sequenceId;

    /**
     * 工单号
     */
    @Schema(description = "工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "工单号不能为空")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 不良总数
     */
    @Schema(description = "不良总数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "不良总数不能为空")
    private Double unqualified;

    /**
     * 生产基本单元编码
     */
    @Schema(description = "生产基本单元编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "生产基本单元编码不能为空")
    @TableField("production_basic_unit_code")
    private String productionBasicUnitCode;

    /**
     * 上报工艺工序ID
     */
    @Schema(description = "上报工艺工序ID")
    @TableField("craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 工位号
     */
    @Schema(description = "工位号")
    @TableField(value = "fcode")
    private String fcode;

    /**
     * 操作员
     */
    @Schema(description = "操作员")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 上报时间
     */
    @Schema(description = "上报时间")
    @TableField(value = "create_date")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    @TableField("extend_field_one")
    private String extendFieldOne;

    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    @TableField("extend_field_two")
    private String extendFieldTwo;

    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    @TableField("extend_field_three")
    private String extendFieldThree;

    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    @TableField("extend_field_four")
    private String extendFieldFour;

    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    @TableField("extend_field_five")
    private String extendFieldFive;

    /**
     * 不良项列表
     */
    @Schema(description = "不良项列表")
    @TableField(exist = false)
    @Valid
    private List<RecordWorkOrderUnqualifiedInsertDTO> unqualifiedItems;
}
