package com.yelink.dfs.open.v1.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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
public class DeviceOrdersDTO {

  @Schema(description = "设备id")
  private String deviceId;

  @Schema(description = "开始时间")
  private String startDate;

  @Schema(description = "结束时间")
  private String endDate;

}

