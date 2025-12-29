package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownItemTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 下推项
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_order_push_down_item")
public class OrderPushDownItemEntity extends Model<OrderPushDownItemEntity> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 配置路径
     */
    @Schema(description = "配置路径")
    @TableField(value = "config_path")
    private String configPath;

    /**
     * 内置编码
     */
    @Schema(description = "内置编码")
    @TableField(value = "code")
    private String code;

    /**
     * 名称
     */
    @Schema(description = "名称")
    @TableField(value = "name")
    private String name;

    /**
     * 类型
     */
    @Schema(description = "类型")
    @TableField(value = "type")
    private PushDownItemTypeEnum type;

    /**
     * 实例类型
     */
    @Schema(description = "实例类型")
    @TableField(value = "instance_type")
    private String instanceType;

    /**
     * url
     */
    @Schema(description = "url")
    @TableField(value = "url")
    private String url;

    /**
     * 实例类型名称
     */
    @Schema(description = "实例类型名称")
    @TableField(exist = false)
    private String instanceTypeName;

    /**
     * 是否启用
     */
    @Schema(description = "是否启用")
    @TableField(value = "enable")
    private Boolean enable;

    /**
     * 描述
     */
    @Schema(description = "描述")
    @TableField(value = "description")
    private String description;

    /**
     * 是否内置
     */
    @Schema(description = "是否内置")
    @TableField(value = "is_inner")
    private Boolean isInner;

    /**
     * 是否展示给前端
     */
    @Schema(description = "是否展示给前端")
    @TableField(value = "is_show")
    private Boolean isShow;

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
