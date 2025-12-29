package com.yelink.dfs.entity.work.calendar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DateDTO {

    

    /**
     * 日期值
     */
    private Integer date;

    /**
     * 名称
     */
    private String name;
    
}
