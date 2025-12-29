package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 业务配置-工艺默认值配置
 *
 * @author
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftDefaultConfigDTO implements Serializable {

    /**
     * 报工时是否有默认值
     */
    private Boolean craftInspectEnable;

    /**
     * 工序标准调试工时单位默认值
     */
    private String craftWorkHourPreparationTimeUnitDefault;

    /**
     * 工序加工工时单位默认值
     */
    private String craftWorkHourProcessingHoursUnitDefault;

    /**
     * 工序缺省工时单位默认值
     */
    private String craftWorkHourDefaultTimeUnitDefault;

    /**
     * 工艺版本默认值
     */
    private String craftVersionDefault;

}
