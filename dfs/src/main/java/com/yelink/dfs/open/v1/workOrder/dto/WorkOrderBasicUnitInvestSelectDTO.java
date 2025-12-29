package com.yelink.dfs.open.v1.workOrder.dto;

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
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderBasicUnitInvestSelectDTO extends BaseSortPageDTO {

    @Schema(description = "生产工单号")
    private String workOrderNumber;

    @Schema(description = "生产基本单元id")
    private List<Integer> productBasicUnitIds;


}
