package com.yelink.dfscommon.entity.dfs.barcode;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yangyang
 * @Description 条码失效对象
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RecordDTO {

    /**
     * 单品码
     */
    @Schema(description = "单品码")
    private String productFlowCode;
    /**
     * 单品码列表, 必须是同一个工单号下的单品码
     */
    @Schema(description = "单品码列表, 必须是同一个工单号下的单品码")
    private List<String> productFlowCodes;
    /**
     * 工位id
     */
    @Schema(description = "工位id")
    Integer fid;
    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    Integer craftProcedureId;
    /**
     * 工单号
     */
    @Schema(description = "工单号")
    String workOrderNumber;
}
