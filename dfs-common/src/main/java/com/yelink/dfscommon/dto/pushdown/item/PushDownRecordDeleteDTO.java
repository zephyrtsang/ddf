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
public class PushDownRecordDeleteDTO {

    /**
     * 目标单据类型
     */
    @Schema(description = "目标单据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "目标单据类型不能为空")
    private String targetOrderType;

    /**
     * 目标单据编号
     */
    @Schema(description = "目标单据编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "目标单据编号不能为空")
    @OpLogField(name = "目标单据编号", isKey = true)
    private String targetOrderNumber;

    /**
     * 目标单据物料编码
     */
    @Schema(description = "目标单据物料编码")
    private String targetOrderMaterialCode;

    /**
     * 目标单据物料行id
     */
    @Schema(description = "目标单据物料行id")
    private Integer targetOrderMaterialId;

    /**
     * 目标单据批次号
     */
    @Schema(description = "目标单据批次号")
    private String targetOrderBatch;

}
