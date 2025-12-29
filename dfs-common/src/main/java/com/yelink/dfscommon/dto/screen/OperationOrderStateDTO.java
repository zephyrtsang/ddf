package com.yelink.dfscommon.dto.screen;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 作业工单
 *
 * @author 
 * @Date 2022-07-15 11:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OperationOrderStateDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 作业工单号
     */
    private String operationNumber;

    /**
     * 生产工单号
     */
    private String workOrderNumber;

    /**
     * 产线id
     */
    private Integer lineId;

    /**
     * 状态
     */
    private Integer state;

}
