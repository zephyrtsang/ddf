package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 不良统计筛选
 * @author idea
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UnqualifiedSummaryDTO {

    private List<Integer> lineIds;

}
