package com.yelink.dfs.open.v1.ocs.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderScreenSelectDTO {

    /**
     * 实例类型
     */
    private String instanceType;
    /**
     * 实例
     */
    private String instance;

    private String lineIds;
    private String states;

    private String reportDate;

    private Integer current;
    private Integer size;

    private List<Integer> saleOrderIds;

    /**
     * 分类类型
     */
    private String type;

    /**
     * ID列表
     */
    private String ids;

}
