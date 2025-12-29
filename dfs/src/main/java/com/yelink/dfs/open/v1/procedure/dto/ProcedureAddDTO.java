package com.yelink.dfs.open.v1.procedure.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2021-03-08 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureAddDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 工序id
     */
    @Schema(description = "工序id")
    @TableId(value = "procedure_id", type = IdType.AUTO)
    private Integer procedureId;

    /**
     * 工序名称
     */
    @NotBlank(message = "工序名称不能为空")
    @Schema(description ="工序名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "name")
    // @LogTag(name = "工序名称")
    @OpLogField(name = "工序名称")
    private String name;

    /**
     * 工序编号
     */
    @NotBlank(message = "工序编号不能为空")
    @Schema(description ="工序编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "procedure_code")
    // @LogTag(name = "工序编号")
    @OpLogField(name = "工序编号")
    private String procedureCode;

    /**
     * 工序路径编号
     */
    @Schema(description = "工序路径编号")
    @TableField(value = "procedure_path_code")
    private String procedurePathCode;

    /**
     * 工位类型id
     */
    @Schema(description = "工位类型id")
    private Integer facModelId;

    /**
     * 工位类型名称
     */
    @Schema(description = "工位类型名称")
    @TableField(value = "model_name")
    private String modelName;

    /**
     * 是否并行工序 0-否 1-是
     */
    @Schema(description = "是否并行工序 0-否 1-是")
    @TableField(value = "parallel")
    private Boolean parallel;

    /**
     * 是否最后一道工序 0-否 1-是
     */
    @Schema(description = "是否最后一道工序 0-否 1-是")
    @TableField(value = "last_procedure")
    private Boolean lastProcedure;

    /**
     * 生产描述
     */
    @Schema(description = "生产描述")
    @TableField(value = "procedure_desc")
    private String procedureDesc;

    /**
     * 附件文件url
     */
    @Schema(description = "附件文件url")
    @TableField(value = "appendix_url")
    private String appendixUrl;

    /**
     * 附件图片url
     */
    @Schema(description = "附件图片url")
    @TableField(value = "img_url")
    private String imgUrl;

    /**
     * 指导书文件编号
     */
    @Schema(description = "指导书文件编号")
    @TableField(value = "sop_code")
    private String sopCode;

    /**
     * 标准工时
     */
    @Schema(description = "标准工时")
    @TableField(value = "working_hours")
    private Integer workingHours;

    /**
     * 理论工作效率
     */
    @Schema(description = "理论工作效率")
    @TableField(value = "theory_efficiency")
    private double theoryEfficiency;

    /**
     * 创建人
     */
    @Schema(description="创建人", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "create_by")
    private String createBy;
    /**
     * 工序状态（1-创建 2-已审核 3-已批准 4-发放）
     */
    @Schema(description = "工序状态（1-创建 2-已审核 3-已批准 4-发放）")
    @TableField(value = "state")
    private Integer state;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    @TableField(value = "approver")
    // @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "批准人")
    private String approver;


    /**
     * 关联的制造单元模型ID多个
     */
    @Schema(description = "关联的制造单元模型ID多个(,分割)")
    @TableField(value = "line_model_ids")
    private String lineModelIds;

    /**
     * 关联的制造单元模型名称
     */
    @Schema(description = "关联的制造单元模型名称(,分割)")
    @TableField(value = "line_model_names")
    private String lineModelNames;

    /**
     * 是否为委外工序(默认为否) 0：否、1：完全、2：部分
     */
    @Schema(description = "是否为委外工序(默认为否) 0：否、1：完全、2：部分")
    @TableField(value = "is_sub_contracting_operation")
    private Integer isSubContractingOperation;

    /**
     * 委外供应商
     */
    @Schema(description = "委外供应商")
    @TableField(value = "out_sourcing_supplier")
    private String outSourcingSupplier;

    /**
     * 委外供应商编码
     */
    @Schema(description = "委外供应商编码")
    @TableField(value = "out_sourcing_supplier_code")
    private String outSourcingSupplierCode;

    /**
     * 是否为检验工序(默认为否)
     */
    @Schema(description = "是否为检验工序(默认为否)")
    @TableField(value = "is_inspection_operation")
    private Boolean isInspectionOperation;

    /**
     * 产线-工位类型的级联选择器需要回显的JSON数据(前端非要这个字段)
     */
    @Schema(description = "产线-工位类型的级联选择器需要回显的JSON数据")
    @TableField(value = "cascader_json_str")
    private String cascaderJsonStr;

    /**
     * 是否维修工序(默认为否)
     */
    @Schema(description = "是否维修工序(默认为否)")
    @TableField(value = "is_maintenance_procedure")
    private Boolean isMaintenanceProcedure;

    /**
     * 是否质检工序(默认为否)
     */
    @Schema(description = "是否质检工序(默认为否)")
    @TableField(value = "is_quality_process")
    private Boolean isQualityProcess;

    /**
     * 基本生产单元类型(line-产线,team-班组,device-设备),
     */
    @Schema(description = "基本生产单元类型(line-产线,team-班组,device-设备)")
    @TableField(value = "type")
    private String type;

    /**
     * 关联的多个工作中心ID
     */
    @Schema(description = "关联的多个工作中心ID")
    @TableField(value = "work_center_ids")
    private String workCenterIds;

    /**
     * 关联的多个工作中心名称
     */
    @Schema(description = "关联的多个工作中心名称")
    @TableField(value = "work_center_names")
    private String workCenterNames;


}
