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
public class MaintainSchemeSelectDTO {

  @Schema(description = "方案名称")
  private String schemeName;

  @Schema(description = "维修方案类型, 详见枚举查询列表")
  private String schemeType;

  @Schema(description = "状态, 详见枚举查询列表")
  private Integer status;

  @Schema(description = "当前页")
  private Integer current;

  @Schema(description = "分页大小")
  private Integer size;

}

