package com.yelink.dfs.open.v1.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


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
public class FlowCodeResultDTO {

  @Schema(description = "工单号")
  private String workOrderNumber;
  @Schema(description = "单品码")
  private String productFlowCode;
  @Schema(description = "生产流水码记录id")
  private Integer codeRecordId;
  @Schema(description = "类型名称")
  private String type;

}

