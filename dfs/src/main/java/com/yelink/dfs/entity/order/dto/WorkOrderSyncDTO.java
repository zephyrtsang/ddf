package com.yelink.dfs.entity.order.dto;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2021-03-17 11:59
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderSyncDTO extends WorkOrderEntity {

    /**
     * 工艺名称
     */
    private String craftName;

    /**
     * 单位code
     */
    private String unit;

}
