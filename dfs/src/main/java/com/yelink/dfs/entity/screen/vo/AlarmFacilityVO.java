package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AlarmFacilityVO {

    private Integer fid;

    private String fname;

    private Long durationMs;

    private Long durationMin;

    private Integer alarmCount;
}
