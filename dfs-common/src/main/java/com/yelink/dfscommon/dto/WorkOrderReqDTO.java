package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 用于工单查询条件的对象
 *
 * @author zhenghengqiu
 * @Date 2022/7/15 11:18
 */
@Builder
@ToString
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderReqDTO {

    private Integer state;
    private Integer lineId;
    private Integer deviceId;
    private String workOrderNumber;
    private Integer fid;
    private List<String> workOrderNumbers;
    private List<Integer> lineIds;

    private List<Integer> states;
    private Integer workCenterId;
    private List<Integer> workCenterIds;

}
