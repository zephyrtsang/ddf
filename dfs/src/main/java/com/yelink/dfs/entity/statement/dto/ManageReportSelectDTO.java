package com.yelink.dfs.entity.statement.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2023/7/4 16:06
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ManageReportSelectDTO extends CommSelectPageDTO {

    private String reportName;

    private String model;

    private String states;

    /**
     * 报表分类
     */
    private String reportTypeIds;
}
