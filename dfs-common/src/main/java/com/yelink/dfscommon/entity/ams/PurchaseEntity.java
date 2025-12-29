package com.yelink.dfscommon.entity.ams;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.common.unit.config.UnitFormatContainer;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.entity.wms.StockInAndOutEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 采购订单
 * @author zhuangweiqin
 * @Date 2021-04-07 21:21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@LogTag(bean = "purchaseServiceImpl", method = "getPurchaseByCode", param = "purchaseCode")
@TableName("ams_purchase")
public class PurchaseEntity extends Model<PurchaseEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 存在项目合同 0 不存在 1 存在
     */
    @Schema(description = "存在项目合同")
    @TableField(value = "project_contract")
    private Boolean projectContract;

    /**
     * 项目定义ID
     */
    @Schema(description = "项目定义ID")
    @TableField(exist = false)
    private String projectDefineId;

    /**
     * 合同ID
     */
    @Schema(description = "合同ID")
    @TableField(exist = false)
    private String contractId;

    /**
     * 项目名称
     */
    @TableField(exist = false)
    private String projectDefineName;

    /**
     * 合同名称
     */
    @TableField(exist = false)
    private String contractName;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    @TableField(value = "supplier_name")
    private String supplierName;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    @TableField(value = "supplier_code")
    private String supplierCode;

    /**
     * 供应商联系方式
     */
    @Schema(description = "供应商联系方式")
    @TableField(value = "supplier_phone")
    private String supplierPhone;

    /**
     * 供应商地址
     */
    @Schema(description = "供应商地址")
    @TableField(value = "supplier_addr")
    private String supplierAddr;

    /**
     * 关联单据单号（逗号分隔）
     *  采购需求编号、委外订单单号、销售订单
     */
    @Schema(description = "采购需求编号")
    @TableField(value = "request_code")
    private String requestCode;
    /**
     * 前端传的关联单据单号
     */
    @ExcelIgnore
    @TableField(exist = false)
    private List<String> requestNum;

    /**
     * 关联类型
     */
    @Schema(description = "关联类型")
    @ExcelIgnore
    @TableField(value = "related_type")
    private String relatedType;

    /**
     * 关联类型
     */
    @Schema(description = "关联类型")
    @TableField(exist = false)
    private String relatedTypeName;

    /**
     * 采购单号
     */
    @Schema(description = "采购单号")
    @TableField(value = "purchase_code")
    private String purchaseCode;

    /**
     * 采购员
     */
    @Schema(description = "采购员")
    @TableField(value = "buyer")
    private String buyer;

    /**
     * 采购员中文名
     */
    @Schema(description = "采购员中文名")
    @TableField(exist = false)
    private String buyerNickname;

    /**
     * 采购员联系方式
     */
    @Schema(description = "采购员联系方式")
    @TableField(value = "buyer_phone")
    private String buyerPhone;

    /**
     * 计划采购时间
     */
    @Schema(description = "计划采购时间")
    @TableField(value = "plan_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planTime;

    /**
     * 状态（1-创建 2-发放 3-完成 4-关闭 5-取消）
     */
    @Schema(description = "状态（1-创建 2-发放 3-完成 4-关闭 5-取消）")
    @TableField(value = "state")
    private Integer state;

    /**
     * 关联状态名称
     */
    @Schema(description = "关联状态名称")
    @TableField(exist = false)
    private String stateName;

    /**
     * 实际采购时间
     */
    @Schema(description = "实际采购时间")
    @TableField(value = "real_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date realTime;

    /**
     * 单据类型（正常采购单：0，临时采购单：1）
     */
    @Schema(description = "单据类型（正常采购单：0，临时采购单：1）")
    @TableField(value = "purchase_type")
    private String purchaseType;
    /**
     * 单据类型（正常采购：0，临时采购：1）
     */
    @Schema(description = "单据类型（正常采购：0，临时采购：1）")
    @TableField(exist = false)
    private String purchaseTypeName;

    /**
     * 业务类型：标准采购：standardPurchaseOrder
     */
    @Schema(description = "业务类型：标准采购：standardPurchaseOrder")
    @TableField(value = "business_type")
    private String businessType;
    /**
     * 业务类型
     */
    @Schema(description = "业务类型")
    @TableField(exist = false)
    private String businessTypeName;

    /**
     * 贸易条件ID
     */
    @Schema(description = "贸易条件ID")
    @TableField(value = "trade_id")
    private Integer tradeId;


    /**
     * 收款条件ID
     */
    @Schema(description = "收款条件ID")
    @TableField(value = "collect_id")
    private Integer collectId;


    /**
     * 付款条件ID
     */
    @Schema(description = "付款条件ID")
    @TableField(value = "pay_id")
    private Integer payId;


    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人名称")
    @TableField(exist = false)
    private String updateByName;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建人中文名
     */
    @Schema(description = "创建人中文名")
    @TableField(exist = false)
    private String createByNickname;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 关联的实际原料列表（包含订单绑定的原料、自行添加的原料）
     */
    @Schema(description = "关联的实际原料列表（包含订单绑定的原料、自行添加的原料）")
    @TableField(exist = false)
    @UnitFormatContainer
    private List<PurchaseMaterialEntity> requestMaterialEntities;


    /**
     * 通过编码规则生成的编号配置（JSON）
     */
    @TableField(exist = false)
    private String prefixDetail;

    /**
     * 关联的入库单号
     */
    @Schema(description = "关联的入库单号")
    @TableField(exist = false)
    private List<StockInAndOutEntity> relateInputOrderList;

    ///**
    // * 关联的采购需求单绑定的原料列表
    // */
    //@Schema(description = "关联的采购需求单绑定的原料列表")
    //@TableField(exist = false)
    //@UnitFormatContainer
    //private List<PurchaseRequestMaterialEntity> requestOrderMaterialEntities;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    @TableField(value = "approver")
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    @TableField(exist = false)
    private String approverName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @TableField(value = "actual_approver")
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
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 项目备注
     */
    @Schema(description = "项目备注")
    @TableField(value = "project_name")
    private String projectName;

    /**
     * 供应商单据状态（待签收、已确认、打包中、打包完成、发货完成）
     */
    @Schema(description = "供应商单据状态（待签收、已确认、打包中、打包完成、发货完成）")
    @TableField(value = "supplier_order_state")
    private String supplierOrderState;
    /**
     * 供应商备注
     */
    @Schema(description = "供应商备注")
    @TableField(value = "supplier_remark")
    private String supplierRemark;

    /**
     *关联采购收货单单号
     */
    @Schema(description = "关联采购收货单单号")
    @TableField(exist = false)
    private List<String> receiptCodeList;

    /**
     * 收料类型
     */
    @Schema(description = "收料状态")
    @TableField(value = "receipt_state")
    private Integer receiptState;
    /**
     * 收料类型
     */
    @Schema(description = "收料状态")
    @TableField(exist = false)
    private String receiptStateName;

    /**
     * 入库状态
     */
    @Schema(description = "入库状态")
    @TableField(value = "warehouse_state")
    private Integer warehouseState;

    /**
     * 采购订单扩展字段1
     */
    @Schema(description = "采购订单扩展字段1")
    @TableField(value = "purchase_extend_field_one")
    private String purchaseExtendFieldOne;
    /**
     * 采购订单扩展字段2
     */
    @Schema(description = "采购订单扩展字段2")
    @TableField(value = "purchase_extend_field_two")
    private String purchaseExtendFieldTwo;
    /**
     * 采购订单扩展字段3
     */
    @Schema(description = "采购订单扩展字段3")
    @TableField(value = "purchase_extend_field_three")
    private String purchaseExtendFieldThree;
    /**
     * 采购订单扩展字段4
     */
    @Schema(description = "采购订单扩展字段4")
    @TableField(value = "purchase_extend_field_four")
    private String purchaseExtendFieldFour;
    /**
     * 采购订单扩展字段5
     */
    @Schema(description = "采购订单扩展字段5")
    @TableField(value = "purchase_extend_field_five")
    private String purchaseExtendFieldFive;

    /**
     * 采购订单扩展字段6
     */
    @Schema(description = "采购订单扩展字段6")
    @TableField(value = "purchase_extend_field_six")
    private String purchaseExtendFieldSix;
    /**
     * 采购订单扩展字段7
     */
    @Schema(description = "采购订单扩展字段7")
    @TableField(value = "purchase_extend_field_seven")
    private String purchaseExtendFieldSeven;
    /**
     * 采购订单扩展字段8
     */
    @Schema(description = "采购订单扩展字段8")
    @TableField(value = "purchase_extend_field_eight")
    private String purchaseExtendFieldEight;
    /**
     * 采购订单扩展字段9
     */
    @Schema(description = "采购订单扩展字段9")
    @TableField(value = "purchase_extend_field_nine")
    private String purchaseExtendFieldNine;
    /**
     * 采购订单扩展字段10
     */
    @Schema(description = "采购订单扩展字段10")
    @TableField(value = "purchase_extend_field_ten")
    private String purchaseExtendFieldTen;
    /**
     * 入库状态
     */
    @Schema(description = "入库状态")
    @TableField(exist = false)
    private String warehouseStateName;

    /**
     * 计划采购数量之和
     */
    @Schema(description = "计划采购数量之和")
    @TableField(exist = false)
    private Double planNumSum;

    /**
     * 附件列表
     */
    @Schema(description = "附件列表")
    @TableField(exist = false)
    private List<AppendixEntity> appendixEntities;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
