package com.yelink.dfscommon.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2023/1/12
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TimePeriodEnergyConsumptionDTO {

    private Integer gridId;
    private List<String> deviceCodeList;
    private String startDate;
    private String endDate;

}
