package com.yelink.dfs.open.v1.procedure.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.product.ProcedureFileEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-03-08 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureEditDTO{

    private static final long serialVersionUID = 1L;

    /**
     * 工序id
     */
    @NotBlank(message = "工序id不能为空")
    @Schema(description = "工序id")
    @TableId(value = "procedure_id", type = IdType.AUTO)
    private Integer procedureId;


    /**
     * 工序名称
     */
    @NotBlank(message = "工序名称不能为空")
    @Schema(description = "工序名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "name")
    // @LogTag(name = "工序名称")
    @OpLogField(name = "工序名称", isKey = true)
    private String name;

    /**
     * 工序编号
     */
    @NotBlank(message = "工序编号不能为空")
    @Schema(description = "工序编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "procedure_code")
    // @LogTag(name = "工序编号")
    @OpLogField(name = "工序编号", isKey = true)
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
    @TableField(value = "model_id")
    private Integer modelId;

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
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 工序状态（1-创建 2-已审核 3-已批准 4-发放）
     */
    @Schema(description = "工序状态（1-创建 2-已审核 3-已批准 4-发放）")
    @TableField(value = "state")
    private Integer state;

    /**
     * 附件文件
     */
    @Schema(description = "附件文件")
    @TableField(exist = false)
    private List<ProcedureFileEntity> fileList;


    /**
     * 创建人中文名
     */
    @Schema(description = "创建人中文名")
    @TableField(exist = false)
    private String createByNickname;


    /**
     * 审核人
     */
    @Schema(description = "审核人")
    @TableField(value = "approver")
    // @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "批准人")
    private String approver;


    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @TableField(value = "actual_approver")
    // @LogTag(name = "审核人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "审核人")
    private String actualApprover;


    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @TableField(value = "approval_status")
    // @LogTag(name = "审批状态")
    @OpLogField(name = "审批状态")
    private Integer approvalStatus;


    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    @TableField(value = "approval_suggestion")
    // @LogTag(name = "审批建议")
    @OpLogField(name = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 关联的制造单元模型ID多个
     */
    @Schema(description = "关联的制造单元模型ID多个")
    @TableField(value = "line_model_ids")
    private String lineModelIds;

    /**
     * 关联的制造单元模型对象
     */
    @Schema(description = "关联的制造单元模型对象")
    @TableField(exist = false)
    private List<ModelEntity> lineModelList;

    /**
     * 关联的制造单元模型名称
     */
    @Schema(description = "关联的制造单元模型名称")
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
     * 基本生产单元类型
     */
    @Schema(description = "基本生产单元类型")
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
