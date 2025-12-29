package com.yelink.dfscommon.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @date 2021/9/13 18:06
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ShiftEnergyConsumptionDTO {

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date time;
    private String shiftType;
    private Integer shiftId;
    /**
     * 耗电量
     */
    private Double electricityConsumption;
    /**
     * 净重产量
     */
    private Double meteringWeightNet;

    /**
     * 电吨耗 = 耗电量/净重产量
     */
    private Double consumptionPerTon;

}
