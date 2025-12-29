package com.yelink.dfs.entity.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhuang
 * @description 用于设备对接的告警实体类
 * @Date 2021/6/10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class EquipmentDockingAlarmDO {

    private String fldTrashed;
    private Date fldDate;
    private String fldUserId;
    private String fldSubBatchId;
    private String fldBatchId;
    private String fldAlarmWarningId;
    private String fldProductId;
    private String fldUserName;


}
