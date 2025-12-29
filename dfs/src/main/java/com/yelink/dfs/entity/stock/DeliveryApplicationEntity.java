package com.yelink.dfs.entity.stock;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.open.v1.order.dto.DeliveryApplicationDTO;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.common.unit.config.UnitFormatContainer;
import com.yelink.dfscommon.constant.dfs.order.DeliveryApplicationStateEnum;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownOrderStateEnum;
import com.yelink.dfscommon.dto.dfs.GenerateRuleDetailDTO;
import com.yelink.dfscommon.dto.pushdown.writeback.PushDownOrder;
import com.yelink.dfscommon.entity.wms.StockInventoryDetailEntity;
import com.yelink.oplog.formatter.DateFormatter;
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
// @LogTag(bean = "deliveryApplicationServiceImpl", method = "getDeliveryApplicationDetail", param = "id")
@TableName("dfs_delivery_application")
public class DeliveryApplicationEntity extends Model<DeliveryApplicationEntity> implements PushDownOrder {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 申请单号
     */
    @Schema(description = "申请单号")
    @TableField(value = "application_num")
    @OpLogField(name = "申请单号", isKey = true)
    private String applicationNum;

    /**
     * 订单id
     */
    @Schema(description = "订单id")
    @TableField(value = "sale_order_id")
    private Integer saleOrderId;

    /**
     * 订单编号(销售订单)
     */
    @Schema(description = "订单编号(销售订单)")
    // @LogTag(name = "订单编号")
    @OpLogField(name = "订单编号")
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    /**
     *
     * 单据类型
     */
    @TableField(value = "order_type")
    private String orderType;

    /**
     * 单据类型
     */
    @TableField(exist = false)
    @OpLogField(name = "单据类型")
    private String orderTypeName;


    /**
     * 业务类型
     */
    @TableField(value = "business_type")
    private String businessType;

    /**
     * 业务类型
     */
    @TableField(exist = false)
    @OpLogField(name = "业务类型")
    private String businessTypeName;


    /**
     * 计划出货时间
     */
    @Schema(description = "计划出货时间")
    // @LogTag(name = "计划出货时间")
    @OpLogField(name = "计划出货时间", formatter = DateFormatter.class)
    @TableField(value = "plan_delivery_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planDeliveryTime;

    /**
     * 状态
     * {@link DeliveryApplicationStateEnum}
     */
    @Schema(description = "状态  1-创建，4-生效 5-完成 6-关闭 7-取消", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "state")
    @OpLogField(name = "状态", enumClass = DeliveryApplicationStateEnum.class)
    private Integer state;

    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;

    @Schema(description = "客户名称")
    @TableField(value = "customer_name")
    private String customerName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    // @LogTag(name = "备注")
    @OpLogField(name = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 状态
     */
    @Schema(description = "状态")
    @TableField(exist = false)
    // @LogTag(name = "状态")
    private String stateName;

    /**
     * 销售订单名称
     */
    @Schema(description = "销售订单名称")
    @TableField(exist = false)
    private String saleOrderName;

    /**
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    @TableField(exist = false)
    private String createByName;

    /**
     * 更新人姓名
     */
    @Schema(description = "更新人姓名")
    @TableField(exist = false)
    private String updateByName;

    /**
     * 关联物料
     */
    @Schema(description = "关联物料")
    @TableField(exist = false)
    @UnitFormatContainer
    @OpLogField(name = "绑定的物料")
    private List<DeliveryApplicationMaterialEntity> materialEntities;

    /**
     * 关联物料
     */
    @Schema(description = "关联物料")
    @TableField(exist = false)
    @UnitFormatContainer
    private DeliveryApplicationMaterialEntity deliveryApplicationMaterialEntity;

    /**
     * 审核人
     */
    @Schema(description = "审批人")
    @TableField(value = "approver")
    // @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "审批人")
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    @TableField(exist = false)
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @TableField(value = "actual_approver")
    // @LogTag(name = "审核人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "实际审批人")
    private String actualApprover;

    /**
     * 实际审批人签名地址
     */
    @Schema(description = "实际审批人签名地址")
    @TableField(exist = false)
    private String actualApproverSignatureUrl;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    @TableField(exist = false)
    private String actualApproverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @TableField(value = "approval_status")
    // @LogTag(name = "审批状态")
    @OpLogField(name = "审批状态", enumClass = ApprovalStatusEnum.class)
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    @TableField(exist = false)
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    @TableField(value = "approval_suggestion")
    // @LogTag(name = "审批建议")
    @OpLogField(name = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @OpLogField(name = "审批时间", formatter = DateFormatter.class)
    private Date approvalTime;


    /**
     * 物料
     */
    @Schema(description = "物料")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 物料数量
     */
    @Schema(description = "物料数量")
    @TableField(exist = false)
    private Double materialNum;

    /**
     * 物料关联仓库
     */
    @TableField(exist = false)
    private List<StockInventoryDetailEntity> stockInventoryDetailEntities;

    /**
     * 申请人
     */
    @Schema(description = "申请人")
    @TableField(value = "applicant")
    @OpLogField(name = "申请人")
    private String applicant;

    /**
     * 申请人名称
     */
    @Schema(description = "申请人名称")
    @TableField(exist = false)
    private String applicantName;

    /**
     * 仓库编码
     */
    @Schema(description = "仓库编码")
    @TableField(value = "warehouse_code")
    @OpLogField(name = "仓库编码")
    private String warehouseCode;

    /**
     * 使用到的编码规则id
     *
     * @param
     * @return
     */
    @TableField(exist = false)
    private Integer numberRuleId;

    /**
     * 销售出货单单扩展字段1
     */
    @Schema(description = "销售出货单单扩展字段1")
    @TableField(value = "delivery_application_extend_field_one")
    @OpLogField(name = "销售出货单单扩展字段1")
    private String deliveryApplicationExtendFieldOne;
    /**
     * 销售出货单单扩展字段2
     */
    @Schema(description = "销售出货单单扩展字段2")
    @TableField(value = "delivery_application_extend_field_two")
    @OpLogField(name = "销售出货单单扩展字段2")
    private String deliveryApplicationExtendFieldTwo;
    /**
     * 销售出货单单扩展字段3
     */
    @Schema(description = "销售出货单单扩展字段3")
    @TableField(value = "delivery_application_extend_field_three")
    @OpLogField(name = "销售出货单单扩展字段3")
    private String deliveryApplicationExtendFieldThree;
    /**
     * 销售出货单单扩展字段4
     */
    @Schema(description = "销售出货单单扩展字段4")
    @TableField(value = "delivery_application_extend_field_four")
    @OpLogField(name = "销售出货单单扩展字段4")
    private String deliveryApplicationExtendFieldFour;
    /**
     * 销售出货单单扩展字段5
     */
    @Schema(description = "销售出货单单扩展字段5")
    @TableField(value = "delivery_application_extend_field_five")
    @OpLogField(name = "销售出货单单扩展字段5")
    private String deliveryApplicationExtendFieldFive;
    /**
     * 销售出货单单扩展字段6
     */
    @Schema(description = "销售出货单单扩展字段6")
    @TableField(value = "delivery_application_extend_field_six")
    @OpLogField(name = "销售出货单单扩展字段6")
    private String deliveryApplicationExtendFieldSix;
    /**
     * 销售出货单单扩展字段7
     */
    @Schema(description = "销售出货单单扩展字段7")
    @TableField(value = "delivery_application_extend_field_seven")
    @OpLogField(name = "销售出货单单扩展字段7")
    private String deliveryApplicationExtendFieldSeven;
    /**
     * 销售出货单单扩展字段8
     */
    @Schema(description = "销售出货单单扩展字段8")
    @TableField(value = "delivery_application_extend_field_eight")
    @OpLogField(name = "销售出货单单扩展字段8")
    private String deliveryApplicationExtendFieldEight;
    /**
     * 销售出货单单扩展字段9
     */
    @Schema(description = "销售出货单单扩展字段9")
    @TableField(value = "delivery_application_extend_field_nine")
    @OpLogField(name = "销售出货单单扩展字段9")
    private String deliveryApplicationExtendFieldNine;
    /**
     * 销售出货单单扩展字段10
     */
    @Schema(description = "销售出货单单扩展字段10")
    @TableField(value = "delivery_application_extend_field_ten")
    @OpLogField(name = "销售出货单单扩展字段10")
    private String deliveryApplicationExtendFieldTen;


    /**
     * 物料数量（单据下物料数量之和）
     */
    @TableField(exist = false)
    private Double sumSalesQuantity;
    /**
     * 物料数量（单据下物料数量之和）
     */
    @TableField(exist = false)
    private Double sumAmount;
    /**
     * 关联物料行中最早的要货日期
     */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date earliestRequireGoodsDate;
    /**
     * 是否提交审批，默认否
     */
    @TableField(exist = false)
    private Boolean isSubmitApprove;
    /**
     * 外部审批编号
     */
    @Schema(description = "外部审批编号")
    @TableField("outer_approve_number")
    @OpLogField(name = "外部审批编号")
    private String outerApproveNumber;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public static DeliveryApplicationDTO convertToDto(DeliveryApplicationEntity entity) {
        return JSON.parseObject(JSON.toJSONString(entity), DeliveryApplicationDTO.class);
    }

    @Override
    public PushDownOrderStateEnum calPushDownOrderState() {

        if(state == null) {
            return null;
        }
        DeliveryApplicationStateEnum stateEnum = DeliveryApplicationStateEnum.getByCode(state);
        switch (stateEnum) {
            case RELEASED:
                return PushDownOrderStateEnum.RELEASED;
            case FINISHED:
                return PushDownOrderStateEnum.FINISHED;
            case CLOSED:
                return PushDownOrderStateEnum.CLOSED;
            case CANCELED:
                return PushDownOrderStateEnum.CANCELED;
            default:
                return null;
        }
    }
}
