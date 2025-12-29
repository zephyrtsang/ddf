package com.yelink.dfs.open.v2.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工单绑定的工作中心对象
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderRelatedWorkCenterVO {

    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    private Integer workCenterId;

    /**
     * 工作中心编码
     */
    @Schema(description = "工作中心编码")
    private String workCenterCode;
    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String workCenterName;

    /**
     * 工作中心类型
     */
    @Schema(description = "工作中心的主资源类型, line为制造单元,device为设备,team为班组")
    private String workCenterType;

}
