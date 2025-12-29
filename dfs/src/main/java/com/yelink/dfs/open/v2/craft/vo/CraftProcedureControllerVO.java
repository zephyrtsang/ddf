package com.yelink.dfs.open.v2.craft.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * 工序控制
 * @author idea
 */
@Data
@ToString
public class CraftProcedureControllerVO {

    @Schema(description = "Id")
    private Integer id;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    private Integer craftProcedureId;

    /**
     * 生产提前量
     */
    @Schema(description = "生产提前量")
    private Double increaseProductionVolume;

    /**
     * 跳站检查
     */
    @Schema(description = "跳站检查")
    private Boolean jumpStationCheck;

    /**
     * 重做检查
     */
    @Schema(description = "重做检查")
    private Boolean reformCheck;


    /**
     * 物料检查
     */
    @Schema(description = "物料检查")
    private Boolean materialCheck;

    /**
     * 投产检查
     */
    @Schema(description = "投产检查")
    private Boolean productionCheck;


    /**
     * 工序控制检查
     */
    @Schema(description = "工序控制检查")
    private Boolean procedureControllerCheck;

    /**
     * 工序流转条件
     */
    @Schema(description = "工序流转条件")
    private Double standardCirculationDuration;

    /**
     * 工序流转条件类型
     */
    @Schema(description = "工序流转条件类型")
    private String standardCirculationDurationType;

    /**
     * 流转超时阈值配置
     */
    @Schema(description = "流转超时阈值配置")
    private Double flowTimeoutThresholdConfiguration;


    /**
     * 生产超时阈值配置
     */
    @Schema(description = "生产超时阈值配置")
    private Double productionTimeoutThresholdConfiguration;

    /**
     * 流转超时阈值配置单位类型(百分比/固定值)
     */
    @Schema(description = "流转超时阈值配置单位类型(百分比/固定值)")
    private String flowTimeoutThresholdConfigurationUnitType;


    /**
     * 生产超时阈值配置单位类型(百分比/固定值)
     */
    @Schema(description = "生产超时阈值配置单位类型(百分比/固定值)")
    private String productionTimeoutThresholdConfigurationUnit;


    /**
     * 最大失败次数
     */
    @Schema(description = "最大失败次数")
    private Integer maxFailCount;

    /**
     * 工序互检
     */
    @Schema(description = "工序互检")
    private Boolean lastValueCheck;

    /**
     * 换算系数
     */
    @Schema(description = "换算系数")
    private Double conversionFactor;

    /**
     * 签名确认：0否，1是
     */
    @Schema(description = "签名确认")
    private Boolean signatureCheck;

    /**
     * 投入数检查
     */
    @Schema(description = "投入数检查")
    private Boolean inputCheck;


}
