package com.yelink.dfs.entity.energy.manage.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EnergyConsumptionPageDTO {


    /**
     * 能耗
     */
    private Double consumption;

}
