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

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_operation_log")
public class OperationLogEntity extends Model<OperationLogEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 模块名称
     */
    @Schema(description = "模块名称")
    @TableField(value = "module")
    private String module;

    /**
     * 操作类型
     */
    @Schema(description = "操作类型")
    @TableField(value = "type")
    private String type;

    /**
     * 操作描述
     */
    @Schema(description = "操作描述")
    @TableField(value = "des")
    private String des;

    /**
     * 请求参数
     */
    @Schema(description = "请求参数")
    @TableField(value = "req_param")
    private String reqParam;

    /**
     * 返回参数
     */
    @Schema(description = "返回参数")
    @TableField(value = "resp_param")
    private String respParam;

    /**
     * 操作人账号
     */
    @Schema(description = "操作人账号")
    @TableField(value = "username")
    private String username;

    /**
     * 操作人姓名
     */
    @Schema(description = "操作人姓名")
    @TableField(value = "nickname")
    private String nickname;

    /**
     * 操作方法
     */
    @Schema(description = "操作方法")
    @TableField(value = "method")
    private String method;

    /**
     * 请求IP
     */
    @Schema(description = "请求IP")
    @TableField(value = "ip")
    private String ip;

    /**
     * 请求URI
     */
    @Schema(description = "请求URI")
    @TableField(value = "uri")
    private String uri;

    /**
     * 异常名称
     */
    @Schema(description = "异常名称")
    @TableField(value = "exc_name")
    private String excName;

    /**
     * 异常信息
     */
    @Schema(description = "异常信息")
    @TableField(value = "exc_message")
    private String excMessage;

    /**
     * 更新项明细
     */
    @Schema(description = "更新项明细")
    @TableField(value = "changes")
    private String changes;

    /**
     * 更新项明细
     */
    @Schema(description = "更新项明细")
    @TableField(exist = false)
    private List<String> changesList;

    /**
     * 日期
     */
    @Schema(description = "日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 关联类型
     */
    @Schema(description = "关联类型")
    @TableField(value = "relation_type")
    private String relationType;

    /**
     * 关联编码
     */
    @Schema(description = "关联编码")
    @TableField(value = "relation_number")
    private String relationNumber;

    @Schema(description = "操作设备")
    @TableField(value = "device")
    private String device;

    @Schema(description = "操作系统")
    @TableField(value = "os")
    private String os;

    @Schema(description = "用户代理")
    @TableField(value = "ua")
    private String ua;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
