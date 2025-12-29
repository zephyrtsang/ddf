package com.yelink.dfs.open.v2.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工单绑定的客户对象
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkCenterDetailVO {

    @Schema(description = "工作中心id")
    private Integer id;

    @Schema(description = "工作中心编码")
    private String code;

    @Schema(description = "工作中心名称")
    private String name;

    @Schema(description = "厂区id")
    private Integer areaId;

    @Schema(description = "负责人账号")
    private String magName;

    @Schema(description = "主资源对象")
    private WorkCenterProductResourceVO mainResource;

    @Schema(description = "关联资源对象")
    private WorkCenterProductResourceVO relatedResource;

}
