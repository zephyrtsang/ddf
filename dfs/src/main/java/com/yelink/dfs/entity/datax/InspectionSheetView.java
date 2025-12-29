package com.yelink.dfs.entity.datax;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author idea
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "v_qms_inspection_sheet", schema = "dfs_metrics")
public class InspectionSheetView extends Model<InspectionSheetView> {

    @TableId(value = "inspection_sheet_id", type = IdType.AUTO)
    private Integer inspectionSheetId;

    /**
     * 送检单编码
     */
    @TableField(value = "inspection_sheet_code")
    private String inspectionSheetCode;

    /**
     * 送检类型
     */
    @TableField(value = "inspection_sheet_type")
    private Integer inspectionSheetType;

    /**
     * 送检人
     */
    @TableField(value = "inspection_persion")
    private String inspectionPerson;

    /**
     * 工单编码
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 生产订单编码
     */
    @TableField(value = "product_order_number")
    private String productOrderNumber;


    /**
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 完成时间
     */
    @TableField(value = "finished_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date finishedTime;

    /**
     * 状态：创建 生效 完成
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 审批状态枚举 0-待提交 1-待审批 2-已审批 3-驳回
     */
    @TableField(value = "approval_status")
    private Integer approvalStatus;



    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 检查结果id
     */
    @TableField(value = "result_ids")
    private String resultIds;
    /**
     * CreateTime
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * CreateUser
     */
    @TableField(value = "create_user")
    private String createUser;

    /**
     * UpdateTime
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * UpdateUser
     */
    @TableField(value = "update_user")
    private String updateUser;

    /**
     * 单据类型
     */
    @TableField(value = "document_type")
    private Integer documentType;

    /**
     * 取样点
     */
    @TableField(value = "sample_point")
    private String samplePoint;

    /**
     * 取样数量
     */
    @TableField(value = "samp_quantity")
    private Integer sampQuantity;

    /**
     * 取样人
     */
    @TableField(value = "sampling_person")
    private String samplingPerson;

    /**
     * 生产日期
     */
    @TableField(value = "product_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date productTime;

    /**
     * 送检日期
     */
    @TableField(value = "inspection_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date inspectionTime;

    /**
     * 复核结果
     */
    @TableField(value = "review_result")
    private String reviewResult;

    /**
     * 检验范围
     */
    @TableField(value = "inspect_scope")
    private String inspectScope;


    /**
     * 实际复核人
     */
    @TableField(value = "review_by")
    private String reviewBy;

    /**
     * 指定复核人
     */
    @TableField(value = "appoint_review_by")
    private String appointReviewBy;


    /**
     * 复核备注
     */
    @TableField(value = "review_remark")
    private String reviewRemark;

    /**
     * 复核时间
     */
    @TableField(value = "review_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reviewTime;

    /**
     * 生效时间
     */
    @TableField(value = "effect_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date effectTime;

    /**
     * 生效人
     */
    @TableField(value = "effect_by")
    private String effectBy;

    /**
     * 完成人
     */
    @TableField(value = "finish_by")
    private String finishBy;

    /**
     * 供应商编码
     */
    @TableField(value = "supplier_code")
    private String supplierCode;
    /**
     * 供应商名称
     */
    @TableField(value = "supplier_name")
    private String supplierName;
    /**
     * 客户编码
     */
    @TableField(value = "customer_code")
    private String customerCode;
    /**
     * 客户名称
     */
    @TableField(value = "customer_name")
    private String customerName;

    /**
     * 工作中心id
     */
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    /**
     * 检验过程状态（待检验、检验不通过、待核准等）
     */
    @TableField(value = "inspect_process_status")
    private String inspectProcessStatus;

}
