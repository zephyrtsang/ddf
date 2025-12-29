package com.yelink.dfs.open.v2.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工单绑定的关联资源列表
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderRelevanceUpdateDTO {

    /**
     * 关联资源类型
     */
    @Schema(description = "工作中心的关联资源类型, line为制造单元,device为设备,team为班组")
    private String relevanceType;
    /**
     * 关联资源id
     */
    @Schema(description = "关联资源id")
    private Integer relevanceId;

}
