package com.yelink.dfs.entity.defect.vo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SchemeDefectTypeSortVO {
    /**
     * 方案id
     */
    private Integer schemeId;

    /**
     * 方案类型
     */
    private String schemeType;

    /**
     * 是否为新增
     */
    private Boolean add = false;

    /**
     * 不良类型排序列表
     */
    private List<SchemeDefectTypeSortElementVO> list;


}
