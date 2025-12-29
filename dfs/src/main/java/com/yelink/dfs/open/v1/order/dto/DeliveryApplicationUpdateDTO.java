package com.yelink.dfs.open.v1.order.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.stock.DeliveryApplicationMaterialEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.constant.dfs.order.DeliveryApplicationStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-05-10 10:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryApplicationUpdateDTO {

    /**
     * id
     */
    @Schema(description = "主键id", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableId(value = "id", type = IdType.AUTO)
    @NotNull(message = "id不能为空")
    private Integer id;

    /**
     * 申请单号
     */
    @Schema(description = "申请单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "application_num")
    @NotBlank(message = "申请单号不能为空")
    private String applicationNum;

    /**
     * 订单id
     */
    @Schema(description = "订单id")
    @TableField(value = "sale_order_id")
    private Integer saleOrderId;

    /**
     * 订单编号(销售订单)
     */
    @Schema(description = "订单编号(销售订单)")
    // @LogTag(name = "订单编号")
    @OpLogField(name = "订单编号")
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    /**
     * 计划出货时间
     */
    @Schema(description = "计划出货时间", requiredMode = Schema.RequiredMode.REQUIRED)
    // @LogTag(name = "计划出货时间")
    @OpLogField(name = "计划出货时间")
    @NotNull(message = "计划出货时间不能为空")
    @TableField(value = "plan_delivery_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planDeliveryTime;

    /**
     * 状态
     * {@link DeliveryApplicationStateEnum}
     */
    @Schema(description = "状态  1-创建，4-生效 5-完成 6-关闭 7-取消", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "state")
    @NotNull(message = "状态不能为空")
    private Integer state;

    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;

    @Schema(description = "客户名称")
    @TableField(value = "customer_name")
    private String customerName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    // @LogTag(name = "备注")
    @OpLogField(name = "备注")
    @TableField(value = "remark")
    private String remark;


    /**
     *
     * 单据类型
     */
    @Schema(description = "单据类型")
    @TableField(value = "order_type")
    private String orderType;


    /**
     * 业务类型
     */
    @Schema(description = "业务类型")
    @TableField(value = "business_type")
    private String businessType;
    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 关联物料
     */
    @Schema(description = "关联物料", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(exist = false)
    @NotNull(message = "关联物料不能为空")
    private List<DeliveryApplicationMaterialEntity> materialEntities;

    /**
     * 申请人
     */
    @Schema(description = "申请人")
    @TableField(value = "applicant")
    private String applicant;

    /**
     * 仓库编码
     */
    @Schema(description = "仓库编码")
    @TableField(value = "warehouse_code")
    private String warehouseCode;

    public interface Insert {
    }

    public interface Update {
    }

}
