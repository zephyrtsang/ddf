package com.yelink.dfscommon.entity.wms;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-04-08 20:13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockInAndOutEntity {

    /**
     * 主键
     */
    @Schema(description = "主键")
    private Integer id;

    /**
     * 出入库单号
     */
    @Schema(description = "出入库单号")
    private String orderNumber;

    /**
     * 仓库id
     */
    @Schema(description = "仓库id")
    private Integer warehouseId;

    /**
     * 仓库编号
     */
    @Schema(description = "仓库编号")
    private String warehouseCode;

    /**
     * 出入库类型
     */
    @Schema(description = "出入库类型")
    private String inOrOutType;

    /**
     * 申请人
     */
    @Schema(description = "申请人")
    private String applyPerson;

    /**
     * 申请人联系方式
     */
    @Schema(description = "申请人联系方式")
    private String personPhone;

    /**
     * 仓管员
     */
    @Schema(description = "仓管员")
    private String warehouseManager;

    /**
     * 仓管员联系方式
     */
    @Schema(description = "仓管员联系方式")
    private String managerPhone;

    /**
     * 库单状态;0-创建 1-发放 2-完成 3-关闭 4-取消
     */
    @Schema(description = "库单状态;0-创建 1-发放 2-完成 3-关闭 4-取消")
    private Integer state;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 计划出入库时间
     */
    @Schema(description = "计划出入库时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planTime;

    /**
     * 实际出入库时间
     */
    @Schema(description = "实际出入库时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String updateBy;

    /**
     * 单号创建时间
     */
    @Schema(description = "单号创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 库单状态名称
     */
    @Schema(description = "库单状态名称")
    private String stateName;

    /**
     * 出入库类型
     */
    @Schema(description = "出入库类型")
    private String inOrOutTypeName;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private String relateOrders;

    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型")
    private String relateTypeName;

    /**
     * 关联单据类型
     */
    @TableField(exist = false)
    private String relateType;

    /**
     * 物料明细
     */
    @Schema(description = "物料明细")
    List<StockMaterialDetailEntity> materialDetails;

    /**
     * 仓库名称
     */
    @Schema(description = "仓库名称")
    private String warehouseName;

    /**
     * 申请人姓名
     */
    @Schema(description = "申请人姓名")
    private String applyPersonName;

    /**
     * 仓管员姓名
     */
    @Schema(description = "仓管员姓名")
    private String warehouseManagerName;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private String relevanceOrder;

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
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    private Double planAmount;

    /**
     * 实际数量
     */
    @Schema(description = "实际数量")
    private Double actualAmount;

    /**
     * 出入库类型 子类型
     */
    @Schema(description = "出入库类型 子类型")
    private String subInOrOutType;

    /**
     * 是否临时单据 **1.18.1弃用
     */
    @Schema(description = "是否临时单据 **1.18.1弃用")
    private Boolean isTem;

    /**
     * 工作中心, 关联单据类型为工单的时候
     *      生产订单编辑、详情页面Tab页：出入库信息 显示改字段
     */
    @Schema(description = "工作中心")
    private String workCenterName;
    /**
     * 工序名称,多个逗号分割, 关联单据类型为工单的时候
     *      生产订单编辑、详情页面Tab页：出入库信息 显示改字段
     */
    @Schema(description = "工序名称")
    private String procedureNames;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntity materialFields;

    @TableField(value = "effect_by")
    private String effectBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "effect_time")
    private Date  effectTime;
    @TableField(value = "complete_by")
    private String completeBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "complete_time")
    private Date  completeTime;

    @Schema(description = "申请部门名称")
    @TableField(value = "apply_department")
    private String applyDepartment;

    @Schema(description = "是否核查")
    @TableField(value = "check_flag")
    private Boolean checkFlag;

    @Schema(description = "核查人")
    @TableField(value = "checker")
    private String checker;

    @Schema(description = "业务单元编码")
    @TableField(value = "business_unit_code")
    private String businessUnitCode;

    @Schema(description = "业务单元名称")
    @TableField(value = "business_unit_name")
    private String businessUnitName;

}
