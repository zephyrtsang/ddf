package com.yelink.dfs.entity.target.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/6/1 11:47
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TargetImportResDTO {

    /**
     * 所有可以导入的指标
     */
    private List<TargetImportDTO> allTargets;

    /**
     * 自身已添加的指标
     */
    private List<TargetImportDTO> ownTargets;

}
