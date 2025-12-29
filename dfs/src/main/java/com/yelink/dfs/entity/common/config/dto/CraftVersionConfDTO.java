package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 业务配置-工艺版本管理配置
 *
 * @author idea
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftVersionConfDTO {
    /**
     * 生效限制范围
     */
    private List<String> limitRange;

    /**
     * 生效限制范围下允许生效的个数
     */
    private String enableReleaseCount;

}
