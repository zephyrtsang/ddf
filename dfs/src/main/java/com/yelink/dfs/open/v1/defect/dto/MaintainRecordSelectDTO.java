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
public class MaintainRecordSelectDTO {

  @Schema(description = "工单号")
  private String workOrder;

  @Schema(description = "工位id")
  private String fid;

  @Schema(description = "物料编号")
  private String materialCode;

  @Schema(description = "工厂型号")
  private String factoryModel;

  @Schema(description = "维修类型")
  private String maintainType;

  @Schema(description = "创建时间起始")
  private String start;

  @Schema(description = "创建时间截止")
  private String end;


  @Schema(description = "问题物料原始码")
  private String replaceMaterial;

  @Schema(description = "问题物料名称")
  private String replaceMaterialName;

  @Schema(description = "当前页")
  private Integer current;

  @Schema(description = "分页大小")
  private Integer size;

}

