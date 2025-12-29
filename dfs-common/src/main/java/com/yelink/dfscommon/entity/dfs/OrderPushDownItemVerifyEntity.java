package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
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
@TableName("dfs_order_push_down_item_verify")
public class OrderPushDownItemVerifyEntity extends Model<OrderPushDownItemVerifyEntity> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 配置项id
     */
    @Schema(description = "配置项id")
    @TableField(value = "item_id")
    private Integer itemId;


    /**
     * 调用接口
     */
    @Schema(description = "调用接口")
    @TableField(value = "url", updateStrategy = FieldStrategy.ALWAYS)
    private String url;

    /**
     * 是否放行
     */
    @Schema(description = "是否放行")
    @TableField(value = "is_access", updateStrategy = FieldStrategy.ALWAYS)
    private Boolean isAccess;

    /**
     * 提示语
     */
    @Schema(description = "提示语")
    @TableField(value = "tips", updateStrategy = FieldStrategy.ALWAYS)
    private String tips;
}
