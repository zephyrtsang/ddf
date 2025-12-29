package com.yelink.dfs.entity.device.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 单品的设备加工参数
 * @author idea
 */
@Data
@ToString
public class DeviceProgressParamDetailVO {

    private String targetName;
    private String targetCname;

    private String value;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordTime;
}
