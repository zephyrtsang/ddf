package com.yelink.dfs.entity.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 
 * @author liangyurong
 * @date 2022-9-28
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class OrderTraceVO {
    /**
     * 单据类型
     */
    private String orderType;

    /**
     * 单据类型名称
     */
    private String orderTypeName;
    private  Integer state;
    private String stateName;
    private String orderNumber;
    private Integer orderId;
    private String materialCode;
    private String materialName;
    private String procedureName;

}
