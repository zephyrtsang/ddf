package com.yelink.dfs.entity.statistics;

import com.yelink.dfs.entity.model.FacilitiesEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @Description: 产线看板--产线工位状态统计
 * @Author: zengzhengfu
 * @Date: 2021/3/10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CubicleStateDTO {

    /**
     * 运行的数量
     */
    private Integer runningCount;
    /**
     * 暂停数量
     */
    private Integer suspendCount;
    /**
     * 停止数量
     */
    private Integer stopCount;
    /**
     * 运行数量百分比
     */
    private Float runningRate;
    /**
     * 暂停数量百分比
     */
    private Float suspendRate;
    /**
     * 停止数量百分比
     */
    private Float stopRate;
    /**
     * 工位列表
     */
    private List<FacilitiesEntity> facilities;


}

