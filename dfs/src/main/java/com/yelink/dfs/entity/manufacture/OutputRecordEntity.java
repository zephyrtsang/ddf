package com.yelink.dfs.entity.manufacture;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OutputRecordEntity {

    /**
     * 产量
     */
    private Integer output;

    /**
     * 时间段
     */
    private String time;

}
