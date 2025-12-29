package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.order.TakeOutApplicationStateEnum;
import com.yelink.dfs.entity.product.BomEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownOrderStateEnum;
import com.yelink.dfscommon.dto.pushdown.writeback.PushDownOrder;
import com.yelink.oplog.formatter.DateFormatter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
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
 * @Date 2021-04-14 11:27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_take_out_application")
// @LogTag(bean = "takeOutApplicationServiceImpl", method = "getTakeOutApplication", param = "id")
public class TakeOutApplicationEntity extends Model<TakeOutApplicationEntity> implements PushDownOrder {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    @NotNull(groups = {Update.class}, message = "id不能为空")
    private Integer id;

    /**
     * 生产领料单号
     */
    @Schema(description = "生产领料单号")
    @TableField(value = "application_num")
    @OpLogField(name = "生产领料单号", isKey = true)
    private String applicationNum;

    /**
     * 工单id
     */
    @Schema(description = "工单id")
    @TableField(value = "work_order_id")
    @NotNull(groups = {Insert.class}, message = "工单id不能为空")
    private Integer workOrderId;

    /**
     * 工单编号
     */
    @Schema(description = "工单编号")
    // @LogTag(name = "工单编号")
    @OpLogField(name = "工单编号")
    @TableField(value = "work_order_number")
    @NotNull(groups = {Insert.class}, message = "工单编号不能为空")
    private String workOrderNumber;

    /**
     * 工单名称
     */
    @Schema(description = "工单名称")
    // @LogTag(name = "工单名称")
    @OpLogField(name = "工单名称")
    @TableField(value = "work_order_name")
    @NotNull(groups = {Insert.class}, message = "工单名称不能为空")
    private String workOrderName;

    /**
     * 领料单状态
     */
    @Schema(description = "领料单状态")
    @TableField(value = "state")
    @NotNull(groups = {Update.class}, message = "状态不能为空")
    @OpLogField(name = "领料单状态", enumClass = TakeOutApplicationStateEnum.class)
    private Integer state;

    /**
     * bomid
     */
    @Schema(description = "bomid")
    @TableField(value = "bom_id")
    private Integer bomId;

    /**
     * bom编码
     */
    @Schema(description = "bom编码")
    @TableField(value = "bom_num")
    @OpLogField(name = "bom编码")
    private String bomNum;

    /**
     * 计划领料时间
     */
    @Schema(description = "计划领料时间")
    // @LogTag(name = "计划领料时间")
    @OpLogField(name = "计划领料时间", formatter = DateFormatter.class)
    @TableField(value = "plan_picking_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @NotNull(groups = {Insert.class, Update.class}, message = "计划领料时间不能为空")
    private Date planPickingTime;

    /**
     * 实际领料时间
     */
    @Schema(description = "实际领料时间")
    // @LogTag(name = "实际领料时间")
    @OpLogField(name = "实际领料时间", formatter = DateFormatter.class)
    @TableField(value = "actual_picking_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualPickingTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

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
     * bom实体类
     */
    @Schema(description = "bom实体类")
    @TableField(exist = false)
    @NotNull(groups = {Insert.class, Update.class}, message = "bom实体类不能为空")
    private BomEntity bomEntity;

    /**
     * 创建人中文名
     */
    @Schema(description = "创建人中文名")
    @TableField(exist = false)
    private String createByName;

    /**
     * 创建人联系方式
     */
    @Schema(description = "创建人联系方式")
    @TableField(exist = false)
    private String createByPhone;

    /**
     * 关联出库单信息
     */
    @Schema(description = "关联出库单信息")
    @TableField(exist = false)
    // @LogTag(name = "关联出库单信息")
    private List<TakeOutApplicationStockEntity> stockList;

    /**
     * 领料单状态名称
     */
    @Schema(description = "领料单状态名称")
    @TableField(exist = false)
    // @LogTag(name = "状态")
    private String stateName;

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
     * 关联的物料信息
     */
    @Schema(description = "关联的物料信息")
    @TableField(exist = false)
    private List<TakeOutApplicationMaterialEntity> takeOutApplicationMaterials;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    @Schema
    public interface Insert {
    }

    @Schema
    public interface Update {
    }

    @Override
    public PushDownOrderStateEnum calPushDownOrderState() {

        if(state == null) {
            return null;
        }
        TakeOutApplicationStateEnum stateEnum = TakeOutApplicationStateEnum.getByCode(state);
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
