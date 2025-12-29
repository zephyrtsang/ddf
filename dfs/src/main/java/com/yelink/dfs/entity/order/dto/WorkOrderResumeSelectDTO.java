package com.yelink.dfs.entity.order.dto;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 工单履历查询入参
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class WorkOrderResumeSelectDTO extends BaseSortPageDTO {


    @Schema(description = "工单状态")
    private List<Integer> workOrderState;

    /**
     * 工单号: 模糊
     */
    @Schema(description = "工单号")
    private String workOrderNumber;

    /**
     * 开始时间 - 上限: <
     */
    @Schema(description = "开始时间-上限")
    private String startTimeUpper;

    /**
     * 开始时间 - 下限: >=
     */
    @Schema(description = "开始时间-下限")
    private String startTimeLower;

    /**
     * 结束时间 - 上限: <
     */
    @Schema(description = "结束时间-上限")
    private String endTimeUpper;

    /**
     * 结束时间 - 下限: >=
     */
    @Schema(description = "结束时间-下限")
    private String endTimeLower;

    @Schema(description = "操作人")
    private String operatorName;

    private Integer templateId;

}
