package com.yelink.dfs.open.v1.defect.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintainStatementSelectDTO {

  @Schema(description = "工单号")
  private String workOrder;

  @Schema(description = "工位id")
  private Integer fid;

  @Schema(description = "物料编号")
  private String materialCode;

  @Schema(description = "工厂型号")
  private String factoryModel;

  @Schema(description = "创建时间起始")
  private String start;

  @Schema(description = "创建时间截止")
  private String end;

  @Schema(description = "当前页")
  private Integer current;

  @Schema(description = "分页大小")
  private Integer size;

}

