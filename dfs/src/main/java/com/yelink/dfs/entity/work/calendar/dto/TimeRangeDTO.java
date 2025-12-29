package com.yelink.dfs.entity.work.calendar.dto;

import com.yelink.oplog.annotation.OpLogField;
import com.yelink.oplog.formatter.DateFormatter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TimeRangeDTO {

    /**
     * 名称
     */
    @Schema(description = "名称")
    @OpLogField(name = "名称", isKey = true)
    private String name;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    @OpLogField(name = "开始时间")
    private String start;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    @OpLogField(name = "结束时间")
    private String end;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    @OpLogField(name = "开始时间", formatter = DateFormatter.class)
    private LocalDateTime startDate;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    @OpLogField(name = "结束时间", formatter = DateFormatter.class)
    private LocalDateTime endDate;

}
