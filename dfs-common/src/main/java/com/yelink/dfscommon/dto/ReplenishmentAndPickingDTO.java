package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReplenishmentAndPickingDTO {

    /**
     * 出入库类型
     */
    private String inOrOutType;

    /**
     * 出入库类型名称
     */
    private String inOrOutTypeName;

    //单号
    private String iventoryOrderNumber;

}
