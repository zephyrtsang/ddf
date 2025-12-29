package com.yelink.dfscommon.entity.dfs;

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
public class ApproveConfigEntity {

    /**
     * 主键
     */
	@Schema(description = "主键id", requiredMode = Schema.RequiredMode.REQUIRED)
	private Integer id;

    /**
	 * {@link com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum}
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
	@Schema(description = "生效控制", requiredMode = Schema.RequiredMode.REQUIRED)
	private Boolean releasedControl;

	/**
	 * 完成控制
	 */
	@Schema(description = "完成控制", requiredMode = Schema.RequiredMode.REQUIRED)
	private Boolean finishControl;

    /**
     * 修改人
     */
	@Schema(description = "修改人")
	private String updateBy;

    /**
     * 修改时间
     */
	@Schema(description = "修改时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date updateTime;

}
