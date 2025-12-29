package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 作业工单需要新增 or 更新的对象
 * @author zwq
 * @Date 2022-07-15 11:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OperationOrderDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 作业工单号
     */
    private List<String> operationNumbers;

    /**
     * 工装（工装模具、模具编号）
     */
    private String tooling;

    /**
     * 报工系数
     */
    private Integer coefficient;

    /**
     * 是否自动完工
     */
    private Boolean isAutoCompleted;

}
