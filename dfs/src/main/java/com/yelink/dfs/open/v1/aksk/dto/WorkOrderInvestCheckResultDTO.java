package com.yelink.dfs.open.v1.aksk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工单投产检查调用第三方接口后返回的结果
 * @author zhuangweiqin
 * @Date 2023-05-26 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderInvestCheckResultDTO {

    /**
     * 生产工单号
     */
    private String workOrderNumber;

    /**
     * 检查结果 true 为通过  false为不通过
     */
    private Boolean checkResult;

    /**
     * 消息
     */
    private String message;


}
