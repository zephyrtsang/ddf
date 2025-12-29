package com.yelink.dfs.entity.task;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.constant.Constant;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description: 表单关系配置
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_order_relation")
public class OrderRelationEntity extends Model<OrderRelationEntity> {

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
    @TableField(value = "upstream_order_category")
    private String upstreamOrderCategory;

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
    @TableField(value = "downstream_order_category")
    private String downstreamOrderCategory;

    /**
     * 下游单据名称
     */
    @Schema(description = "下游单据名称")
    @TableField(value = "downstream_order_name")
    private String downstreamOrderName;

    /**
     * 是否系统数据
     */
    @Schema(description = "是否系统数据", hidden = true)
    @TableField(value = "is_sys_data")
    private Boolean isSysData;

    public String buildUniCode() {
        return this.upstreamOrderCategory + Constant.UNDERLINE + this.downstreamOrderCategory;
    }

}
