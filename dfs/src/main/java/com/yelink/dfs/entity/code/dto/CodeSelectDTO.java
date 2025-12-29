package com.yelink.dfs.entity.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 生产流水码打印
 * @author yangyang
 * @Date 2021-04-07 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeSelectDTO {

  @Schema(description = "条码编号")
  private String code;

  @Schema(description = "是否展示条码关联信息")
  private Boolean isShowRelevance;

  @Schema(description = "是否展示条码属性信息")
  private Boolean isShowTarget;

  @Schema(description = "是否展示条码属性记录")
  private Boolean isShowTargetRecord;

  @Schema(description = "是否展示条码行为日志")
  private Boolean isShowLog;

  @Schema(description = "是否展示上料信息")
  private Boolean isShowFeedRecord;

  @Schema(description = "是否展示条码过站记录")
  private Boolean isShowRecord;
}

