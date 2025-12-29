package com.yelink.dfs.entity.order;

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

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-04-22 16:32
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_take_out_application_stock")
public class TakeOutApplicationStockEntity extends Model<TakeOutApplicationStockEntity> {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 生产领料单id
     */
    @Schema(description = "生产领料单id")
    @TableField(value = "take_out_application_id")
    private Integer takeOutApplicationId;

    /**
     * 生产领料单号
     */
    @Schema(description = "生产领料单号")
    @TableField(value = "take_out_application_num")
    private String takeOutApplicationNum;

    /**
     * 出库单id
     */
    @Schema(description = "出库单id")
    @TableField(value = "stock_id")
    private Integer stockId;

    /**
     * 出库单号
     */
    @Schema(description = "出库单号")
    @TableField(value = "stock_num")
    private String stockNum;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String createBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
