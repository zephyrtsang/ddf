package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * 批次追溯查询对象
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeTrackSelectDTO {

    /**
     * 批次号
     */
    private String barCode;

    /**
     * 出入库单据号
     */
    private String stockNo;

    /**
     * 跟踪方向（出入口类型、去向or来源）
     */
    private String trackingDirection;

    /**
     * 跟踪方向（出入口类型、去向or来源）
     */
    private List<String> trackingDirections;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 不包含该id
     */
    private Integer notIncludeId;


    private Integer current;

    private Integer size;

    /**
     * 库房code
     */
    @Schema(description = "库房code")
    private String warehouseCode;
}
