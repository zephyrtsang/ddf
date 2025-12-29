package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownOrderStateEnum;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownWriteBackTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 下推项反写
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_order_push_down_item_write_back")
public class OrderPushDownItemWriteBackEntity extends Model<OrderPushDownItemWriteBackEntity> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 配置项id
     */
    @Schema(description = "配置项id")
    @TableField(value = "item_id")
    private Integer itemId;

    /**
     * 类型：状态反写、自定义
     */
    @Schema(description = "类型：状态反写、自定义")
    @TableField(value = "type")
    private PushDownWriteBackTypeEnum type;

    /**
     * 状态反写: 目标状态
     */
    @Schema(description = "状态反写: 目标状态")
    @TableField(value = "target_state", updateStrategy = FieldStrategy.ALWAYS)
    private PushDownOrderStateEnum targetState;

    /**
     * 状态反写: 源状态
     */
    @Schema(description = "状态反写: 源状态")
    @TableField(value = "source_state", updateStrategy = FieldStrategy.ALWAYS)
    private PushDownOrderStateEnum sourceState;

    /**
     * 状态反写: 策略id
     */
    @Schema(description = "状态反写: 策略id")
    @TableField(value = "strategy_id", updateStrategy = FieldStrategy.ALWAYS)
    private Integer strategyId;


    /**
     * 自定义反写：调用接口
     */
    @Schema(description = "调用接口")
    @TableField(value = "url", updateStrategy = FieldStrategy.ALWAYS)
    private String url;


}
