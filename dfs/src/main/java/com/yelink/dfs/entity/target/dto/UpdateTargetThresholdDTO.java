package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.entity.target.TargetThresholdEntity;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @author shiqidi
 */
@Data
@ToString
public class UpdateTargetThresholdDTO {

    private Integer targetModelId;
    /**
     * 告警定义id
     */
    private String alarmDefinitionCode;

    private List<TargetThresholdEntity> thresholdEntities;
}
