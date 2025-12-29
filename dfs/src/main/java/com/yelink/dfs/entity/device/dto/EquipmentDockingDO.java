package com.yelink.dfs.entity.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @description 用于灯检机设备对接的实体类
 * @Date 2021/6/10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class EquipmentDockingDO {

    private String fldTrashed;
    private String fldValue;
    private String fldCounterId;
    private String fldDescription;
    private String fldSubBatchId;
    private String fldBatchId;
    private String fldProductId;
    private String fldPercent;


}
