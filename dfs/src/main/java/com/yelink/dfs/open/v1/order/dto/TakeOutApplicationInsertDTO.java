package com.yelink.dfs.open.v1.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.order.TakeOutApplicationEntity;
import com.yelink.dfs.entity.product.BomEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @description: 生产领料单新增实体类DTO
 * @author: Chensn
 * @time: 2021/12/21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TakeOutApplicationInsertDTO {

//    /**
//     * id
//     */
//    @Schema(description = "id")
//    private Integer id;

    /**
     * 生产领料单号
     */
    @Schema(description = "生产领料单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {TakeOutApplicationEntity.Insert.class}, message = "生产领料单号不能为空")
    private String applicationNum;

    /**
     * 工单id
     */
    @Schema(description = "工单id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {TakeOutApplicationEntity.Insert.class}, message = "工单id不能为空")
    private Integer workOrderId;

    /**
     * 工单编号
     */
    @Schema(description = "工单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {TakeOutApplicationEntity.Insert.class}, message = "工单编号不能为空")
    private String workOrderNumber;

    /**
     * 工单名称
     */
    @Schema(description = "工单名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {TakeOutApplicationEntity.Insert.class}, message = "工单名称不能为空")
    private String workOrderName;

    /**
     * 领料单状态
     */
    @Schema(description = "领料单状态", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {TakeOutApplicationEntity.Update.class}, message = "状态不能为空")
    private Integer state;

    /**
     * bom Id
     */
    @Schema(description = "bom Id")
    private Integer bomId;

    /**
     * bom编码
     */
    @Schema(description = "bom编码")
    private String bomNum;

    /**
     * 计划领料时间
     */
    @Schema(description = "计划领料时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @NotNull(groups = {TakeOutApplicationEntity.Insert.class, TakeOutApplicationEntity.Update.class}, message = "计划领料时间不能为空")
    private Date planPickingTime;

    /**
     * 实际领料时间
     */
    @Schema(description = "实际领料时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualPickingTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;

    /**
     * bom实体类
     */
    @Schema(description = "bom实体类")
    private BomEntity bomEntity;

    /**
     * 创建人中文名
     */
    @Schema(description = "创建人中文名")
    private String createByName;

    /**
     * 创建人联系方式
     */
    @Schema(description = "创建人联系方式")
    private String createByPhone;

    /**
     * 领料单状态名称
     */
    @Schema(description = "领料单状态名称")
    private String stateName;

    /**
     * 审核人
     */
    @Schema(description = "工单编号")
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "工单编号")
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {TakeOutApplicationEntity.Update.class}, message = "实际审批人不能为空")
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
    @Schema(description = "工单编号")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;


    public interface Insert {
    }

    public interface Update {
    }
}
