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
 * 全局表单字段配置关联规则表
 *
 * @author zhuangwq
 * @Date 2024-11-08 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_form_up_down_stream_relationship_config")
public class FormUpDownStreamRelationshipConfigEntity extends Model<FormUpDownStreamRelationshipConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 上游所属服务
     */
    @Schema(description = "上游所属服务")
    @TableField(value = "upstream_service")
    private String upstreamService;

    /**
     * 上游单据编码
     */
    @Schema(description = "上游单据编码")
    @TableField(value = "upstream_order_type")
    private String upstreamOrderType;
    /**
     * 上游单据名称
     */
    @Schema(description = "上游单据名称")
    @TableField(value = "upstream_order_name")
    private String upstreamOrderName;
    /**
     * 下游所属服务
     */
    @Schema(description = "下游所属服务")
    @TableField(value = "downstream_service")
    private String downstreamService;
    /**
     * 下游单据编码
     */
    @Schema(description = "下游单据编码")
    @TableField(value = "downstream_order_type")
    private String downstreamOrderType;
    /**
     * 下游单据名称
     */
    @Schema(description = "下游单据名称")
    @TableField(value = "downstream_order_name")
    private String downstreamOrderName;

}
