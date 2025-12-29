package com.yelink.dfs.entity.model.dto;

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
public class ProductBasicUnitDTO {

    /**
     * 工作中心类型
     */
    private String workCenterType;
    /**
     * 生产基本单元id
     */
    private Integer id;

}