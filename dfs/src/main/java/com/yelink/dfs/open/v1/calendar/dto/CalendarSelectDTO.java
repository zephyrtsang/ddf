package com.yelink.dfs.open.v1.calendar.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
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
public class CalendarSelectDTO {

  @Schema(description = "实例编号", requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "类型不能为空")
  private String instanceCode;

  @Schema(description = "实例模型",requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "实例编码不能为空")
  private String modelType;

  @Schema(description = "当前页")
  private Integer current;

  @Schema(description = "分页大小")
  private Integer size;

}

