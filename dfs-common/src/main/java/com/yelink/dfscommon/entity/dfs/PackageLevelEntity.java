package com.yelink.dfscommon.entity.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 包装层级
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PackageLevelEntity {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    private Integer id;

    /**
     * 层级
     */
    private String level;

    /**
     * 包装方案编码
     */
    private String schemeCode;

    /**
     * 容器名称
     */
    private String containerName;

    /**
     * 包装单位
     */
    private String unit;

    /**
     * 包装系数
     */
    private Double packageFactor;


}
