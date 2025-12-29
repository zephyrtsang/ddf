package com.yelink.dfs.open.v2.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 设备组织架构信息VO
 *
 * @author xuxinyu
 * @date 2025/10/11
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeviceOrganizationInfoVO {

    @Schema(description = "公司名称")
    private String companyName;

    @Schema(description = "厂区名称")
    private String areaName;

    @Schema(description = "车间名称")
    private String gridName;

    @Schema(description = "产线名称")
    private String lineName;

    @Schema(description = "工位名称")
    private String facilitiesName;
}