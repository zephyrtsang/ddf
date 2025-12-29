package com.yelink.dfs.entity.device.dto;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 设备履历查询入参
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DeviceResumeSelectDTO extends BaseSortPageDTO {

    private Integer deviceId;
    private String deviceCode;
    private String deviceName;

    private List<Integer> deviceState;

    /**
     * 记录日期
     */
    private String recordDate;


    /**
     * 工单号: 模糊
     */
    private String workOrderNumber;


    /**
     * 物料： 模糊
     */
    private String materialCode;
    private String materialName;

    /**
     * 开始时间 - 上限: <
     */
    private String startTimeUpper;

    /**
     * 开始时间 - 下限: >=
     */
    private String startTimeLower;

    /**
     * 结束时间 - 上限: <
     */
    private String endTimeUpper;

    /**
     * 结束时间 - 下限: >=
     */
    private String endTimeLower;

}
