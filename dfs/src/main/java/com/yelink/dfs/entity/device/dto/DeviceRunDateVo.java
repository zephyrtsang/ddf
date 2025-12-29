package com.yelink.dfs.entity.device.dto;

import com.yelink.dfs.entity.target.record.RecordDeviceDayRunEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/5/26 14:42
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceRunDateVo {


    /**
     * 日期
     */
    private String dateTime;

    /**
     * 已归类
     */
    private List<DeviceRunOrderVo> batchList;

    /**
     * 未归类
     */
    private List<RecordDeviceDayRunEntity> unclassified;
}
