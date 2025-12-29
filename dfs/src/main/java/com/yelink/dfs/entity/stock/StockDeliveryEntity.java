package com.yelink.dfs.entity.stock;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.stock.StockDeliveryStateEnum;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.open.v1.order.dto.StockDeliveryReturnDTO;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.common.unit.config.UnitFormatContainer;
import com.yelink.dfscommon.dto.dfs.GenerateRuleDetailDTO;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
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
 * 发货单
 *
 * @author zengzhengfu
 * @Date 2021-05-07 17:43
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "stockDeliveryServiceImpl", method = "getSendOrderDetail", param = "deliveryId")
@TableName("dfs_stock_delivery")
public class StockDeliveryEntity extends Model<StockDeliveryEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键id")
    @TableId(value = "delivery_id", type = IdType.AUTO)
    private Integer deliveryId;

    /**
     * 发货单号
     */
    @Schema(description = "发货单号")
    @TableField(value = "send_number")
    @OpLogField(name = "发货单号", isKey = true)
    private String sendNumber;

    /**
     * 关联出库单
     */
    @Schema(description = "关联出库单")
    // @LogTag(name = "关联出库单")
    @OpLogField(name = "关联出库单")
    @TableField(value = "output_order")
    private String outputOrder;


    /**
     * 关联销售订单
     */
    @Schema(description = "关联销售订单")
    // @LogTag(name = "关联销售订单")
    @OpLogField(name = "关联销售订单")
    @TableField(value = "sale_order_code")
    private String saleOrderCode;
    /**
     * 客户姓名
     */
    @Schema(description = "客户姓名")
    // @LogTag(name = "客户姓名")
    @OpLogField(name = "客户姓名")
    @TableField(value = "customer_name")
    private String customerName;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    // @LogTag(name = "客户编码")
    @OpLogField(name = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;

    /**
     * 客户地址
     */
    @Schema(description = "客户地址")
    @TableField(value = "customer_address")
    @OpLogField(name = "客户地址")
    private String customerAddress;

    /**
     * 客户联系方式
     */
    @Schema(description = "客户联系方式")
    @TableField(value = "customer_phone")
    @OpLogField(name = "客户联系方式")
    private String customerPhone;

    /**
     * 省份名称
     */
    @Schema(description = "省份名称")
    @TableField(value = "province_name")
    @OpLogField(name = "省份名称")
    private String provinceName;

    /**
     * 城市名称
     */
    @Schema(description = "city_name")
    @TableField(value = "city_name")
    @OpLogField(name = "城市名称")
    private String cityName;

    /**
     * 区域名称
     */
    @Schema(description = "area_name")
    @TableField(value = "area_name")
    @OpLogField(name = "区域名称")
    private String areaName;

    /**
     * 收货地址
     */
    @Schema(description = "收货地址")
    @TableField(value = "receive_address")
    @OpLogField(name = "收货地址")
    private String receiveAddress;

    /**
     * 发货人
     */
    @Schema(description = "发货人")
    // @LogTag(name = "发货人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "发货人")
    @TableField(value = "sender")
    private String sender;

    /**
     * 发货人电话
     */
    @Schema(description = "发货人电话")
    @TableField(value = "sender_phone")
    @OpLogField(name = "发货人电话")
    private String senderPhone;

    /**
     * 发货人地址
     */
    @Schema(description = "发货人地址")
    @TableField(value = "sender_address")
    @OpLogField(name = "发货人地址")
    private String senderAddress;

    /**
     * 发货单状态
     */
//    @LogTag(name = "负责人", bean = "stockDeliveryStateEnum", method = "getNameByCode")
    @Schema(description = "发货单状态")
    @TableField(value = "state")
    @OpLogField(name = "发货单状态", enumClass = StockDeliveryStateEnum.class)
    private Integer state;

    /**
     * 备注
     */
    @Schema(description = "备注")
    // @LogTag(name = "备注")
    @OpLogField(name = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 计划发货时间
     */
    @Schema(description = "计划发货时间")
    // @LogTag(name = "计划发货时间")
    @OpLogField(name = "计划发货时间", formatter = DateFormatter.class)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "plan_time")
    private Date planTime;

    /**
     * 实际发货时间
     */
    @Schema(description = "实际发货时间")
    // @LogTag(name = "实际发货时间")
    @OpLogField(name = "实际发货时间", formatter = DateFormatter.class)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "actual_time")
    private Date actualTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 发货单创建时间
     */
    @Schema(description = "发货单创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 物料明细
     */
    @Schema(description = "物料明细")
    @TableField(exist = false)
    @UnitFormatContainer
    @OpLogField(name = "绑定的物料")
    private List<StockDeliveryMaterialEntity> materialEntities;

    /**
     * 发货单状态名称
     */
    @Schema(description = "发货单状态名称")
    @TableField(exist = false)
    private String stateName;

    /**
     * 发货人姓名
     */
    @Schema(description = "发货人姓名")
    @TableField(exist = false)
    // @LogTag(name = "发货人")
    @OpLogField(name = "发货人")
    private String senderName;

    /**
     * 销售订单
     */
    @Schema(description = "销售订单")
    @TableField(exist = false)
    private SaleOrderEntity saleOrder;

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
     * 创建人名字
     */
    @Schema(description = "创建人名字")
    @TableField(exist = false)
    private String createName;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity MaterialFields;

    /**
     * 发货数量
     */
    @Schema(description = "发货数量")
    @TableField(exist = false)
    private Double amount;


    /**
     * 附件列表
     */
    @Schema(description = "附件列表")
    @TableField(exist = false)
    private List<AppendixEntity> appendixEntities;

    /**
     * 业务主体编码
     */
    @Schema(description = "业务主体编码")
    @TableField(exist = false)
    private String businessUnitCode;
    /**
     * 业务主体名称
     */
    @Schema(description = "业务主体名称")
    @TableField(exist = false)
    private String businessUnitName;

    /**
     * 使用到的编码规则id
     *
     * @param
     * @return
     */
    @TableField(exist = false)
    private Integer numberRuleId;

    @Override
    public Serializable pkVal() {
        return this.deliveryId;
    }

    public static StockDeliveryReturnDTO convertToDto(StockDeliveryEntity entity) {
        return JSON.parseObject(JSON.toJSONString(entity), StockDeliveryReturnDTO.class);
    }

}
