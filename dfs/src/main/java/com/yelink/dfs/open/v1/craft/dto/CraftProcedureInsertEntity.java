package com.yelink.dfs.open.v1.craft.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-05-25 21:17
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureInsertEntity {


    /**
     * 工艺ID
     */
    @Schema(description = "工艺ID",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {Insert.class},message = "工艺ID不能为空")
    private Integer craftId;

    /**
     * 工序ID
     */
    @Schema(description = "工序ID",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {Insert.class},message = "工序ID不能为空")
    private Integer procedureId;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {Insert.class},message = "工序名称不能为空")
    private String procedureName;

    /**
     * 上级工序ID
     */
    @Schema(description = "上级工序ID,存在时填写")
    private String supProcedureId;

    /**
     * 上级工序名称
     */
    @Schema(description = "上级工序名称,存在时填写")
    private String supProcedureName;

    /**
     * 是否为最后一道工序（0-否 1-是）
     */
    @Schema(description = "是否为最后一道工序（0-否 1-是）",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {Insert.class},message = "是否为最后一道工序（0-否 1-是）不能为空")
    private String isLastProcedure;

    /**
     * 工位类型
     */
    @Schema(description = "工位类型")
    private String facType;

    /**
     * 附件url（无用）
     */
    @Schema(description = "附件url（无用）")
    private String fileUrl;

    /**
     * 附件名称(无用)
     */
    @Schema(description = "附件名称(无用)")
    private String fileName;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    /**
     * 关联的制造单元模型ID
     */
    @Schema(description = "关联的制造单元模型ID")
    private Integer lineModelId;

    /**
     * 关联的制造单元模型名称
     */
    @Schema(description = "关联的制造单元模型名称")
    private String lineModelName;

    /**
     * 是否为委外工序(默认为否) 0：否、1：完全、2：部分
     */
    @Schema(description = "是否为委外工序(默认为否) 0：否、1：完全、2：部分",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {Insert.class},message = "是否为委外工序(默认为否) 0：否、1：完全、2：部分,不能为空")
    private Integer isSubContractingOperation;

    /**
     * 委外供应商
     */
    @Schema(description = "委外供应商")
    private String outSourcingSupplier;

    /**
     * 委外供应商编码
     */
    @Schema(description = "委外供应商编码")
    private String outSourcingSupplierCode;

    /**
     * 是否为检验工序(默认为否)
     */
    @Schema(description = "是否为检验工序(默认为否)",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {Insert.class},message = "是否为检验工序(默认为否)不能为空")
    private Boolean isInspectionOperation;

    /**
     * 工序组(使用UUID作为组标识)
     */
    @Schema(description = "工序组(使用UUID作为组标识)")
    private String craftProcedureGroup;

    /**
     * 是否维修工序(默认为否)
     */
    @Schema(description = "是否维修工序(默认为否)",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {Insert.class},message = "是否维修工序(默认为否)不能为空")
    private Boolean isMaintenanceProcedure;

    /**
     * 是否质检工序(默认为否)
     */
    @Schema(description = "是否质检工序(默认为否)",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = {Insert.class},message = "是否质检工序(默认为否)不能为空")
    private Boolean isQualityProcess;

    /**
     * 基本生产单元类型
     */
    @Schema(description = "基本生产单元类型")
    private String type;

    /**
     * 是工作中心ID
     */
    @Schema(description = "是工作中心ID")
    private String workCenterIds;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String workCenterNames;

    /**
     * 工艺工序扩展字段
     */
    @Schema(description = "工艺工序扩展字段")
    private String extend;

    @Schema(description = "备注")
    private String remark;


    public interface Insert {
    }
}
