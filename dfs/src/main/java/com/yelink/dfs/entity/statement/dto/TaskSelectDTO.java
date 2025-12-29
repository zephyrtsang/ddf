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
public class TaskSelectDTO extends CommSelectPageDTO {
    /**
     * {@link com.yelink.dfs.constant.statement.ReportModelEnum}
     */
    private String model;

    /**
     * 所属报表id
     */
    private Integer reportId;

    private String taskCode;

    private String states;
}
