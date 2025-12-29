package com.yelink.dfs.entity.datax;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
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
@TableName(value = "v_ams_sale_order", schema = "dfs_metrics")
public class DataxSaleOrderEntity extends Model<DataxSaleOrderEntity> {


    /**
     * 销售订单id
     */
    @Schema(description = "销售订单id")
    @TableId(value = "sale_order_id", type = IdType.AUTO)
    private Integer saleOrderId;

    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;


    /**
     * 订单状态 1-创建，2-生效，3- 完成 4-关闭 5-取消
     */
    @Schema(description = "订单状态 1-创建，2-生效，3- 完成 4-关闭 5-取消")
    @TableField(value = "state")
    private Integer state;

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
     * 客户
     */
    @TableField(value = "customer_code")
    private String customerCode;

    @TableField(value = "customer_name")
    private String customerName;
}
