package com.yelink.dfs.metrics.entity.dto;

import com.yelink.dfs.constant.Constant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author idea
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BasicUnitDTO {
    private String workCenterType;

    private Integer productionBasicUnitId;

}
