package com.yelink.dfs.open.v2.procedure.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfs.constant.product.ProcedureFlowTypeEnum;
import com.yelink.dfs.constant.product.TimeoutThresholdTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 工序定义控制
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "工序定义控制配置VO")
public class ProcedureDefControllerConfigVO {

	/**
	 * 生产提前量
	 */
	@TableField(value = "increase_production_volume")
	@Schema(description = "生产提前量")
	private Double increaseProductionVolume;

	/**
	 * 跳站检查
	 */
	@TableField(value = "jump_station_check")
	@Schema(description = "跳站检查")
	private Boolean jumpStationCheck;

	/**
	 * 重做检查
	 */
	@TableField(value = "reform_check")
	@Schema(description = "重做检查")
	private Boolean reformCheck;

	/**
	 * 物料检查
	 */
	@TableField(value = "material_check")
	@Schema(description = "物料检查")
	private Boolean materialCheck;

	/**
	 * 投产检查
	 */
	@TableField(value = "production_check")
	@Schema(description = "投产检查")
	private Boolean productionCheck;

	/**
	 * 更新人
	 */
	@TableField(value = "update_by")
	@Schema(description = "更新人")
	private String updateBy;

	/**
	 * 创建人
	 */
	@TableField(value = "create_by")
	@Schema(description = "创建人")
	private String createBy;

	/**
	 * 更新时间
	 */
	@TableField(value = "update_time")
	@Schema(description = "更新时间")
	private Date updateTime;

	/**
	 * 创建时间
	 */
	@TableField(value = "create_time")
	@Schema(description = "创建时间")
	private Date createTime;

	/**
	 * 工序流转条件
	 */
	@TableField(value = "standard_circulation_duration")
	@Schema(description = "工序流转条件")
	private Double standardCirculationDuration;

	/**
	 * 工序流转条件类型
	 */
	@TableField(value = "standard_circulation_duration_type")
	@Schema(description = "工序流转条件类型")
	private String standardCirculationDurationType;

	/**
	 * 流转超时阈值配置
	 */
	@TableField(value = "flow_timeout_threshold_configuration")
	@Schema(description = "流转超时阈值配置")
	private Double flowTimeoutThresholdConfiguration;

	/**
	 * 生产超时阈值配置
	 */
	@TableField(value = "production_timeout_threshold_configuration")
	@Schema(description = "生产超时阈值配置")
	private Double productionTimeoutThresholdConfiguration;

	/**
	 * 流转超时阈值配置单位类型(百分比/固定值)
	 */
	@TableField(value = "flow_timeout_threshold_configuration_unit_type")
	@Schema(description = "流转超时阈值配置单位类型(百分比/固定值)")
	private String flowTimeoutThresholdConfigurationUnitType;

	/**
	 * 生产超时阈值配置单位类型(百分比/固定值)
	 */
	@TableField(value = "production_timeout_threshold_configuration_unit")
	@Schema(description = "生产超时阈值配置单位类型(百分比/固定值)")
	private String productionTimeoutThresholdConfigurationUnit;

	/**
	 * 最大失败次数
	 */
	@TableField(value = "max_fail_count")
	@Schema(description = "最大失败次数")
	private Integer maxFailCount;

	/**
	 * 工序互检
	 */
	@TableField(value = "last_value_check")
	@Schema(description = "工序互检")
	private Boolean lastValueCheck;

	/**
	 * 换算系数
	 */
	@TableField(value = "conversion_factor")
	@Schema(description = "换算系数")
	private Double conversionFactor;

	/**
	 * 签名确认：0否，1是
	 */
	@TableField(value = "signature_check")
	@Schema(description = "签名确认：0否，1是")
	private Boolean signatureCheck;

	/**
	 * 投入数检查
	 */
	@TableField(value = "input_check")
	@Schema(description = "投入数检查")
	private Boolean inputCheck;

	public String getFlowTimeoutThresholdConfigurationUnitTypeName() {
		return TimeoutThresholdTypeEnum.getNameByCode(flowTimeoutThresholdConfigurationUnitType);
	}

	public String getProductionTimeoutThresholdConfigurationUnitName() {
		return TimeoutThresholdTypeEnum.getNameByCode(productionTimeoutThresholdConfigurationUnit);
	}

	public String getStandardCirculationDurationTypeName() {
		return ProcedureFlowTypeEnum.getNameByCode(standardCirculationDurationType);
	}
}