package com.yelink.dfs.open.v1.craft.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-04-06 19:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftUpdateDTO {

    /**
     * 工艺id
     */
    @Schema(description = "工艺id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "工艺id不能为空")
    private Integer craftId;

    /**
     * 工艺编号
     */
    @Schema(description = "工艺编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "工艺编码不能为空")
    private String craftCode;

    /**
     * 工艺版本号
     */
    @Schema(description = "工艺版本号")
    private String craftVersion;

    /**
     * 工艺名称
     */
    @Schema(description = "工艺名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "工艺名称不能为空")
    private String name;

    /**
     * 物料（成品/半成品）id
     */
    @Schema(description = "物料（成品/半成品）id")
    private Integer materialId;

    /**
     * 生产品物料编号
     */
    @Schema(description = "生产品物料编号")
    private String materialCode;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String craftDesc;

    /**
     * 有效期开始时间
     */
    @Schema(description = "有效期开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date validityFrom;

    /**
     * 有效期结束时间
     */
    @Schema(description = "有效期结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date validityTo;

    /**
     * 工艺状态（1-创建 2-已审核 3-已批准 4-发放）
     */
    @Schema(description = "工艺状态（1-创建 2-已审核 3-已批准 4-发放）")
    private Integer state;

    /**
     * 生产状态
     */
    @Schema(description = "生产状态(testProduction-试产,massProduction-量产)")
    private String productionState;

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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private String stateName;

    /**
     * 创建人中文名
     */
    @Schema(description = "创建人中文名")
    private String createByNickname;

    /**
     * 修改人中文名
     */
    @Schema(description = "修改人中文名")
    private String updateByNickname;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    private String actualApproverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 工序控制检查
     */
    @Schema(description = "工序控制检查")
    private Boolean procedureControllerCheck;

    /**
     * 工艺扩展字段
     */
    @Schema(description = "工艺扩展字段")
    private String extend;

    /**
     * 是否是模板，默认否
     */
    @Schema(description = "是否是模板，默认否")
    @TableField(value = "is_template")
    private Boolean isTemplate;

    public interface Insert {
    }

    public interface Update {
    }
}
