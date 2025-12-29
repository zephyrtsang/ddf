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
public class DefectSchemeSelectDTO {

  @Schema(description = "质检方案名称,模糊查询")
  private String schemeName;

  @Schema(description = "质检方案名称，精准查询")
  private String schemeAllName;


  @Schema(description = "质检方案类型, 详见枚举查询列表")
  private String schemeType;

  @Schema(description = "质检方案关联类型")
  private String type;

  /**
   * 多个状态用枚举
   */
  @Schema(description = "状态, 详见枚举查询列表")
  private String status;


  @Schema(description = "当前页")
  private Integer current;


  @Schema(description = "分页大小")
  private Integer size;

}

