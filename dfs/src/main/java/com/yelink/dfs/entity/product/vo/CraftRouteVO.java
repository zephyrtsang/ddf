package com.yelink.dfs.entity.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @description 工艺路线对象
 * @Date 2021/5/26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftRouteVO {

    /**
     * 工艺ID
     */
    @Schema(description = "工艺ID")
    private Integer craftId;
    /**
     * 新增：1，删除：2，修改：3
     */
    @Schema(description = "新增：1，删除：2，修改：3")
    private Integer updateState;

    /**
     * 工艺工序ID
     */
    @Schema(description = "工艺工序ID")
    private Integer procedureId;
    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String procedureName;
    /**
     * 工作中心类型
     */
    @Schema(description = "工作中心类型")
    private String type;
    /**
     * 下一级工序ID列表
     */
    @Schema(description = "下一级工序ID列表")
    private List<Integer> target;
    /**
     * state 颜色状态 0白色 1黄色 2绿色
     */
    @Schema(description = "state 颜色状态 0白色 1黄色 2绿色")
    private Integer state;

    /**
     * 工序编码
     */
    @Schema(description = "工序编码")
    private String procedureCode;

    /**
     * 关键工序
     */
    @Schema(description = "关键工序")
    private Boolean jumpStationCheck;

    private String alias;

    @Schema(description = "是否委外工序")
    private Integer isSubContractingOperation;

    @Schema(description = "是否为检验工序")
    private Boolean isInspectionOperation;

    @Schema(description = "是否质检工序(默认为否)")
    private Boolean isQualityProcess;

    @Schema(description = "是否维修工序(默认为否)")
    private Boolean isMaintenanceProcedure;
}
