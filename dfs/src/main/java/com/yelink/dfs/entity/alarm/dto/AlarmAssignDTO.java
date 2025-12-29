package com.yelink.dfs.entity.alarm.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

/**
 * 异常管理: 指派入参
 * @author idea
 */
@Data
@ToString
public class AlarmAssignDTO {
    @NotNull
    private Integer id;


    /**
     * 处理人
     */
    @NotNull
    private String dealName;

}
