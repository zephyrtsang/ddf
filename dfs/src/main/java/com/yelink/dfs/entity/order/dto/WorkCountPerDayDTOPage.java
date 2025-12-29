package com.yelink.dfs.entity.order.dto;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 动态表头，eg:
 * {
 *     "date": "2022-08-26 00:00:00",
 *     "物料1": 20,
 *     "物料2": 10
 *  }
 * @author shiqidi
 */
@Data
public class WorkCountPerDayDTOPage extends Page<WorkCountPerDayDTO> {

    /**
     * 会变动的表头名称，eg:
     * ["物料1", "物料2", "物料3"]
     */
    private List<String> headNames = Collections.emptyList();

    /**
     * 列的统计，总的（不是分页的）
     */
    private Map<String, Long> statistics;

    /**
     * 最终所有的合计
     */
    private Long totalSum = 0L;

}
