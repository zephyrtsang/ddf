package com.yelink.dfs.entity.defect.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuzhipan
 * @date 2023/09/21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefectAppointNoticeDTO {


    /**
     * 工单号
     */
    @Schema(description = "生产工单号")
    private String workOrderNumber;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String userName;

    /**
     * 不良ID
     */
    @Schema(description = "不良ID")
    private Integer defectId;

    /**
     * 不良名称
     */
    @Schema(description = "不良名称")
    private String defectName;

    /**
     * 不良数量
     */
    @Schema(description = "不良数量")
    private Double defectNum;

}
