package com.yelink.dfs.entity.work.calendar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CalendarTableDTO {

    

    /**
     * 日历集合
     */
    private List<CalendarCellDTO> cells;

    /**
     * 数量汇总
     */
    private List<DateDTO> counts;
    
}
