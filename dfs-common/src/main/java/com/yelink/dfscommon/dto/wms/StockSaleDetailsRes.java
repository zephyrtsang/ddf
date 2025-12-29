package com.yelink.dfscommon.dto.wms;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * Description :
 *
 * @author : zcz
 * Create Date : 2022/11/8 0008 下午 23:54
 **/
@Schema
@Data
public class StockSaleDetailsRes {

    @Schema(description = "id")
    private Long id;


    /**
     * 销售订单号
     */
    @Schema(description = "销售出入库单号")
    private String orderNo;


    /**
     * 类型
     */
    @Schema(description = "类型")
    private String type;

    /**
     * 类型
     */
    @Schema(description = "类型名称")
    private String typeName;


    /**
     * 关联单据类型
     * salesIssueDoc:销售出库单
     * salesReturnReceiptDoc:销售退货入库
     * deliveryRequisition:销售出货单
     * salesOrder:销售订单
     * stockTransfer:调拨单
     */
    @Schema(description = "关联单据类型 * salesIssueDoc:销售出库单 salesReturnReceiptDoc:销售退货入库 deliveryRequisition:销售出货单 salesOrder:销售订单 stockTransfer:调拨单")
    private String refType;

    /**
     * 关联单据类型
     * salesIssueDoc:销售出库单
     * salesReturnReceiptDoc:销售退货入库
     * deliveryRequisition:销售出货单
     * salesOrder:销售订单
     * stockTransfer:调拨单
     */
    @Schema(description = "关联单据类型名称 * salesIssueDoc:销售出库单 salesReturnReceiptDoc:销售退货入库 deliveryRequisition:销售出货单 salesOrder:销售订单 stockTransfer:调拨单")
    private String refTypeName;

    /**
     * 关联单据号
     */
    @Schema(description = "关联单据号")
    private String refOrderNo;

    /**
     * 计划时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "计划时间")
    private Date planTime;


    /**
     * 实际时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "实际时间")
    private Date actualTime;

    /**
     * 申请人名称
     */
    @Schema(description = "申请人名称")
    private String applyUserName;

    /**
     * 申请人名称
     */
    @Schema(description = "申请人昵称")
    private String applyUserNickName;

    /**
     * 申请人联系电话
     */
    @Schema(description = "申请人联系电话")
    private String applyUserPhone;

    /**
     * 仓库Code
     */
    @Schema(description = "仓库Code")
    private String warehouseCode;

    /**
     * 仓库名称
     */
    @Schema(description = "仓库名称")
    private String warehouseName;

    /**
     * 仓管员名称
     */
    @Schema(description = "仓管员名称")
    private String warehouseUserName;

    /**
     * 仓管员名称
     */
    @Schema(description = "仓管员昵称")
    private String warehouseUserNickName;

    /**
     * 仓管员联系电话
     */
    @Schema(description = "仓管员联系电话")
    private String warehouseUserPhone;

    /**
     * 审批人名称
     */
    @Schema(description = "审批人名称")
    private String approverUserName;

    /**
     * 审批人昵称
     */
    @Schema(description = "审批人昵称")
    private String approverUserNickName;

    /**
     * 实际审批人名称
     */
    @Schema(description = "实际审批人名称")
    private String actualApproverUserName;

    /**
     * 实际审批人昵称
     */
    @Schema(description = "实际审批人昵称")
    private String actualApproverUserNickName;


    /**
     * 状态 0-创建 1-生效 2-完成 3-关闭 4-取消
     */
    @Schema(description = "状态 0-创建 1-生效 2-完成 3-关闭 4-取消")
    private Integer status;

    /**
     * 状态 0-创建 1-生效 2-完成 3-关闭 4-取消
     */
    @Schema(description = "状态 0-创建 1-生效 2-完成 3-关闭 4-取消")
    private String statusName;

    /**
     * 审批状态 1-待审批  2-已审批 3-已驳回
     */
    @Schema(description = "审批状态 1-待审批  2-已审批 3-已驳回")
    private Integer auditStatus;


    /**
     * 审批状态 1-待审批  2-已审批 3-已驳回
     */
    @Schema(description = "审批状态 1-待审批  2-已审批 3-已驳回")
    private String auditStatusName;

    /**
     * 审批人
     */
    @Schema(description = "审批原因", hidden = true)
    private String approvalReason;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;


    /**
     * 创建者
     */
    @Schema(description = "创建者")
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "创建时间")
    private Date createTime;


    @Schema(description = "物料列表")
    private List<SaleMaterialRes> materialList;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntity materialFields;


    /**
     * 主键
     */
    @Schema(description = "主键")
    private Integer warehouseId;


}
