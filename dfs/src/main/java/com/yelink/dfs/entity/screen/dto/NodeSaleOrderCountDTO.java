package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author xiong
 * @Date 2021/11/3 10:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class NodeSaleOrderCountDTO {


    /**
     * 正常
     */
    private Integer normal;
    /**
     * 异常
     */
    private Integer abnormal;
    
    
    private Integer normalAndAbnormal;
    /**
     * 已完成
     */
    private Integer completed;

}
