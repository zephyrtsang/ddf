package com.yelink.dfscommon.dto.ams.open.purchase;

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
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-07 21:21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseRequestUpdateDTO {

    /**
     * 采购需求ID
     */
    @Schema(description = "采购需求ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "采购需求ID不能为空")
    private Integer id;

    /**
     * 订单ID
     */
    @Schema(description = "订单ID")
    private String orderId;

    /**
     * 状态（创建1-审核2-批准3-发放4-完成5-关闭6-取消7）
     */
    @Schema(description = "状态（创建1-审核2-批准3-发放4-完成5-关闭6-取消7）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "状态不能为空")
    private Integer state;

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
     * 采购需求单号
     */
    @Schema(description = "采购需求单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "采购需求单号不能为空")
    private String requestNum;

    /**
     * 关联的实际原料列表（包含订单绑定的物料、自行添加的物料）
     */
    @Schema(description = "关联的实际原料列表（包含订单绑定的物料、自行添加的物料）")
    private List<PurchaseRequestMaterialDTO> requestMaterialEntities;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    private String approvalSuggestion;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 单据类型，saleOrder：销售订单；productOrder：生产订单
     */
    @Schema(description = "单据类型，saleOrder：销售订单；productOrder：生产订单")
    private String orderNumType;

}
