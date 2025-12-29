package com.yelink.dfscommon.dto.wms;

import com.yelink.dfscommon.dto.MaterialEntityOpenSelectDTO;
import com.yelink.dfscommon.utils.CommonUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/4 20:12
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class StockInventoryOpenDTO {
    /**
     * 仓库编码
     */
    @Schema(description = "仓库编码")
    private String warehouseCode;
    /**
     * 库位编码
     */
    @Schema(description = "库位编码（支持模糊查询）")
    private String stockLocationNum;
    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;


    @Schema(description = "物料品质 0-不合格 1-合格")
    private String materialQuality;

    @Schema(description = "skuId")
    private Integer skuId;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntityOpenSelectDTO materialFields;

    @Schema(description = "当前页")
    private Integer current;
    @Schema(description = "每页显示条数")
    private Integer size;

    @Schema(description = "仓库类型")
    private String warehouseType;
    @Schema(description = "批次号")
    private String barCode;

    private List<String> barCodes;

    /**
     * 更新开始时间
     */
    private String updateStartTime;
    /**
     * 更新结束时间
     */
    private String updateEndTime;

    public Integer getSkuId() {
        return CommonUtils.getSkuId(this.skuId);
    }
}
