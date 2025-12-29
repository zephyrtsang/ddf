package com.yelink.dfs.entity.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * @author yejiarun
 * @date 2021/5/26 14:42
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DurationVo {

    /**
     * 开始时间
     */
    private String startDate;
    /**
     * 结束时间
     */
    private String endDate;

    /**
     * 开始时间
     */
    private LocalDateTime start;
    /**
     * 结束时间
     */
    private LocalDateTime end;
}
