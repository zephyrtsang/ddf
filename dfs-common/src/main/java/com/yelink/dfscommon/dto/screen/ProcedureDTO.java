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
public class ProcedureDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     */
    private String orderNumber;

    /**
     * 上工序名称
     */
    private String procedureName;

    /**
     * 流转时长
     */
    private Double duration;
    
    /**
     * 完成数
     */
    private Double finishCount;

}
