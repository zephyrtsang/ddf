package com.yelink.dfs.entity.capacity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 默认产能配置对象
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DefaultCapacityDTO {

    /**
     * 工作中心类型
     */
    private String workCenterType;

    /**
     * 生产基本单元id
     */
    private List<Integer> productionBasicUnitIds;
}
