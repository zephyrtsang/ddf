package com.yelink.dfs.entity.user;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * @Description:
 * @Author: zhengfu
 * @Date: 2020/11/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@TableName("sys_field_permissions")
public class SysFieldPermissionEntity extends Model<SysFieldPermissionEntity> {

    /**
     * 权限id
     */
    @Schema(description = "权限唯一编码")
    @TableField(value = "unique_code")
    private String uniqueCode;
    /**
     * 菜单编码/字段编码
     */
    @Schema(description = "菜单编码/字段编码")
    @TableField(value = "code")
    private String code;
    /**
     * 菜单名称/字段默认名称
     */
    @Schema(description = "菜单名称/字段默认名称")
    @TableField(value = "default_name")
    private String defaultName;
    /**
     * 字段自定义名称
     */
    @Schema(description = "字段自定义名称")
    @TableField(value = "custom_name")
    private String customName;
    /**
     * 路由(需要和表单规则配置dfs_form_field_rule_config的route保持一致)
     */
    @Schema(description = "路由(需要和表单规则配置dfs_form_field_rule_config的route保持一致)")
    @TableField(value = "route")
    private String route;

    /**
     * 父编码
     */
    @Schema(description = "父编码")
    @TableField(value = "parent_code")
    private String parentCode;

    /**
     * 是否启用
     */
    @Schema(description = "是否启用")
    @TableField(value = "is_enable")
    private Integer isEnable;

    /**
     * 服务名称
     */
    @Schema(description = "服务名称")
    @TableField(value = "service_name")
    private String serviceName;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 是否绑定权限
     */
    @Schema(description = "是否绑定权限")
    @TableField(exist = false)
    private Boolean isBind;

    /**
     * 菜单下的敏感字段
     */
    @Schema(description = "菜单下的敏感字段")
    @TableField(exist = false)
    private List<SysFieldPermissionEntity> fieldList;

}
