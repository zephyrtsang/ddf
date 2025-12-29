package com.yelink.dfs.open.v1.device.dto;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.OperationOrderDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceOrdersRespDTO {

  @Schema(description = "工单列表")
  private List<WorkOrderEntity> workOrder;

  @Schema(description = "作业工单列表")
  private List<OperationOrderDTO> operationOrder;


}

