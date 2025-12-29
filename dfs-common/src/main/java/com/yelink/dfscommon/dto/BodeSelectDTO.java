package com.yelink.dfscommon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @date 2022/6/21 15:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BodeSelectDTO {

    /**
     * 条码标识
     */
    @Schema(description = "条码标识")
    private String code;

    /**
     * 物料编码列表
     */
    @Schema(description = "物料编码")
    private List<String> materialCodeList;

    /**
     * 物料名称列表
     */
    @Schema(description = "物料名称")
    private List<String> materialNameList;

    /**
     * 投入开始时间
     */
    @Schema(description = "投入开始时间")
    private String startTime;

    /**
     * 投入结束时间
     */
    @Schema(description = "投入结束时间")
    private String endTime;


}
