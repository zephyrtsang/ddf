package com.yelink.dfs.entity.common.config.dto;

import lombok.Data;
import lombok.ToString;

import java.util.Optional;

/**
 * 操作员多选配置
 * @author idea
 */
@Data
@ToString
public class MultipleOperatorConfigurationDTO {

    /**
     * 操作员是否可多选
     */
    private Boolean enable;


    /**
     * 工资计算的件数是否按多人平均分配
     */
    private Boolean averageValuationCal;

    public boolean getAverageValuationCal() {
        return Optional.ofNullable(averageValuationCal).orElse(false);
    }
}
