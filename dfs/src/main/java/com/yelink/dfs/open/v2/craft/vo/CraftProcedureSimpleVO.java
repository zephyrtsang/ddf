package com.yelink.dfs.open.v2.craft.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * @author idea
 */
@Data
@ToString
public class CraftProcedureSimpleVO {

    @Schema(description = "工艺工序id")
    private Integer id;

    @Schema(description = "工艺ID")
    private Integer craftId;

    @Schema(description = "工序ID")
    private Integer procedureId;

    @Schema(description = "工序名称")
    private String procedureName;

    @Schema(description = "工序别名")
    private String alias;

    @Schema(description = "上级工序ID")
    private String supProcedureId;

    @Schema(description = "上级工序名称")
    private String supProcedureName;

    @Schema(description = "下级工序ID")
    private String nextProcedureId;

    @Schema(description = "下级工序名称")
    private String nextProcedureName;

    @Schema(description = "是否为最后一道工序（0-否 1-是）")
    private String isLastProcedure;

    @Schema(description = "工位类型")
    private String facType;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @Schema(description = "关联的制造单元模型ID")
    private Integer lineModelId;

    @Schema(description = "关联的制造单元模型名称")
    private String lineModelName;

    @Schema(description = "是否为检验工序(默认为否)")
    private Boolean isInspectionOperation;

    @Schema(description = "是否维修工序(默认为否)")
    private Boolean isMaintenanceProcedure;

    @Schema(description = "是否质检工序(默认为否)")
    private Boolean isQualityProcess;

    @Schema(description = "是否为委外工序(默认为否); 0：否、1：完全、2：部分 ")
    private Integer isSubContractingOperation;

    @Schema(description = "委外供应商")
    private String outSourcingSupplier;

    @Schema(description = "委外供应商编码")
    private String outSourcingSupplierCode;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "工艺工序扩展字段")
    private String extend;

    @Schema(description = "工作中心id")
    private String workCenterIds;

    @Schema(description = "工作中心名称")
    private String workCenterNames;
}
