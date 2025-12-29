package com.yelink.dfs.entity.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.util.Map;


/**
 * @author shiqidi
 */
@Data
public class WorkCountPerDayDTO {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
    private Long count = 0L;
    /**
     * 动态表头，eg:
     * {
     *     "物料1": 20,
     *     "物料2": 10
     *  }
     */
    private Map<String, Long> data;
}
