package com.yelink.dfs.entity.valuation.dto;

import com.yelink.dfs.constant.valuation.ValuationCalMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigStateEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigTypeEnum;
import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = false)
public class ValuationConfigSelectDTO extends BaseSortPageDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String materialStandard;

    /**
     * @see ValuationConfigTypeEnum
     * 计价类型
     */
    @Schema(description = "计价类型：material-物料, procedure-工序")
    private List<String> valuationTypes;

    /**
     * @see ValuationConfigMethodEnum
     * 计价方式
     */
    @Schema(description = "计价方式：duration-计时, count-计件")
    private List<String> valuationMethods;

    /**
     * @see ValuationConfigStateEnum
     * 配置状态:
     */
    @Schema(description = "状态集合")
    private List<Integer> states;
    @Schema(description = "计算方式集合")
    private List<ValuationCalMethodEnum> calMethods;
    @Schema(description = "创建人集合")
    private List<String> createBys;
    @Schema(description = "更新人集合")
    private List<String> updateBys;


    @Schema(description = "工序id集合")
    private List<Integer> procedureIds;

    @Schema(description = "工艺id集合")
    private List<Integer> craftIds;
}
