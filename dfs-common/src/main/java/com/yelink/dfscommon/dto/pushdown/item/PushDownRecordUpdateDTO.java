package com.yelink.dfscommon.dto.pushdown.item;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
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
public class PushDownRecordUpdateDTO {

    @Schema(description = "源单据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer id;

    @Schema(description = "源单据类型")
    @OpLogField(name = "源单据类型")
    private String sourceOrderType;

    @Schema(description = "源单据编码")
    @OpLogField(name = "源单据编码", isKey = true)
    private String sourceOrderNumber;

    @Schema(description = "源单据物料行id")
    @OpLogField(name = "源单据物料行id")
    private Integer sourceOrderMaterialId;

    @Schema(description = "源单据物料编码")
    @OpLogField(name = "源单据物料编码")
    private String materialCode;

    @Schema(description = "源单据批次号")
    @OpLogField(name = "源单据批次号")
    private String sourceOrderBatch;

    @Schema(description = "源单据skuId")
    @OpLogField(name = "源单据skuId")
    private Integer sourceSkuId;

    @Schema(description = "源单据下推数量")
    @OpLogField(name = "源单据下推数量")
    private Double pushDownQuantity;

    @Schema(description = "目标单据类型")
    @NotNull(message = "目标单据类型")
    @OpLogField(name = "目标单据类型")
    private String targetOrderType;

    @Schema(description = "目标单据编号")
    @NotNull(message = "目标单据编号")
    @OpLogField(name = "目标单据编号")
    private String targetOrderNumber;

    @Schema(description = "目标单据物料编码")
    @OpLogField(name = "目标单据物料编码")
    private String targetOrderMaterialCode;

    @Schema(description = "目标单据物料id")
    @OpLogField(name = "目标单据物料id")
    private Integer targetOrderMaterialId;

    @Schema(description = "目标单据批次号")
    @OpLogField(name = "目标单据批次号")
    private String targetOrderBatch;

    @Schema(description = "异常情况描述")
    @OpLogField(name = "异常情况描述")
    private String abnormalRemark;


}
