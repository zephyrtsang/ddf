package com.yelink.dfs.entity.approve.config;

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

/**
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_approve_docking_config")
public class ApproveDockingConfigEntity extends Model<ApproveDockingConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 对接编码，企微wechat
     */
    @Schema(description = "对接编码，企微wechat")
    @TableField("docking_code")
    private String dockingCode;

    /**
     * 企业ID
     */
    @Schema(description = "企业ID")
    @TableField("corp_id")
    private String corpId;

    /**
     * 应用ID
     */
    @Schema(description = "应用ID")
    @TableField("agent_id")
    private String agentId;

    /**
     * 应用密钥
     */
    @Schema(description = "应用密钥")
    @TableField("agent_secret")
    private String agentSecret;

    /**
     * 接收消息服务器url
     */
    @Schema(description = "接收消息服务器url")
    @TableField("url")
    private String url;

    /**
     * 接收消息服务器token
     */
    @Schema(description = "接收消息服务器token")
    @TableField("token")
    private String token;

    /**
     * 接收消息服务器EncodingAESKey
     */
    @Schema(description = "接收消息服务器EncodingAESKey")
    @TableField("encoding_aes_key")
    private String encodingAesKey;

    /**
     * 白名单ip
     */
    @Schema(description = "白名单ip")
    @TableField("whitelist_ip")
    private String whitelistIp;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField("update_by")
    private String updateBy;

    /**
     * 更新人名称
     */
    @Schema(description = "更新人名称")
    @TableField(exist = false)
    private String updateByName;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField("create_by")
    private String createBy;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    private String createByName;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 审批回调状态，0：待验证，1：验证通过，2：验证失败
     */
    @Schema(description = "审批回调状态，0：待验证，1：验证通过，2：验证失败")
    @TableField("approve_callback_state")
    private Integer approveCallbackState;

    /**
     * 审批回调状态名称
     */
    @Schema(description = "审批回调状态名称")
    @TableField(exist = false)
    private String approveCallbackStateName;

    /**
     * 提交审批申请人账号
     */
    @Schema(description = "提交审批申请人账号")
    @TableField("submit_approve_user")
    private String submitApproveUser;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
