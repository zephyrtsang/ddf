package com.yelink.dfscommon.dto.wms;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StockSaleUpdateReq {

    @Schema(description = "id")
    private Long id;

    /**
     * 销售出入库单号
     */
    private String orderNo;

    /**
     * 关联单据号
     */
    private String refOrderNo;


    /**
     * 关联单据类型
     */
    private String refType;
    /**
     * 计划时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "计划时间")
    private Date planTime;


    /**
     * 申请人名称
     */
    @Schema(description = "申请人名称")
    private String applyUserName;

    /**
     * 实际时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualTime;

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
     * 仓库名称
     */
    @Schema(description = "仓库名称")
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
     * 审批人名称
     */
    @Schema(description = "审批人昵称")
    private String approverUserNickName;

    /**
     * 实际审批人名称
     */
    private String actualApproverUserName;

    /**
     * 实际审批人名称
     */
    private String actualApproverUserNickName;
    /**
     * 状态 0-创建 1-生效 2-完成 3-关闭 4-取消
     */
    @Schema(description = "状态 0-创建 1-生效 2-完成 3-关闭 4-取消")
    private Integer status;

    /**
     * 审批状态 1-待审批  2-已审批 3-已驳回
     */
    private Integer auditStatus;

    /**
     * 审批时间
     */
    private Date auditTime;

    /**
     * 是否已删除 0-否 1-是
     */
    private Integer deleted;

    /**
     * 创建者
     */
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新者
     */
    private String modifyBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date modifyTime;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;


    @Schema(description = "物料列表")
    private List<SaleMaterialReq> materialList;

    /**
     * 类型
     * stockSaleOut:销售出库单
     * salesReturnReceiptDoc:销售退货入库
     */
    private String type;
    /**
     * 审批原因
     */
    private String approvalReason;

    /**
     * 类型
     */
    private String inOrOutType;

    private String effectBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date  effectTime;

    private String completeBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date  completeTime;

    private Double planNum;
    @Schema(description = "物料编码")
    private String code;
    @Schema(description = "skuId")
    private Integer skuId;
    @Schema(description = "仓库id")
    private Integer warehouseId;

}
