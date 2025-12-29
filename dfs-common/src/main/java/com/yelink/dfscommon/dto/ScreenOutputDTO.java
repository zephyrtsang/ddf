package com.yelink.dfscommon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-10-27 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScreenOutputDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 单位
     */
    private String unit;

    /**
     * 每日产量
     */
    private List<ScreenOutput> list;

    @Data
    @Builder
    public static class ScreenOutput implements Serializable {
        private static final long serialVersionUID = 1L;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        private Date time;
        private Double completed;
        /**
         * 双单位转换后的每日产量
         */
        private Double convertedCompleted;
    }

}

