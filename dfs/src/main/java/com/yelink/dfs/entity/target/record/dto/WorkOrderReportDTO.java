package com.yelink.dfs.entity.target.record.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author Chensn
 * @date 2022/5/25 19:40
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderReportDTO {
    private Integer action;
    private List<String> workOrderNumbers;
}
