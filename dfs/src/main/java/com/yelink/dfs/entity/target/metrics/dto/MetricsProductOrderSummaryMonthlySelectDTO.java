package com.yelink.dfs.entity.target.metrics.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import com.yelink.dfscommon.utils.DateUtil;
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
public class MetricsProductOrderSummaryMonthlySelectDTO extends CommSelectPageDTO {
    /**
     * 月份
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordMonthStartTime;
    /**
     * 月份
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordMonthEndTime;

    public Date getRecordMonthStartTime() {
        // yyyy-MM-01
        return recordMonthStartTime != null ? DateUtil.formatToDate(recordMonthStartTime, DateUtil.DATE_FORMAT_MOUTH) : null;
    }

    public Date getRecordMonthEndTime() {
        // 月末
        return recordMonthEndTime != null ? DateUtil.addDay(DateUtil.formatToDate(DateUtil.addMonths(recordMonthEndTime, 1), DateUtil.DATE_FORMAT_MOUTH), -1) : null;
    }

}
