package com.yelink.dfs.entity.alarm.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

/**
 * 异常管理: 处理入参
 * @author idea
 */
@Data
@ToString
public class AlarmDealDTO {
    @NotNull
    private Integer id;

    /**
     * 处理措施
     */
    private String improvementMeasure;
    /**
     * 负责人
     */
    private String principal;

}
