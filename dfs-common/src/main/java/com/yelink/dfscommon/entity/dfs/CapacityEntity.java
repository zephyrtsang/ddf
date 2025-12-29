package com.yelink.dfscommon.entity.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author xiong
 * @Date 2021-08-18 16:12
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CapacityEntity {

    /**
     * 主键id
     */
    private Integer capacityId;

    /**
     * 产线id
     */
    private Integer lineId;

    /**
     * 产线编号
     */
    private String lineCode;

    /**
     * 产线名称
     */
    private String lineName;

    /**
     * 物料id
     */
    private Integer materialId;

    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 产能
     */
    private Integer capacity;

    /**
     * 单位类型
     */
    private Integer unitType;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 修改人
     */
    private String updateBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 修改时间
     */
    private Date updateTime;

}
