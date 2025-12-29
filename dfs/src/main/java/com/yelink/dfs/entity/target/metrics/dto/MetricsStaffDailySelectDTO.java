package com.yelink.dfs.entity.target.metrics.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/8/15 16:45
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetricsStaffDailySelectDTO extends CommSelectPageDTO {
    /**
     * 人员姓名
     */
    private String usernameNick;
    /**
     * 月份
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDateStartTime;
    /**
     * 月份
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDateEndTime;

}
