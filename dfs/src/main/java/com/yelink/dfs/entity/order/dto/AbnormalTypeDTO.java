package com.yelink.dfs.entity.order.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author xiong
 * @Date 2021/7/5 11:05
 */
@Data
@Builder
public class AbnormalTypeDTO {
    /**
     * 日期
     */
    private String time;
    /**
     * 总的不良类型名称
     */
    private List<String> abnormalName;

    /**
     * 不良类型
     */
    private Map<String, Integer> abnormalType;
}
