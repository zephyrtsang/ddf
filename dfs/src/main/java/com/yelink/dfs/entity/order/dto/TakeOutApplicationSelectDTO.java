package com.yelink.dfs.entity.order.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2022/8/4 17:49
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TakeOutApplicationSelectDTO extends CommSelectPageDTO {
    /**
     * 生产领料单号
     */
    @Schema(description = "生产领料单号")
    private String applicationNum;
    /**
     * 工单编号
     */
    @Schema(description = "工单编号")
    private String workOrderNumber;
    /**
     * 工单编号
     */
    @Schema(description = "工单名称")
    private String workOrderName;
    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;
    /**
     * 领料单状态
     */
    @Schema(description = "领料单状态")
    private Integer state;
    /**
     * 计划领料开始时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "计划领料开始时间 yyyy-MM-dd HH:mm:ss")
    private String planPickStartTime;
    /**
     * 计划领料结束时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "计划领料结束时间 yyyy-MM-dd HH:mm:ss")
    private String planPickEndTime;
    /**
     * 实际领料开始时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "实际领料开始时间 yyyy-MM-dd HH:mm:ss")
    private String actualPickStartTime;
    /**
     * 实际领料结束时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "实际领料结束时间 yyyy-MM-dd HH:mm:ss")
    private String actualPickEndTime;

    /**
     * 领料单状态
     */
    @Schema(description = "领料单状态")
    private String states;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private String approvalStatus;
}
