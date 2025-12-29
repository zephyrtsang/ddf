package com.yelink.dfs.entity.pack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.dfs.pack.PackageOrderRelateTypeEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.constant.dfs.pack.PackageOrderStateEnum;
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
 * 包装工单
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag()
@TableName("dfs_package_order")
public class PackageOrderEntity extends Model<PackageOrderEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 包装工单号
     */
    @Schema(description = "包装工单号")
    @TableField(value = "package_order_number")
    @OpLogField(name = "包装工单号", isKey = true)
    private String packageOrderNumber;

    /**
     * 包装工单名称
     */
    @Schema(description = "包装工单名称")
    @TableField(value = "package_order_name")
    @OpLogField(name = "包装工单名称")
    private String packageOrderName;

    /**
     * 状态 (0-创建、1-生效、2-包装、3-挂起、4-完成、5-关闭、6-取消)
     */
    @Schema(description = "状态 (0-创建、1-生效、2-包装、3-挂起、4-完成、5-关闭、6-取消)")
    @TableField(value = "state")
    @OpLogField(name = "状态", enumClass = PackageOrderStateEnum.class)
    private Integer state;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    private String stateName;

    public String getStateName() {
        if (this.state != null) {
            return PackageOrderStateEnum.getNameByCode(this.getState());
        }
        return null;
    }

    /**
     * 关联类型
     */
    @Schema(description = "关联类型")
    @TableField(value = "relate_type")
    @OpLogField(name = "关联类型", enumClass = PackageOrderRelateTypeEnum.class)
    private String relateType;

    /**
     * 关联类型名称
     */
    @Schema(description = "关联类型名称")
    @TableField(exist = false)
    private String relateTypeName;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    @TableField(value = "relate_number")
    @OpLogField(name = "关联单号")
    private String relateNumber;

    /**
     * 关联单据的物料行ID
     */
    @Schema(description = "关联单据的物料行ID")
    @TableField(value = "relate_order_material_id")
    private Integer relateOrderMaterialId;

    /**
     * 关联的单据物料行号
     */
    @Schema(description = "关联的单据物料行号")
    @TableField(value = "relate_material_line_number")
    @OpLogField(name = "关联的单据物料行号")
    private Integer relateMaterialLineNumber;

    /**
     * 被包装物料编码
     */
    @Schema(description = "被包装物料编码")
    @TableField(value = "material_code")
    @OpLogField(name = "被包装物料编码")
    private String materialCode;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码")
    @TableField(value = "package_scheme_code")
    @OpLogField(name = "包装方案编码")
    private String packageSchemeCode;

    /**
     * 包装方案
     */
    @Schema(description = "包装方案")
    @TableField(exist = false)
    private PackageSchemeEntity packageSchemeEntity;

    /**
     * 工作中心ID
     */
    @Schema(description = "工作中心ID")
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    @TableField(value = "work_center_name")
    @OpLogField(name = "工作中心名称")
    private String workCenterName;

    /**
     * 工作中心类型
     */
    @Schema(description = "工作中心类型")
    @TableField(value = "work_center_type")
    @OpLogField(name = "工作中心类型", enumClass = WorkCenterTypeEnum.class)
    private String workCenterType;

    /**
     * 生产基本单元ID
     */
    @Schema(description = "生产基本单元ID")
    @TableField(value = "production_basic_unit_id")
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元名称
     */
    @Schema(description = "生产基本单元名称")
    @TableField(value = "production_basic_unit_name")
    @OpLogField(name = "生产基本单元名称")
    private String productionBasicUnitName;

    /**
     * 隔离ID(工作中心ID + "-" + 生产基本单元ID)
     */
    @Schema(description = "隔离ID(工作中心ID + '-' + 生产基本单元ID)")
    @TableField(value = "isolation_id")
    private String isolationId;

    /**
     * 工位ID，逗号拼接
     */
    @Schema(description = "工位ID，逗号拼接")
    @TableField(exist = false)
    private String fids;

    /**
     * 工位名称，逗号拼接
     */
    @Schema(description = "工位名称，逗号拼接")
    @TableField(exist = false)
    private String fnames;

    /**
     * 关联工位列表
     */
    @Schema(description = "关联工位列表")
    @TableField(exist = false)
    private List<PackageOrderFacEntity> orderFacEntities;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    @TableField(value = "plan_quantity")
    @OpLogField(name = "计划数量")
    private Double planQuantity;

    /**
     * 已完成数量
     */
    @Schema(description = "已完成数量")
    @TableField(value = "finish_count")
    @OpLogField(name = "已完成数量")
    private Double finishCount;

    /**
     * 计划开始时间
     */
    @Schema(description = "计划开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "start_date")
    @OpLogField(name = "计划开始时间", formatter = DateFormatter.class)
    private Date startDate;

    /**
     * 计划结束时间
     */
    @Schema(description = "计划结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "end_date")
    @OpLogField(name = "计划结束时间", formatter = DateFormatter.class)
    private Date endDate;

    /**
     * 实际开始时间
     */
    @Schema(description = "实际开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "actual_start_date")
    @OpLogField(name = "实际开始时间", formatter = DateFormatter.class)
    private Date actualStartDate;

    /**
     * 实际结束时间
     */
    @Schema(description = "实际结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "actual_end_date")
    @OpLogField(name = "实际结束时间", formatter = DateFormatter.class)
    private Date actualEndDate;

    /**
     * 实际工时，包装时长
     */
    @Schema(description = "实际工时，包装时长")
    @TableField(value = "actual_package_hours")
    @OpLogField(name = "实际工时，包装时长")
    private Double actualPackageHours;

    /**
     * 进度
     */
    @Schema(description = "进度")
    @TableField(value = "progress")
    private Double progress;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    private String createByName;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 更新人名称
     */
    @Schema(description = "更新人名称")
    @TableField(exist = false)
    private String updateByName;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 状态变更时间
     */
    @Schema(description = "状态变更时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "state_change_time")
    private Date stateChangeTime;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    @OpLogField(name = "客户编码")
    private String customerCode;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    @TableField(value = "customer_name")
    @OpLogField(name = "客户名称")
    private String customerName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 是否为优先级
     */
    @Schema(description = "是否为优先级")
    @TableField(value = "is_priority")
    private Integer isPriority;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    @TableField(value = "approver")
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
     * 审批状态(1-已审核 2-已批准 3-驳回)
     */
    @Schema(description = "审批状态(1-已审核 2-已批准 3-驳回)")
    @TableField(value = "approval_status")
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
    @OpLogField(name = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "approval_time")
    @OpLogField(name = "审批时间", formatter = DateFormatter.class)
    private Date approvalTime;

    /**
     * 包装工单拓展字段1
     */
    @Schema(description = "包装工单拓展字段1")
    @TableField(value = "package_order_extend_field_one")
    @OpLogField(name = "包装工单拓展字段1")
    private String packageOrderExtendFieldOne;

    /**
     * 包装工单拓展字段2
     */
    @Schema(description = "包装工单拓展字段2")
    @TableField(value = "package_order_extend_field_two")
    @OpLogField(name = "包装工单拓展字段2")
    private String packageOrderExtendFieldTwo;

    /**
     * 包装工单拓展字段3
     */
    @Schema(description = "包装工单拓展字段3")
    @TableField(value = "package_order_extend_field_three")
    @OpLogField(name = "包装工单拓展字段3")
    private String packageOrderExtendFieldThree;

    /**
     * 包装工单拓展字段4
     */
    @Schema(description = "包装工单拓展字段4")
    @TableField(value = "package_order_extend_field_four")
    @OpLogField(name = "包装工单拓展字段4")
    private String packageOrderExtendFieldFour;

    /**
     * 包装工单拓展字段5
     */
    @Schema(description = "包装工单拓展字段5")
    @TableField(value = "package_order_extend_field_five")
    @OpLogField(name = "包装工单拓展字段5")
    private String packageOrderExtendFieldFive;

    /**
     * 包装工单拓展字段6
     */
    @Schema(description = "包装工单拓展字段6")
    @TableField(value = "package_order_extend_field_six")
    @OpLogField(name = "包装工单拓展字段6")
    private String packageOrderExtendFieldSix;

    /**
     * 包装工单拓展字段7
     */
    @Schema(description = "包装工单拓展字段7")
    @TableField(value = "package_order_extend_field_seven")
    @OpLogField(name = "包装工单拓展字段7")
    private String packageOrderExtendFieldSeven;

    /**
     * 包装工单拓展字段8
     */
    @Schema(description = "包装工单拓展字段8")
    @TableField(value = "package_order_extend_field_eight")
    @OpLogField(name = "包装工单拓展字段8")
    private String packageOrderExtendFieldEight;

    /**
     * 包装工单拓展字段9
     */
    @Schema(description = "包装工单拓展字段9")
    @TableField(value = "package_order_extend_field_nine")
    @OpLogField(name = "包装工单拓展字段9")
    private String packageOrderExtendFieldNine;

    /**
     * 包装工单拓展字段10
     */
    @Schema(description = "包装工单拓展字段10")
    @TableField(value = "package_order_extend_field_ten")
    @OpLogField(name = "包装工单拓展字段10")
    private String packageOrderExtendFieldTen;

    /**
     * 包装工单物料拓展字段1
     */
    @Schema(description = "包装工单物料拓展字段1")
    @TableField(value = "package_order_material_extend_field_one")
    @OpLogField(name = "包装工单物料拓展字段1")
    private String packageOrderMaterialExtendFieldOne;

    /**
     * 包装工单物料拓展字段2
     */
    @Schema(description = "包装工单物料拓展字段2")
    @TableField(value = "package_order_material_extend_field_two")
    @OpLogField(name = "包装工单物料拓展字段2")
    private String packageOrderMaterialExtendFieldTwo;

    /**
     * 包装工单物料拓展字段3
     */
    @Schema(description = "包装工单物料拓展字段3")
    @TableField(value = "package_order_material_extend_field_three")
    @OpLogField(name = "包装工单物料拓展字段3")
    private String packageOrderMaterialExtendFieldThree;

    /**
     * 包装工单物料拓展字段4
     */
    @Schema(description = "包装工单物料拓展字段4")
    @TableField(value = "package_order_material_extend_field_four")
    @OpLogField(name = "包装工单物料拓展字段4")
    private String packageOrderMaterialExtendFieldFour;

    /**
     * 包装工单物料拓展字段5
     */
    @Schema(description = "包装工单物料拓展字段5")
    @TableField(value = "package_order_material_extend_field_five")
    @OpLogField(name = "包装工单物料拓展字段5")
    private String packageOrderMaterialExtendFieldFive;

    /**
     * 包装工单物料拓展字段6
     */
    @Schema(description = "包装工单物料拓展字段6")
    @TableField(value = "package_order_material_extend_field_six")
    @OpLogField(name = "包装工单物料拓展字段6")
    private String packageOrderMaterialExtendFieldSix;

    /**
     * 包装工单物料拓展字段7
     */
    @Schema(description = "包装工单物料拓展字段7")
    @TableField(value = "package_order_material_extend_field_seven")
    @OpLogField(name = "包装工单物料拓展字段7")
    private String packageOrderMaterialExtendFieldSeven;

    /**
     * 包装工单物料拓展字段8
     */
    @Schema(description = "包装工单物料拓展字段8")
    @TableField(value = "package_order_material_extend_field_eight")
    @OpLogField(name = "包装工单物料拓展字段8")
    private String packageOrderMaterialExtendFieldEight;

    /**
     * 包装工单物料拓展字段9
     */
    @Schema(description = "包装工单物料拓展字段9")
    @TableField(value = "package_order_material_extend_field_nine")
    @OpLogField(name = "包装工单物料拓展字段9")
    private String packageOrderMaterialExtendFieldNine;

    /**
     * 包装工单物料拓展字段10
     */
    @Schema(description = "包装工单物料拓展字段10")
    @TableField(value = "package_order_material_extend_field_ten")
    @OpLogField(name = "包装工单物料拓展字段10")
    private String packageOrderMaterialExtendFieldTen;

    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料编码")
    @TableField(value = "customer_material_code")
    @OpLogField(name = "客户物料编码")
    private String customerMaterialCode;

    /**
     * 客户物料名称
     */
    @Schema(description = "客户物料名称")
    @TableField(value = "customer_material_name")
    @OpLogField(name = "客户物料名称")
    private String customerMaterialName;

    /**
     * 客户物料规格
     */
    @Schema(description = "客户物料规格")
    @TableField(value = "customer_specification")
    @OpLogField(name = "客户物料规格")
    private String customerSpecification;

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
        return this.id;
    }

}
