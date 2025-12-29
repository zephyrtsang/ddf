package com.yelink.dfscommon.dto.wms;

import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2021-03-17 11:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductReceiptDocAddReq {
    @Schema(description = "工单号")
    private String workOrderNumber;
    @Schema(description = "仓库id")
    private Integer warehouseId;
    @Schema(description = "仓库code")
    private String warehouseCode;

    @Schema(description = "申请人")
    private String applyPerson;
    @Schema(description = "申请人联系方式")
    private String personPhone;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "物料字段")
    private MaterialEntity materialFields;
}
