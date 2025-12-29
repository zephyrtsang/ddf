package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 检验不良
 * @author sunwu
 * @Date 2022/10/12 14:30
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class InspectSheetDefectVO {
    /**
     * 不良id
     */
    private Integer defectId;
    /**
     * 不良名称
     */
    private String defectName;
    /**
     * 送检单数量
     */
    private Long inspectSheetCount;

}
