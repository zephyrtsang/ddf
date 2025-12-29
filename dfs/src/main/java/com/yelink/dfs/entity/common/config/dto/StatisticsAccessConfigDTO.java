package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 质量-统计： 直通数量配置
 * @author shiqidi
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StatisticsAccessConfigDTO implements Serializable {

    /**
     * 不参与计算的不良项(多选): defectId
     */
    private List<Integer> notCalDefects;

}
