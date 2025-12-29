package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 下推配置与单据类型关联表
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_order_push_down_config_order_type")
public class OrderPushDownConfigOrderTypeEntity extends Model<OrderPushDownConfigOrderTypeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 下推配置全路径编码
     */
    @Schema(description = "下推配置全路径编码")
    @TableField(value = "config_full_path_code")
    private String configFullPathCode;

    /**
     * 业务类型编码
     */
    @Schema(description = "业务类型编码")
    @TableField(value = "business_type_code")
    private String businessTypeCode;

    /**
     * 单据类型编码
     */
    @Schema(description = "单据类型编码")
    @TableField(value = "order_type_code")
    private String orderTypeCode;

    /**
     * 单据类型名称（非数据库字段）
     */
    @Schema(description = "单据类型名称")
    @TableField(exist = false)
    private String orderTypeName;
}

