package com.yelink.dfscommon.entity.dfs.productFlowCode;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 批次新增dto
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FlowCodeSaveDTO {
    /**
     * 单品码
     */
    private String productFlowCode;
    /**
     * 类型
     */
    private Integer type;
    /**
     * 工单
     */
    private String workOrderNumber;

    private String username;
}
