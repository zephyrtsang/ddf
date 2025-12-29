package com.yelink.dfscommon.dto.pushdown.item;

import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PushDownRecordUpdateAbnormalRemarkDTO {

    @Schema(description = "目标单据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "目标单据类型")
    private String targetOrderType;

    @Schema(description = "目标单据编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "目标单据编号")
    @OpLogField(name = "目标单据编号", isKey = true)
    private String targetOrderNumber;

    @Schema(description = "目标单据物料编码")
    private String targetOrderMaterialCode;

    @Schema(description = "目标单据物料id")
    private Integer targetOrderMaterialId;

    @Schema(description = "目标单据批次号")
    private String targetOrderBatch;

    @Schema(description = "异常情况描述")
    private String abnormalRemark;


}
