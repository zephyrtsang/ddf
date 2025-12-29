package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author huangxiaocheng
 * @description: 工位节拍信息
 * @time 2021/7/22 10:05
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class FacilitiesBeatDTO implements Serializable {
    /**
     * 设施id
     */
    private Integer fid;
    /**
     * 设施名称
     */
    private String fname;

    /**
     * 节拍数
     */
    private String beat;

    /**
     * 产出数
     */
    private Long outTotal;

}
