package com.yelink.dfs.entity.code.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Map;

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
public class CodeTargetSubmitDTO {

  /**
   * 指标英文名
   */
  private String code;

  private Map<String,String> target;

}

