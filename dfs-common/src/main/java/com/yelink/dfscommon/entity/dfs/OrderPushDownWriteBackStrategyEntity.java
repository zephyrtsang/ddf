package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownWriteBackStrategyEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 下推 回写策略
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_order_push_down_write_back_strategy")
public class OrderPushDownWriteBackStrategyEntity extends Model<OrderPushDownWriteBackStrategyEntity> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 策略名称
     */
    @Schema(description = "策略名称")
    @TableField(value = "name")
    private String name;

    /**
     * 是否内置
     */
    @Schema(description = "是否内置")
    @TableField(value = "is_inner")
    private Boolean isInner;

    /**
     * 内置编码
     */
    @Schema(description = "内置编码")
    @TableField(value = "inner_code")
    private PushDownWriteBackStrategyEnum innerCode;

    /**
     * 调用接口
     */
    @Schema(description = "调用接口")
    @TableField(value = "url")
    private String url;

    /**
     * 描述
     */
    @Schema(description = "描述")
    @TableField(value = "description")
    private String description;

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

}
