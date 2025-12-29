package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工序下工单的查询参数
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureWorkOrderSelectDTO {

    /**
     * 工序id
     */
    private Integer procedureId;

    /**
     * 输入的号码： 工单 / 流水码
     */
    private String inputNumber;

    /**
     * 输入的是否为工单号
     */
    private Boolean inputIsWorkOrder;

    /**
     * 输入的是否要模糊搜索
     */
    private Boolean inputIsLike;

}
