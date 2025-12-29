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
public class MaintainDefineSelectDTO {

  @Schema(description = "维修定义名称")
  private String maintainName;

  @Schema(description = "维修类型")
  private String maintainType;

  @Schema(description = "当前页")
  private Integer current;

  @Schema(description = "分页大小")
  private Integer size;

  @Schema(description = "状态，多个逗号隔开")
  private String states;

  @Schema(description = "维修描述")
  private String description;

}

