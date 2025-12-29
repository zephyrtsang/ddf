package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Map;

/**
 * @author huangxiaocheng
 * @description: 产量等级列表返回实体
 * @time 2021/7/20 10:05
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ReportGradeDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 时间
     */
    private String dateString;

    /**
     * 等级产量
     */
    private Map<String, Double> gradeNumber;

}
