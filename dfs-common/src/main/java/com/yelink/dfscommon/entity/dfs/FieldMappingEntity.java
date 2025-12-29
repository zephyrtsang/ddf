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
 * 字段下推映射表
 *
 * @author zhenghengqiu
 * @Date 2023-04-17 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_field_mapping")
public class FieldMappingEntity extends Model<FieldMappingEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 上游服务
     */
    @Schema(description = "上游服务")
    @TableField(value = "upstream_service")
    private String upstreamService;

    /**
     * 上游单据类型
     */
    @Schema(description = "上游单据类型")
    @TableField(value = "upstream_order_type")
    private String upstreamOrderType;

    /**
     * 上游字段编码
     */
    @Schema(description = "上游字段编码")
    @TableField(value = "upstream_field_code")
    private String upstreamFieldCode;

    /**
     * 下游服务
     */
    @Schema(description = "下游服务")
    @TableField(value = "downstream_service")
    private String downstreamService;

    /**
     * 下游单据类型
     */
    @Schema(description = "下游单据类型")
    @TableField(value = "downstream_order_type")
    private String downstreamOrderType;

    /**
     * 下游字段编码
     */
    @Schema(description = "下游字段编码")
    @TableField(value = "downstream_field_code")
    private String downstreamFieldCode;

}
