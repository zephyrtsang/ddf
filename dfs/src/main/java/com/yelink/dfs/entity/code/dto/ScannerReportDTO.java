package com.yelink.dfs.entity.code.dto;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 扫描批次后展示给前端的对象
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScannerReportDTO {

    /**
     * 工单号
     */
    private WorkOrderEntity workOrderEntity;

    /**
     * 生产流水码
     */
    @Schema(description = "单品码")
    private String productFlowCode;

    /**
     * 操作人
     */
    private String userName;

    /**
     * 质量状态
     */
    private String qualityState;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否需要设置生产基本单元
     */
    private Boolean isSetProductionUnit;
}
