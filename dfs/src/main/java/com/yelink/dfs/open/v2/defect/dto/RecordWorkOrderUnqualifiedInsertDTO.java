package com.yelink.dfs.open.v2.defect.dto;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class RecordWorkOrderUnqualifiedInsertDTO {

    /**
     * 质检方案id
     */
    @Schema(description = "质检方案id")
    private Integer schemeId;

    /**
     * 不良项编码
     */
    @Schema(description = "不良项编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "不良项编码不能为空")
    private String defectCode;

    /**
     * 不良项个数
     */
    @Schema(description = "不良项个数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "不良项个数不能为空")
    private Double defectCount;

    /**
     * 不良项图片地址
     */
    @Schema(description = "不良项图片地址")
    private List<String> picUrls;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    @TableField(value = "record_work_order_unqualified_extend_one")
    private String recordWorkOrderUnqualifiedExtendOne;

    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    @TableField(value = "record_work_order_unqualified_extend_two")
    private String recordWorkOrderUnqualifiedExtendTwo;

    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    @TableField(value = "record_work_order_unqualified_extend_three")
    private String recordWorkOrderUnqualifiedExtendThree;

    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    @TableField(value = "record_work_order_unqualified_extend_four")
    private String recordWorkOrderUnqualifiedExtendFour;

    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    @TableField(value = "record_work_order_unqualified_extend_five")
    private String recordWorkOrderUnqualifiedExtendFive;


}
