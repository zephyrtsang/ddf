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
public class DefectDefineSelectDTO {

  @Schema(description = "不良定义名称")
  private String defectName;

  @Schema(description = "不良定义类型")
  private String defectType;

  @Schema(description = "创建时间起始")
  private String start;

  @Schema(description = "创建时间截止")
  private String end;

  @Schema(description = "当前页")
  private Integer current;

  @Schema(description = "分页大小")
  private Integer size;

  @Schema(description = "状态，多个用逗号隔开")
  private String states;

  @Schema(description = "不良描述")
  private String description;

}

