package com.yelink.dfscommon.entity.ams;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.entity.dfs.BomRawMaterialEntity;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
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
 * @author zhuangweiqin
 * @Date 2021-04-07 21:21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@LogTag(bean = "purchaseRequestServiceImpl", method = "selectByRequestId", param = "id")
@TableName("ams_purchase_request")
public class PurchaseRequestEntity extends Model<PurchaseRequestEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 采购需求ID
     */
    @Schema(description = "采购需求ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 销售订单单号  已拆分到采购需求-订单关联关系表
     */
    @Schema(description = "销售订单单号  已拆分到采购需求-订单关联关系表")
    @TableField(exist = false)
    private String orderNum;

    /**
     * 销售订单ID  已拆分到采购需求-订单关联关系表
     */
    @Schema(description = "销售订单ID  已拆分到采购需求-订单关联关系表")
    @TableField(exist = false)
    private String orderId;

    /**
     * 状态（创建1-审核2-批准3-发放4-完成5-关闭6-取消7）
     */
    @Schema(description = "状态（创建1-审核2-批准3-发放4-完成5-关闭6-取消7）")
    @TableField(value = "state")
    private Integer state;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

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
     * 采购需求单号
     */
    @Schema(description = "采购需求单号")
    @TableField(value = "request_num")
    private String requestNum;

    /**
     * 关联的实际原料列表（包含订单绑定的物料、自行添加的物料）
     */
    @Schema(description = "关联的实际原料列表（包含订单绑定的物料、自行添加的物料）")
    @TableField(exist = false)
    @LogTag(name = "物料")
    private List<PurchaseRequestMaterialEntity> requestMaterialEntities;

    /**
     * 关联的订单绑定的原料列表
     */
    @Schema(description = "关联的订单绑定的原料列表")
    @TableField(exist = false)
    private List<BomRawMaterialEntity> requestOrderMaterialEntities;

    /**
     * 保存原料列表数据(0-否，1-是，2-实体和原料列表都更新)
     */
    @Schema(description = "保存原料列表数据(0-否，1-是，2-实体和原料列表都更新)")
    @TableField(exist = false)
    private Integer saveBom;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    @LogTag(name = "状态")
    private String stateName;

    /**
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    @TableField(exist = false)
    @LogTag(name = "创建人")
    private String createByNickname;


    /**
     * 更新人
     */
    @Schema(description = "更新人姓名")
    @TableField(exist = false)
    private String updateByName;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    @TableField(value = "approver")
    @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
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
    @LogTag(name = "审核人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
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
    @LogTag(name = "审批状态")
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
    @LogTag(name = "审批建议")
    private String approvalSuggestion;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 单据类型名称
     */
    @Schema(description = "单据类型名称")
    @TableField(exist = false)
    private String orderNumTypeName;
    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    @TableField(exist = false)
    private String orderNumType;

    /**
     * 物料编码
     */
/*    @TableField(exist = false)
    private String materialCode;*/
    /**
     * 物料名称
     */
/*    @TableField(exist = false)
    private String materialName;*/

    /**
     * 物料数量
     */
    @Schema(description = "物料数量")
    @TableField(exist = false)
    private Double materialNum;

    /**
     * 需求物料id
     */
    @Schema(description = "需求物料id")
    @TableField(exist = false)
    private Integer requestMaterialId;

    /**
     * 物料规格
     */
/*    @TableField(exist = false)
    private String materialStandard;*/

    /**
     * 采购数量(关联的采购订单数量，计划数量之和)
     */
    @Schema(description = "采购数量(关联的采购订单数量，计划数量之和)")
    @TableField(exist = false)
    private Double purchaseRequestNum;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 申请人
     */
    @Schema(description = "申请人")
    @TableField(value = "applicant")
    private String applicant;

    /**
     * 申请日期
     */
    @Schema(description = "申请日期")
    @TableField(value = "application_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date applicationDate;

    /**
     * 项目名称
     */
    @Schema(description = "项目名称")
    @TableField(value = "project_name")
    private String projectName;

    /**
     * 申请人
     */
    @Schema(description = "申请人")
    @TableField(exist = false)
    private String applicantName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
