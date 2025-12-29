package com.yelink.dfs.entity.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用于流水码判断
 *
 * @author xiong
 * @Date 2021/12/10 11:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowJudgeDTO {


    private String workOrder;
    private Boolean isFlowCode;

}
