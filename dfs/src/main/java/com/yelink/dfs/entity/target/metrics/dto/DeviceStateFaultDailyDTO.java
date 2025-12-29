package com.yelink.dfs.entity.target.metrics.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceStateFaultDailyDTO {


    /**
     * 设备id
     */
    private Integer deviceId;
    /**
     * 记录日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 故障次数变量
     */
    private Integer deltaFault;
}
