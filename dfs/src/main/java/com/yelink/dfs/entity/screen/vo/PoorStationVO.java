package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author huangxiaocheng
 * @description: 产能实体
 * @time 2021/7/20 10:05
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PoorStationVO implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 工位名称
     */
    private Integer fid;
    /**
     * 工位名称
     */
    private String fname;

    /**
     * 不良数量
     */
    private Integer num;


}
