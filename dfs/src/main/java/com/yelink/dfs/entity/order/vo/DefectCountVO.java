package com.yelink.dfs.entity.order.vo;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

/**
 * 工单不良记录的汇总
 * @author idea
 */
@Data
@Builder
@ToString
public class DefectCountVO {

    private String defectName;

    private String defectType;

    private Integer defectId;

    private Integer count;
}
