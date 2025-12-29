package com.yelink.dfs.entity.event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * 调机事件DTO
 * @Date 2022/4/25 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DebugMachineDTO {

    private String workOrderNumber;
    private Integer lineId;
    private String eventDefinitionIds;
    private String remark;
    private String userName;

}
