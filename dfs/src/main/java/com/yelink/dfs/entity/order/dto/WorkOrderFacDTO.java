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
public class WorkOrderFacDTO extends WorkOrderEntity {

    /**
     * 工位id
     */
    private Integer facId;

    /**
     * 工位名称
     */
    private String facName;

    /**
     * 工位绑定的设备编号
     */
    private Integer deviceId;

    /**
     * 工位绑定的设备名称
     */
    private String deviceName;

    /**
     * 过站数量
     */
    private Integer passCount;

    /**
     * 维修数量
     */
    private Integer maintainCount;
    /**
     * 操作员
     */
    private String opertorName;


}
