package com.yelink.dfs.open.v1.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.common.sort.BasePageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * 设备oee 图表
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DeviceOeeChartDTO extends BasePageDTO {

  /**
   * 设备id
   */
  @Schema(description = "设备id")
  @NotNull
  private Integer deviceId;

  /**
   * 时间类型： day, week, month
   */
  @Schema(description = "时间类型： day, week, month")
  private String dateType;

  /**
   * 开始日期
   */
  @Schema(description = "开始日期")
  @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
  private Date start;

  /**
   * 结束日期
   */
  @Schema(description = "结束日期")
  @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
  private Date end;

}

