package com.yelink.dfscommon.entity.dfs.target;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 能耗假数据入参
 * 1. taskDetail入库
 * 2. 与dfs交互使用
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ConsumptionEntity {

    private List<Integer> deviceIds;

    private String targetName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date nestTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date preTime;

    private Double nestValue;

    private Double preValue;

    /**
     * 方便查看用的，当天标准值的实际系数
     */
    private Double targetFactor;

}
