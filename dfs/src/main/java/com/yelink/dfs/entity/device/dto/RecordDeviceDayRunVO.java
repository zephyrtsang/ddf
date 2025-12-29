package com.yelink.dfs.entity.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @description 设备运行记录时间的实体类
 * @Date 2021/7/8
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RecordDeviceDayRunVO {

    private String type;
    private String typeName;
    private String time;

}
