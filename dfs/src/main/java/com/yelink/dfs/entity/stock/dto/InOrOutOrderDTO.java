package com.yelink.dfs.entity.stock.dto;

import com.yelink.dfs.entity.barcode.BarCodeEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @date 2022/4/8 17:28
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class InOrOutOrderDTO {
    /**
     * 库房编码
     */
    @Schema(description = "库房编码")
    private String warehouseCode;
    /**
     * 库房名称
     */
    @Schema(description = "库房名称")
    private String warehouseName;
    /**
     * 库单状态;0-创建 1-发放 2-完成 3-关闭 4-取消
     */
    @Schema(description = "库单状态;0-创建 1-发放 2-完成 3-关闭 4-取消")
    private Integer state;
    /**
     * 条码列表
     */
    @Schema(description = "条码列表")
    private List<BarCodeEntity> barCodeEntities;
}
