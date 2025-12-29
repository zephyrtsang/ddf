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
public class DeviceRunOrderVo {


    /**
     * 工单号
     */
    private String orderNumber;

    /**
     * 总停机时长
     */
    private Double totalDowntime;

    /**
     * 总运行时长
     */
    private Double totalRunTime;

    /**
     * 运行记录
     */
    private List<RecordDeviceDayRunEntity> runRecordList;
}
