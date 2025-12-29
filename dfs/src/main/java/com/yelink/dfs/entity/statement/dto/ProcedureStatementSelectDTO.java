package com.yelink.dfs.entity.statement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureStatementSelectDTO {

    private String saleOrderNumber;
    private String productOrderNumber;
    private String lineName;
    private String materialName;
    private String materialCode;
    private Integer current;
    private Integer size;


}
