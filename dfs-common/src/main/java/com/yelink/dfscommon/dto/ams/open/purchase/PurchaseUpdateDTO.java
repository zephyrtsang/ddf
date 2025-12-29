package com.yelink.dfscommon.dto.ams.open.purchase;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.dto.ams.purchase.PurchaseMaterialDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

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
public class PurchaseUpdateDTO {

    /**
     * id
     */
    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Integer id;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    private String supplierName;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    private String supplierCode;

    /**
     * 供应商联系方式
     */
    @Schema(description = "供应商联系方式")
    private String supplierPhone;

    /**
     * 供应商地址
     */
    @Schema(description = "供应商地址")
    private String supplierAddr;

    /**
     * 采购需求编号
     */
    @Schema(description = "采购需求编号")
    private String requestCode;

    /**
     * 采购单号
     */
    @Schema(description = "采购单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "采购单号不能为空")
    private String purchaseCode;

    /**
     * 采购员
     */
    @Schema(description = "采购员")
    private String buyer;

    /**
     * 采购员联系方式
     */
    @Schema(description = "采购员联系方式")
    private String buyerPhone;

    /**
     * 计划采购时间
     */
    @Schema(description = "计划采购时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planTime;

    /**
     * 状态（1-创建 2-发放 3-完成 4-关闭 5-取消）
     */
    @Schema(description = "状态（1-创建 2-发放 3-完成 4-关闭 5-取消）")
    private Integer state;

    /**
     * 实际采购时间
     */
    @Schema(description = "实际采购时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "实际采购时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date realTime;

    /**
     * 采购类型（正常采购：0，临时采购：1）
     */
    @Schema(description = "采购类型（正常采购：0，临时采购：1）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "采购类型不能为空")
    private Integer purchaseType;

    /**
     * 贸易条件ID
     */
    @Schema(description = "贸易条件ID")
    private Integer tradeId;


    /**
     * 收款条件ID
     */
    @Schema(description = "收款条件ID")
    private Integer collectId;


    /**
     * 付款条件ID
     */
    @Schema(description = "付款条件ID")
    private Integer payId;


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
     * 生效时间
     */
    @Schema(description = "生效时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date releaseTime;

    /**
     * 关联的实际原料列表（包含订单绑定的原料、自行添加的原料）
     */
    @Schema(description = "关联的实际原料列表（包含订单绑定的原料、自行添加的原料）")
    private List<PurchaseMaterialDTO> requestMaterialEntities;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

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
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

}
