package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 质检配置
 * @author shiqidi
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class QualityInspectionConfigDTO {

    private List<Integer> originalOrderStates;
}
