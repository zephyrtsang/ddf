package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class CraftProcedureControllerConfigUpdateDTO extends BaseCraftProcedureConfigDTO {


    /**
     * 生产提前量
     */
    @Schema(description = "increase_production_volume")
    private Double increaseProductionVolume;

    /**
     * 跳站检查
     */
    @Schema(description = "jump_station_check")
    private Boolean jumpStationCheck;

    /**
     * 重做检查
     */
    @Schema(description = "reform_check")
    private Boolean reformCheck;


    /**
     * 物料检查
     */
    @Schema(description = "material_check")
    private Boolean materialCheck;

    /**
     * 投产检查
     */
    @Schema(description = "production_check")
    private Boolean productionCheck;


    /**
     * 工序流转条件
     */
    @Schema(description = "standard_circulation_duration")
    private Double standardCirculationDuration;

    /**
     * 工序流转条件类型
     */
    @Schema(description = "standard_circulation_duration_type")
    private String standardCirculationDurationType;

    /**
     * 流转超时阈值配置
     */
    @Schema(description = "flow_timeout_threshold_configuration")
    private Double flowTimeoutThresholdConfiguration;


    /**
     * 生产超时阈值配置
     */
    @Schema(description = "production_timeout_threshold_configuration")
    private Double productionTimeoutThresholdConfiguration;


    /**
     * 流转超时阈值配置单位类型(百分比/固定值)
     */
    @Schema(description = "flow_timeout_threshold_configuration_unit_type")
    private String flowTimeoutThresholdConfigurationUnitType;


    /**
     * 生产超时阈值配置单位类型(百分比/固定值)
     */
    @Schema(description = "production_timeout_threshold_configuration_unit")
    private String productionTimeoutThresholdConfigurationUnit;


    /**
     * 最大失败次数
     */
    @Schema(description = "max_fail_count")
    private Integer maxFailCount;

    /**
     * 工序互检
     */
    @Schema(description = "last_value_check")
    private Boolean lastValueCheck;

    /**
     * 换算系数
     */
    @Schema(description = "conversion_factor")
    private Double conversionFactor;

    /**
     * 签名确认：0否，1是
     */
    @Schema(description = "signature_check")
    private Boolean signatureCheck;

    /**
     * 投入数检查
     */
    @Schema(description = "input_check")
    private Boolean inputCheck;

    /**
     * 报工系数
     */
    @Schema(description = "coefficient")
    private Double coefficient;
}


