package com.yelink.dfs.open.v1.approve.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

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
public class ApproveNodeConfigUpdateDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 节点编码
     */
    @Schema(description = "节点编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField("code")
    private String code;

    /**
     * 节点名称
     */
    @Schema(description = "节点名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField("name")
    private String name;

    /**
     * 节点的全路径编码，父级编码.子级编码
     */
    @Schema(description = "节点的全路径编码，父级编码.子级编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField("full_path_code")
    private String fullPathCode;

    /**
     * 父级节点的全路径编码
     */
    @Schema(description = "父级节点的全路径编码")
    @TableField("parent_full_path_code")
    private String parentFullPathCode;

    /**
     * {@link com.yelink.dfscommon.constant.approve.config.IsApproveEnum}
     * <p>
     * 是否开启审批：0：关闭，1：系统审批，2：企微审批
     */
    @Schema(description = "是否开启审批：0：关闭，1：系统审批，2：企微审批")
    @TableField(value = "is_approve")
    private Integer isApprove;

    /**
     * 服务名称
     */
    @Schema(description = "服务名称")
    @TableField("service_name")
    private String serviceName;

    /**
     * 是否支持企微审批
     */
    @Schema(description = "是否支持企微审批")
    @TableField("can_wechat_approve")
    private Boolean canWechatApprove;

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

}
