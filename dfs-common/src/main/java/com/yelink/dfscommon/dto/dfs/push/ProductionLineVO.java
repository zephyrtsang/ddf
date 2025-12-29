package com.yelink.dfscommon.dto.dfs.push;

import lombok.Data;
import lombok.ToString;

/**
 * 按工艺路线下推工单的制造单元对象
 *
 * @author sunwu
 * @Date 2024/9/10 9:22
 */
@Data
@ToString
public class ProductionLineVO {

    /**
     * 生产线id
     */
    private Integer productionLineId;

    /**
     * 产线名称
     */
    private String name;

}
