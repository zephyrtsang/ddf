package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.constant.product.ProcedureFlowTypeEnum;
import com.yelink.dfs.constant.product.TimeoutThresholdTypeEnum;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2022-05-09 10:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_controller_config")
public class ProcedureControllerConfigEntity extends Model<ProcedureControllerConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 自增ID
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 工艺工序id
     */
	@TableField(value = "craft_procedure_id")
	@OpLogField(name = "工艺工序id", isKey = true)
	private Integer craftProcedureId;

    /**
     * 生产提前量
     */
	@TableField(value = "increase_production_volume")
	@OpLogField(name = "生产提前量")
	private Double increaseProductionVolume;

    /**
     * 跳站检查
     */
	@TableField(value = "jump_station_check")
	@OpLogField(name = "跳站检查")
	private Boolean jumpStationCheck;

    /**
     * 重做检查
     */
	@TableField(value = "reform_check")
	@OpLogField(name = "重做检查")
	private Boolean reformCheck;


    /**
     * 物料检查
     */
	@TableField(value = "material_check")
	@OpLogField(name = "物料检查")
	private Boolean materialCheck;

	/**
	 * 投产检查
	 */
	@TableField(value = "production_check")
	@OpLogField(name = "投产检查")
	private Boolean productionCheck;

	/**
     * 更新人
     */
	@TableField(value = "update_by")
	private String updateBy;

    /**
     * 创建人
     */
	@TableField(value = "create_by")
	private String createBy;

    /**
     * 更新时间
     */
	@TableField(value = "update_time")
	private Date updateTime;

    /**
     * 创建时间
     */
	@TableField(value = "create_time")
	private Date createTime;

	/**
	 * 工序控制检查
	 */
	@TableField(exist = false)
	private Boolean procedureControllerCheck;

	/**
	 * 工序流转条件
	 */
	@TableField(value = "standard_circulation_duration")
	@OpLogField(name = "工序流转条件")
	private Double standardCirculationDuration;

	/**
	 * 工序流转条件类型
	 */
	@TableField(value = "standard_circulation_duration_type")
	@OpLogField(name = "工序流转条件类型")
	private String standardCirculationDurationType;

	/**
	 * 流转超时阈值配置
	 */
	@TableField(value = "flow_timeout_threshold_configuration")
	@OpLogField(name = "流转超时阈值配置")
	private Double flowTimeoutThresholdConfiguration;


	/**
	 * 生产超时阈值配置
	 */
	@TableField(value = "production_timeout_threshold_configuration")
	@OpLogField(name = "生产超时阈值配置")
	private Double productionTimeoutThresholdConfiguration;


	/**
	 * 流转超时阈值配置单位类型(百分比/固定值)
	 */
	@TableField(value = "flow_timeout_threshold_configuration_unit_type")
	@OpLogField(name = "流转超时阈值配置单位类型")
	private String flowTimeoutThresholdConfigurationUnitType;

	/**
	 * 流转超时阈值配置单位类型名称
	 */
	@TableField(exist = false)
	private String flowTimeoutThresholdConfigurationUnitTypeName;

	/**
	 * 生产超时阈值配置单位类型(百分比/固定值)
	 */
	@TableField(value = "production_timeout_threshold_configuration_unit")
	@OpLogField(name = "生产超时阈值配置单位类型")
	private String productionTimeoutThresholdConfigurationUnit;

	/**
	 * 生产超时阈值配置单位类型名称
	 */
	@TableField(exist = false)
	private String productionTimeoutThresholdConfigurationUnitName;

	/**
	 * 最大失败次数
	 */
	@TableField(value = "max_fail_count")
	@OpLogField(name = "最大失败次数")
	private Integer maxFailCount;

	/**
	 * 工序互检
	 */
	@TableField(value = "last_value_check")
	@OpLogField(name = "工序互检")
	private Boolean lastValueCheck;

	/**
	 * 换算系数
	 */
	@TableField(value = "conversion_factor")
	@OpLogField(name = "换算系数")
	private Double conversionFactor;

	/**
	 * 签名确认：0否，1是
	 */
	@TableField(value = "signature_check")
	@OpLogField(name = "签名确认")
	private Boolean signatureCheck;

	/**
	 * 投入数检查
	 */
	@TableField(value = "input_check")
	@OpLogField(name = "投入数检查")
	private Boolean inputCheck;

    /**
     * 报工系数
     */
    @TableField(value = "coefficient")
    @OpLogField(name = "报工系数")
    private Double coefficient;

	public String getStandardCirculationDurationTypeName() {
		return ProcedureFlowTypeEnum.getNameByCode(standardCirculationDurationType);
	}

	/**
	 * 工序流转条件最终结果（工序流转条件+流转超时阈值配置）
	 */
	@TableField(exist = false)
	private Double standardCirculationDurationResult;

	/**
	 * 工序流转条件+流转超时阈值配置
	 */
	public Double getStandardCirculationDurationResult() {
		if (standardCirculationDuration == null) {
			standardCirculationDuration = 0.0;
		}
		if (flowTimeoutThresholdConfiguration == null) {
			flowTimeoutThresholdConfiguration = 0.0;
		}
		// 固定值。工序流转条件 + 流转超时阈值配置_固定值
		if (TimeoutThresholdTypeEnum.FIXED_VALUE.getCode().equals(flowTimeoutThresholdConfigurationUnitType)) {
			// 时长
			if (ProcedureFlowTypeEnum.TIME.getCode().equals(standardCirculationDurationType)) {
				// 分钟转换为小时
				Double flowTimeoutThresholdConfigurationHour = MathUtil.divideDouble(flowTimeoutThresholdConfiguration, 60, 2);
				standardCirculationDurationResult = MathUtil.add(standardCirculationDuration, flowTimeoutThresholdConfigurationHour);
			} else {
				// 数量、班次
				standardCirculationDurationResult = MathUtil.add(standardCirculationDuration, flowTimeoutThresholdConfiguration);
			}
		} else {
			// 百分比类型。工序流转条件 * (1 + 流转超时阈值配置_百分比)
			standardCirculationDurationResult = MathUtil.mul(standardCirculationDuration, MathUtil.add(1.0, flowTimeoutThresholdConfiguration));
		}
		return standardCirculationDurationResult;
	}

}
