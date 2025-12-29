package com.yelink.dfs.entity.task;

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
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 任务路由跳转配置实体
 * @author dfs-system
 * @date 2025-01-08
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_task_route_config")
public class TaskRouteConfigEntity extends Model<TaskRouteConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 单据类型(如：workOrder-工单, workOrderMaterialList-工单用料清单)
     */
    @Schema(description = "单据类型")
    @TableField(value = "order_category")
    private String orderCategory;

    /**
     * 小程序ID
     */
    @Schema(description = "小程序ID")
    @TableField(value = "application_id")
    private String applicationId;

    /**
     * 路由地址
     */
    @Schema(description = "路由地址")
    @TableField(value = "route_path")
    private String routePath;

    /**
     * 接口地址
     */
    @Schema(description = "接口地址")
    @TableField(value = "api_url")
    private String apiUrl;

    /**
     * 接口类型：PATH-路径参数(/xxx/{orderId}), QUERY-查询参数(/xxx?orderNumber=xxx), BODY-请求体参数
     */
    @Schema(description = "接口类型")
    @TableField(value = "api_type")
    private String apiType;

    /**
     * 路径参数名称(当api_type为PATH时使用，如：orderId)
     */
    @Schema(description = "路径参数名称")
    @TableField(value = "path_param_name")
    private String pathParamName;

    /**
     * 查询参数配置(JSON格式，如：{"orderNumber":"${orderNumber}","materialCode":"${materialCode}"})
     */
    @Schema(description = "查询参数配置")
    @TableField(value = "query_params")
    private String queryParams;

    /**
     * 请求体参数配置(JSON格式，当api_type为BODY时使用)
     */
    @Schema(description = "请求体参数配置")
    @TableField(value = "body_params")
    private String bodyParams;

    /**
     * 是否为默认路由(0-否, 1-是)
     */
    @Schema(description = "是否为默认路由")
    @TableField(value = "is_default")
    private Integer isDefault;

    /**
     * 优先级(数字越小优先级越高)
     */
    @Schema(description = "优先级")
    @TableField(value = "priority")
    private Integer priority;

    /**
     * 状态(0-禁用, 1-启用)
     */
    @Schema(description = "状态")
    @TableField(value = "status")
    private Integer status;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

}
