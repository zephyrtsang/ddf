package com.yelink.dfscommon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MaterialsSelectDTO extends MaterialEntitySelectDTO {

  /**
   * 当前页，默认1
   */
  @Schema(description = "当前页，默认1")
  private Integer current;

  /**
   * 每页显示条数，默认20
   */
  @Schema(description = "每页显示条数，默认20")
  private Integer size;

  public Integer getSize() {
    if(size == null){
      return 100;
    }
    return size;
  }

  public Integer getCurrent() {
    if(current == null){
      return 1;
    }
    return current;
  }

  /**
   * 创建时间 yyyy-MM-dd HH:mm:ss
   */
  @Schema(description = "创建开始时间 yyyy-MM-dd HH:mm:ss")
  private String createStartTime;
  /**
   * 创建时间 yyyy-MM-dd HH:mm:ss
   */
  @Schema(description = "创建结束时间 yyyy-MM-dd HH:mm:ss")
  private String createEndTime;
  /**
   * 更新时间 yyyy-MM-dd HH:mm:ss
   */
  @Schema(description = "更新开始时间 yyyy-MM-dd HH:mm:ss")
  private String updateStartTime;
  /**
   * 更新时间 yyyy-MM-dd HH:mm:ss
   */
  @Schema(description = "更新结束时间 yyyy-MM-dd HH:mm:ss")
  private String updateEndTime;

  @Schema(description = "库房id")
  private Integer warehouseId;

  @Schema(description = "是否仅查询简单的信息（不包含关联的数据）")
  private Boolean isShowSimpleInfo;
}
