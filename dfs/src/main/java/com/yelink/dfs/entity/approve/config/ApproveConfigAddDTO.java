package com.yelink.dfs.entity.approve.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * @author shiqidi
 */
@Data
@ToString
public class ApproveConfigAddDTO {

    /**
     * 单据类型/模块
     */
	@Schema(description = "单据类型/模块", requiredMode = Schema.RequiredMode.REQUIRED)
	private String code;

    /**
     * 名称
     */
	@Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
	private String name;

    /**
	 * {@link com.yelink.dfscommon.constant.approve.config.IsApproveEnum}
	 *
     * 是否开启审批：0：否，1：是，2：开启外部审批
     */
	@Schema(description = "是否开启审批：0：否，1：是，2：开启外部审批", requiredMode = Schema.RequiredMode.REQUIRED)
	private Integer isApprove;

	/**
	 * 生效控制
	 */
	@Schema(description = "生效控制")
	private Boolean releasedControl;

	/**
	 * 完成控制
	 */
	@Schema(description = "完成控制")
	private Boolean finishControl;

	/**
	 * 是否审批签名：0否，1是
	 */
	@Schema(description = "是否审批签名：0否，1是")
	private Boolean approveSignature;

}
