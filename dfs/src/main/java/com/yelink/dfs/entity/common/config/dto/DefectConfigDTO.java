package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 质量：不良配置
 * @author shiqidi
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DefectConfigDTO implements Serializable {

    /**
     * 工单不良数来源(多选)
     */
    private List<Integer> workOrderUnqualifiedSource;

    /**
     * 不参与计算的工位(多选): fid
     */
    private List<Integer> notCalFacilities;

    /**
     * 不参与计算的不良项(多选): defectId
     */
    private List<Integer> notCalDefects;

}
