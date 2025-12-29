package com.yelink.dfs.open.v1.order.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.stock.StockDeliveryMaterialEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 发货单
 *
 * @author zengzhengfu
 * @Date 2021-05-07 17:43
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockDeliveryReturnDTO extends Model<StockDeliveryReturnDTO> {

    /**
     * 主键
     */
    @Schema(description = "主键id")
    @TableId(value = "delivery_id", type = IdType.AUTO)
    private Integer deliveryId;

    /**
     * 发货单号
     */
    @Schema(description = "发货单号")
    @TableField(value = "send_number")
    private String sendNumber;

    /**
     * 关联出库单
     */
    @Schema(description = "关联出库单")
    // @LogTag(name = "关联出库单")
    @OpLogField(name = "关联出库单")
    @TableField(value = "output_order")
    private String outputOrder;

    /**
     * 客户姓名
     */
    @Schema(description = "客户姓名")
    // @LogTag(name = "客户姓名")
    @OpLogField(name = "客户姓名")
    @TableField(value = "customer_name")
    private String customerName;

    /**
     * 客户地址
     */
    @Schema(description = "客户地址")
    @TableField(value = "customer_address")
    private String customerAddress;

    /**
     * 客户联系方式
     */
    @Schema(description = "客户联系方式")
    @TableField(value = "customer_phone")
    private String customerPhone;

    /**
     * 发货人
     */
    @Schema(description = "发货人")
    // @LogTag(name = "发货人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "发货人")
    @TableField(value = "sender")
    private String sender;

    /**
     * 发货人电话
     */
    @Schema(description = "发货人电话")
    @TableField(value = "sender_phone")
    private String senderPhone;

    /**
     * 发货人地址
     */
    @Schema(description = "发货人地址")
    @TableField(value = "sender_address")
    private String senderAddress;

    /**
     * 发货单状态
     */
    @Schema(description = "发货单状态")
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
     * 计划发货时间
     */
    @Schema(description = "计划发货时间")
    // @LogTag(name = "计划发货时间")
    @OpLogField(name = "计划发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "plan_time")
    private Date planTime;

    /**
     * 实际发货时间
     */
    @Schema(description = "实际发货时间")
    // @LogTag(name = "实际发货时间")
    @OpLogField(name = "实际发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "actual_time")
    private Date actualTime;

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
     * 发货单创建时间
     */
    @Schema(description = "发货单创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 物料明细
     */
    @Schema(description = "物料明细")
    @TableField(exist = false)
    private List<StockDeliveryMaterialEntity> materialEntities;

}
