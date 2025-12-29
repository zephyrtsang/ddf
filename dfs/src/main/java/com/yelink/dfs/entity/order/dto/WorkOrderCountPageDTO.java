package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author 销售订单模板导入实体类
 * @Date 2022/3/2 14:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderCountPageDTO {


    /**
     * 已检查数量
     */
    private Integer checkedQuantity;

    /**
     * 不良品数量
     */
    private Integer defectiveQuantity;
    
    /**
     * 良品数
     */
    private Integer qualifiedNumber;

    /**
     * 返修良品数
     */
    private Integer repairQualifiedNumber;
    
    /**
     * 最终良品数
     */
    private Integer finalQualifiedNumber;

}
