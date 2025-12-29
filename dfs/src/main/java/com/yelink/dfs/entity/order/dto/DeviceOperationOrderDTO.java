package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 生产设备下的作业工单列表
 * @author zhuangwq
 * @Date 2022-07-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceOperationOrderDTO {

    /**
     * 设备编码
     */
    private String deviceCode;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 产线实例Id
     */
    private Integer lineId;

    /**
     * 产线模型Id
     */
    private Integer lineModelId;

    /**
     * 设备名称
     */
    private List<OperationOrderDTO> operationOrderList;


}
