package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @Description: 编码规则界面交互实体类
 * @Author: sq
 * @Date: 2021/10/10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GenerateCodeDTO {

    /**
     * 编码规则类型
     */
    private String type;

    /**
     * 组成编码所需的map
     */
    private Map<String, String> numberMap;

    /**
     * 按XX归一所需的map
     */
    private Map<String, String> relatedMap;

}
