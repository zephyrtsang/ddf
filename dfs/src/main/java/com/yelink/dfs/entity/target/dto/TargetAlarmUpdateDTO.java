package com.yelink.dfs.entity.target.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 指标告警更新
 * @author shiqidi
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class TargetAlarmUpdateDTO extends TargetAlarmAddDTO{

    /**
     * 编码
     */
    @NotNull
    private Integer id;

}
