package com.yelink.dfs.open.v2.order.dto;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.open.v1.order.dto.DeliveryApplicationDTO;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.constant.dfs.order.DeliveryApplicationStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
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
public class DeliveryApplicationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "主键id")
    private Integer id;

    /**
     * 申请单号
     */
    @Schema(description = "申请单号")
    private String applicationNum;

    /**
     * 订单id
     */
    @Schema(description = "订单id")
    private Integer saleOrderId;

    /**
     * 订单编号(销售订单)
     */
    @Schema(description = "订单编号(销售订单)")
    private String saleOrderNumber;

    /**
     *
     * 单据类型
     */
    @Schema(description = "单据类型")
    private String orderType;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型名称")
    private String orderTypeName;


    /**
     * 业务类型
     */
    @Schema(description = "业务类型")
    private String businessType;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型")
    private String businessTypeName;


    /**
     * 计划出货时间
     */
    @Schema(description = "计划出货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planDeliveryTime;

    /**
     * 状态
     * {@link DeliveryApplicationStateEnum}
     */
    @Schema(description = "状态  1-创建，4-生效 5-完成 6-关闭 7-取消", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer state;

    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "客户名称")
    private String customerName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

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
     * 状态
     */
    @Schema(description = "状态")
    private String stateName;

    /**
     * 销售订单名称
     */
    @Schema(description = "销售订单名称")
    private String saleOrderName;

    /**
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    private String createByName;

    /**
     * 更新人姓名
     */
    @Schema(description = "更新人姓名")
    private String updateByName;

    /**
     * 关联物料
     */
    @Schema(description = "关联物料")
    private List<DeliveryApplicationMaterialVO> materialEntities;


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
     * 实际审批人签名地址
     */
    @Schema(description = "实际审批人签名地址")
    private String actualApproverSignatureUrl;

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
    // @LogTag(name = "审批建议")
    @OpLogField(name = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;


    /**
     * 物料
     */
    @Schema(description = "物料")
    private MaterialEntity materialFields;

    /**
     * 物料数量
     */
    @Schema(description = "物料数量")
    private Double materialNum;


    /**
     * 申请人
     */
    @Schema(description = "申请人")
    private String applicant;

    /**
     * 申请人名称
     */
    @Schema(description = "申请人名称")
    private String applicantName;

    /**
     * 仓库编码
     */
    @Schema(description = "仓库编码")
    private String warehouseCode;


    /**
     * 销售出货单单扩展字段1
     */
    @Schema(description = "销售出货单单扩展字段1")
    private String deliveryApplicationExtendFieldOne;
    /**
     * 销售出货单单扩展字段2
     */
    @Schema(description = "销售出货单单扩展字段2")
    private String deliveryApplicationExtendFieldTwo;
    /**
     * 销售出货单单扩展字段3
     */
    @Schema(description = "销售出货单单扩展字段3")
    private String deliveryApplicationExtendFieldThree;
    /**
     * 销售出货单单扩展字段4
     */
    @Schema(description = "销售出货单单扩展字段4")
    private String deliveryApplicationExtendFieldFour;
    /**
     * 销售出货单单扩展字段5
     */
    @Schema(description = "销售出货单单扩展字段5")
    private String deliveryApplicationExtendFieldFive;
    /**
     * 销售出货单单扩展字段6
     */
    @Schema(description = "销售出货单单扩展字段6")
    private String deliveryApplicationExtendFieldSix;
    /**
     * 销售出货单单扩展字段7
     */
    @Schema(description = "销售出货单单扩展字段7")
    private String deliveryApplicationExtendFieldSeven;
    /**
     * 销售出货单单扩展字段8
     */
    @Schema(description = "销售出货单单扩展字段8")
    private String deliveryApplicationExtendFieldEight;
    /**
     * 销售出货单单扩展字段9
     */
    @Schema(description = "销售出货单单扩展字段9")
    private String deliveryApplicationExtendFieldNine;
    /**
     * 销售出货单单扩展字段10
     */
    @Schema(description = "销售出货单单扩展字段10")
    private String deliveryApplicationExtendFieldTen;


    /**
     * 销售数量（单据下物料数量之和）
     */
    @Schema(description = "销售数量（单据下物料销售数量之和）")
    private Double sumSalesQuantity;
    /**
     * 物料数量（单据下物料数量之和）
     */
    @Schema(description = "物料数量（单据下物料数量之和）")
    private Double sumAmount;
    /**
     * 关联物料行中最早的要货日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @Schema(description = "关联物料行中最早的要货日期")
    private Date earliestRequireGoodsDate;
    /**
     * 是否提交审批，默认否
     */
    @Schema(description = "是否提交审批，默认否")
    private Boolean isSubmitApprove;
    /**
     * 外部审批编号
     */
    @Schema(description = "外部审批编号")
    private String outerApproveNumber;



    public static DeliveryApplicationDTO convertToDto(DeliveryApplicationVO entity) {
        return JSON.parseObject(JSON.toJSONString(entity), DeliveryApplicationDTO.class);
    }

}
