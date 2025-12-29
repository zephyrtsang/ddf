package com.yelink.dfs.entity.statement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2022/8/9 15:59
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommRemindMessageDTO {
    private String type;

    private String message;

    public static class RemindMessageType {
        /**
         * 停止 日报导出
         */
        public static final String STOP_DAILY_EXPORT = "stopDailyExport";
        /**
         * 停止 产线统计指标导出
         */
        public static final String STOP_LINE_EXPORT = "stopLineExport";
    }
}
