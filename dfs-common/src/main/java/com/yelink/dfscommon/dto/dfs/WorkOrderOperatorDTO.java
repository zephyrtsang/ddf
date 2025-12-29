package com.yelink.dfscommon.dto.dfs;

import com.yelink.dfscommon.constant.dfs.order.WorkOrderOperatorTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description: 工单关联操作员
 * @Author: zengzhengfu
 * @Date: 2022/7/7
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderOperatorDTO {

    @Schema(description = "生产工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workOrderNumber;

    @Schema(description = "操作类型，不填默认为投产类型")
    private String operatorType = WorkOrderOperatorTypeEnum.INPUT.getCode();

    @Schema(description = "操作员", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> operators;


}
