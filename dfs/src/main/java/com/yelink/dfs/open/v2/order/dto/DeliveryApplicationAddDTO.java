package com.yelink.dfs.open.v2.order.dto;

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
 * @author zengzhengfu
 * @Date 2021-05-10 10:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryApplicationAddDTO {

    /**
     * 申请单号
     */
    @Schema(description = "申请单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "申请单号不能为空")
    private String applicationNum;

    /**
     * 销售订单id
     */
    @Schema(description = "销售订单id",hidden = true)
    private Integer saleOrderId;

    /**
     * 订单编号(销售订单)
     */
    @Schema(description = "订单编号(销售订单)",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "申请单号不能为空")
    private String saleOrderNumber;

    /**
     * 计划出货时间
     */
    @Schema(description = "计划出货时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "计划出货时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planDeliveryTime;

    @Schema(description = "客户编码",hidden = true)
    private String customerCode;

    @Schema(description = "客户名称",hidden = true)
    private String customerName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     *
     * 单据类型
     */
    @Schema(description = "单据类型")
    private String orderType;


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

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 关联物料
     */
    @Schema(description = "关联物料", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<DeliveryApplicationMaterialAddDTO> materialEntities;

    /**
     * 申请人
     */
    @Schema(description = "申请人")
    private String applicant;

    /**
     * 仓库编码
     */
    @Schema(description = "仓库编码")
    private String warehouseCode;

}
