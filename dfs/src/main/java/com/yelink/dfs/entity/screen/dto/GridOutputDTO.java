package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangxiaocheng
 * @description: 产线当天数据dto
 * @time 2021/7/20 10:05
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class GridOutputDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 产线名称
     */
    private String gridName;

    /**
     * 统计时间
     */
    private String dateStr;


    /**
     * 产线产出
     */
    private List<LineOutputDTO> lineOutput;


}
