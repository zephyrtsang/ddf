package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 业务配置-生产工单下推生产工单用料清单配置
 *
 * @author
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderPushMaterialListConfDTO implements Serializable {


    /**
     * 是否启用
     */
    private Boolean enable;

    /**
     * 原单状态
     */
    private List<Integer> originalOrderStates;

    /**
     * 生产工单用料清单状态
     */
    private Integer workOrderMaterialListState;

}
