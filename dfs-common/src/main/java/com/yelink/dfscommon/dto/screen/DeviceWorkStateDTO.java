package com.yelink.dfscommon.dto.screen;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * 设备运行状态实体
 *
 * @author 
 * @Date 20230331
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceWorkStateDTO {
    /**
     * 设备名称
     */
    private Integer deviceId;

    /**
     * 设备名称
     */
    private String deviceName;
    /**
     * 设备状态
     */
    private Integer state;
    /**
     * 设备状态名
     */
    private String stateName;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date stateTime;
    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 状态运行时长
     */
    private long workTime;

}
