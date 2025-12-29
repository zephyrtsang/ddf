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
public class DeliveryApplicationDTO {

    /**
     * id
     */
    @Schema(description = "主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 申请单号
     */
    @Schema(description = "申请单号")
    @TableField(value = "application_num")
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
    @Schema(description = "计划出货时间")
    // @LogTag(name = "计划出货时间")
    @OpLogField(name = "计划出货时间")
    @TableField(value = "plan_delivery_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planDeliveryTime;

    /**
     * 状态
     * {@link DeliveryApplicationStateEnum}
     */
    @Schema(description = "状态  1-创建，4-生效 5-完成 6-关闭 7-取消", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "state")
    private Integer state;

    /**
     * 备注
     */
    @Schema(description = "备注")
    // @LogTag(name = "备注")
    @OpLogField(name = "备注")
    @TableField(value = "remark")
    private String remark;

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
    @Schema(description = "关联物料")
    @TableField(exist = false)
    private List<DeliveryApplicationMaterialEntity> materialEntities;

}
