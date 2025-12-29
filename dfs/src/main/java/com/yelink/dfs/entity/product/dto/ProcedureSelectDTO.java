package com.yelink.dfs.entity.product.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/4 20:51
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ProcedureSelectDTO extends CommSelectPageDTO {
    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;
    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String name;
    /**
     * 工序编号
     */
    @Schema(description = "工序编号")
    private String code;
    /**
     * 工序状态(多个逗号分割)1-创建，4-生效
     */
    @Schema(description = "工序状态(多个逗号分割)1-创建，4-生效")
    private String state;

    /**
     * 生产基本单元类型(多个逗号分割)
     */
    @Schema(description = "生产基本单元类型(多个逗号分割)")
    private String type;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String workCenterNames;

    /**
     * 是否为委外工序(默认为否)
     */
    @Schema(description = "是否为委外工序(0：否、1：完全、2：部分)(多个逗号分割)")
    private String isSubContractingOperation;

    /**
     * 委外供应商
     */
    @Schema(description = "委外供应商")
    private String outSourcingSupplier;

    /**
     * 是否为检验工序(默认为否)
     */
    @Schema(description = "是否为检验工序(默认为否)")
    private Boolean isInspectionOperation;

    /**
     * 是否质检工序
     */
    private Boolean isQualityProcess;

    /**
     * 工序查询，支持编码，名称，别名查询
     */
    @Schema(description = "工序查询，支持编码，名称，别名查询")
    private String procedureSearch;

    /**
     * 工序状态(多个逗号分割)1-创建，4-生效
     */
    @Schema(description = "工位类型id(多个逗号分割)")
    private String facModelIds;

    @Schema(description = "是否启用")
    private Boolean isEnable;

    private List<String> procedureIds;
}
