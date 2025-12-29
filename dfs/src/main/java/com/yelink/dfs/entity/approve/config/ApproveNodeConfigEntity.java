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
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_approve_node_config")
public class ApproveNodeConfigEntity extends Model<ApproveNodeConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 节点编码
     */
    @Schema(description = "节点编码")
    @TableField("code")
    private String code;

    /**
     * 节点名称
     */
    @Schema(description = "节点名称")
    @TableField("name")
    private String name;

    /**
     * 节点的全路径编码，父级编码.子级编码
     */
    @Schema(description = "节点的全路径编码，父级编码.子级编码")
    @TableField("full_path_code")
    private String fullPathCode;

    /**
     * 节点的全路径名称，父级名称-子级名称
     */
    @Schema(description = "节点的全路径名称，父级名称-子级名称")
    @TableField(exist = false)
    private String fullPathName;

    /**
     * 父级节点的全路径编码
     */
    @Schema(description = "父级节点的全路径编码")
    @TableField("parent_full_path_code")
    private String parentFullPathCode;

    /**
     * 父节点id
     */
    @Schema(description = "父节点id")
    @TableField(exist = false)
    private Integer parentId;

    /**
     * 父节点名称
     */
    @Schema(description = "父节点名称")
    @TableField(exist = false)
    private String parentName;

    /**
     * {@link com.yelink.dfscommon.constant.approve.config.IsApproveEnum}
     * <p>
     * 是否开启审批：0：关闭，1：系统审批，2：企微审批
     */
    @Schema(description = "是否开启审批：0：关闭，1：系统审批，2：企微审批")
    @TableField(value = "is_approve")
    private Integer isApprove;

    /**
     * 是否支持企微审批
     */
    @Schema(description = "是否支持企微审批")
    @TableField("can_wechat_approve")
    private Boolean canWechatApprove;

    /**
     * 服务名称
     */
    @Schema(description = "服务名称")
    @TableField("service_name")
    private String serviceName;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField("update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField("create_by")
    private String createBy;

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
     * 子节点列表
     */
    @Schema(description = "子节点列表")
    @TableField(exist = false)
    private List<ApproveNodeConfigEntity> children;

    /**
     * 审批模板
     */
    @Schema(description = "审批模板")
    @TableField(exist = false)
    private ApproveTemplateEntity templateEntity;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
