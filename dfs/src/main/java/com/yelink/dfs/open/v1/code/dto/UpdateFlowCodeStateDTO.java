package com.yelink.dfs.open.v1.code.dto;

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
public class UpdateFlowCodeStateDTO {

  @Schema(description = "流水码/单品码")
  private List<String> codes;

  @Schema(description = "状态  0-未打印 1-已打印")
  private Integer state;

}

