package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author xiong
 * @Date 2021/10/19 11:36
 * 产线情况
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceHistogramVO implements Serializable{

    private static final long serialVersionUID = 1L;
    /**
     * 维修项目名称
     */
    private String maintenanceName;
    /**
     * 数量
     */
    private Long num;


}
