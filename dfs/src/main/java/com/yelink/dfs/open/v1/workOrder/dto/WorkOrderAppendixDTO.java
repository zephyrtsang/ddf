package com.yelink.dfs.open.v1.workOrder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description: 附件实体类
 * @Author: zengzhengfu
 * @Date: 2022/11/9
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class WorkOrderAppendixDTO {

    /**
     * 附件名称
     */
    @Schema(description = "附件名称")
    private String fileName;

    /**
     * 附件地址
     */
    @Schema(description = "附件地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String filePath;

    /**
     * 附件类型
     */
    @Schema(description = "附件类型 materialCode-物料附件 deviceCode-设备附件 workOrderCode-工单附件 procedureCode-工序附件", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;


}
