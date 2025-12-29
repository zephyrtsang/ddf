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
@TableName("dfs_approve_config")
public class ApproveConfigEntity extends Model<ApproveConfigEntity> {

	private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@Schema(description = "主键id", requiredMode = Schema.RequiredMode.REQUIRED)
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
	 * {@link com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum}
     * 单据类型/模块
     */
	@Schema(description = "单据类型/模块", requiredMode = Schema.RequiredMode.REQUIRED)
	@TableField(value = "code")
	private String code;

    /**
     * 名称
     */
	@Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
	@TableField(value = "name")
	private String name;

    /**
	 * {@link com.yelink.dfscommon.constant.approve.config.IsApproveEnum}
	 *
     * 是否开启审批：0：否，1：是，2：开启外部审批
     */
	@Schema(description = "是否开启审批：0：否，1：是，2：开启外部审批", requiredMode = Schema.RequiredMode.REQUIRED)
	@TableField(value = "is_approve")
	private Integer isApprove;

	/**
	 * 生效控制
	 */
	@Schema(description = "生效控制", requiredMode = Schema.RequiredMode.REQUIRED)
	@TableField(value = "released_control")
	private Boolean releasedControl;

	/**
	 * 完成控制
	 */
	@Schema(description = "完成控制", requiredMode = Schema.RequiredMode.REQUIRED)
	@TableField(value = "finish_control")
	private Boolean finishControl;

    /**
     * 修改人
     */
	@Schema(description = "修改人")
	@TableField(value = "update_by")
	private String updateBy;

    /**
     * 修改时间
     */
	@Schema(description = "修改时间")
	@TableField(value = "update_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date updateTime;

	///**
	// * 是否需要审批，0：否/1：是
	// */
	//@Schema(description = "是否需要审批，0：否/1：是")
	//@TableField(exist = false)
	//private Boolean approve;

	/**
	 * 是否审批签名：0否，1是
	 */
	@Schema(description = "是否审批签名：0否，1是")
	@TableField(value = "approve_signature")
	private Boolean approveSignature;

	/**
	 * 是否内置
	 */
	@TableField(value = "is_inner")
	private Boolean isInner;

	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
