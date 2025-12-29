package com.yelink.dfs.entity.intelligentcreation.production;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author xiong
 * 生产订单进度--工序工时展示对象
 * @Date 2022/5/26 11:41
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureHoursVO {
    /**
     * 计划数量
     */
    private Double plannedQuantityTotal;
    /**
     * 单件工时
     */
    private Double workingHours;
    /**
     * 总工时
     */
    private Double totalWorkingHours;
    /**
     * 耗损工时
     */
    private Double lossWorkingHoursTotal;
    /**
     * 工序工时详情
     */
    private  List<ProcedureHoursDetailVO> detailList;
}
