package com.yelink.dfs.open.v1.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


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
public class DeviceOeeDTO {

  /**
   * 设备codes，多个code用逗号分隔
   */
  @Schema(description = "设备codes，多个code用逗号分隔")
  private String deviceCodes;

  /**
   * 时间
   */
  @Schema(description = "时间")
  @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
  private Date date;

}

