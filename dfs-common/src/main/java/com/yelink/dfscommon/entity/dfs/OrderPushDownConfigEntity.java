package com.yelink.dfscommon.entity.dfs;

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
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 单据下推配置表
 *
 * @author zhenghengqiu
 * @Date 2023-04-17 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_order_push_down_config")
public class OrderPushDownConfigEntity extends Model<OrderPushDownConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 配置编码
     */
    @Schema(description = "配置编码")
    @TableField(value = "code")
    private String code;

    /**
     * 配置名称
     */
    @Schema(description = "配置名称")
    @TableField(value = "name")
    private String name;

    /**
     * 配置的全路径编码，父级编码.子级编码
     */
    @Schema(description = "配置的全路径编码，父级编码.子级编码")
    @TableField(value = "full_path_code")
    private String fullPathCode;

    /**
     * 父级配置的全路径编码
     */
    @Schema(description = "父级配置的全路径编码")
    @TableField(value = "parent_full_path_code")
    private String parentFullPathCode;

    /**
     * 描述
     */
    @Schema(description = "描述")
    @TableField(value = "description")
    private String description;

    /**
     * 单据类型编码
     */
    @Schema(description = "单据类型编码")
    @TableField(value = "type_code")
    private String typeCode;

    /**
     * appId
     */
    @Schema(description = "appId")
    @TableField(value = "app_id")
    private String appId;

    /**
     * 前端路由
     */
    @Schema(description = "前端路由")
    @TableField(value = "url")
    private String url;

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
     * 服务名称
     */
    @Schema(description = "服务名称")
    @TableField(value = "service_name")
    private String serviceName;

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
     * 是否内置
     */
    @Schema(description = "是否内置")
    @TableField(value = "is_inner")
    private Boolean isInner;

    /**
     * 是否展示
     */
    @Schema(description = "是否展示")
    @TableField(value = "is_show")
    private Boolean isShow;

    /**
     * 层级数
     */
    @Schema(description = "层级数")
    @TableField(exist = false)
    private Integer level;

    /**
     * 子节点列表
     */
    @Schema(description = "子节点列表")
    @TableField(exist = false)
    private List<OrderPushDownConfigEntity> children;

    /**
     * 配置值列表
     */
    @Schema(description = "配置值列表")
    @TableField(exist = false)
    private List<OrderPushDownConfigValueEntity> valueList;
}
