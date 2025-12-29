package com.yelink.dfs.entity.intelligentcreation.production;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * 生产订单进度--工序详情展示对象
 * @Date 2022/5/26 11:41
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureHoursDetailVO {
    /**
     * 工艺工序名称
     */
    private String craftProcedureName;
    private String craftProcedureAlias;
    /**
     * 计划数量
     */
    private Double plannedQuantity;
    /**
     * 完成数量
     */
    private Double finishQuantity;
    /**
     * 单件工时
     */
    private Double workingHours;
    /**
     * 总工时
     */
    private Double totalWorkingHours;
    /**
     * 不良率
     */
    private Double unqualifiedRate;

    private Integer craftProcedureId;
    /**
     * 流转时长
     */
    private Double circulationDuration;


}
