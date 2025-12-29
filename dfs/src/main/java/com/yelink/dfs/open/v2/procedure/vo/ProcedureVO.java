package com.yelink.dfs.open.v2.procedure.vo;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureVO {


    /**
     * 工序id
     */
    @Schema(description = "工序id")
    @TableId(value = "procedure_id", type = IdType.AUTO)
    private Integer procedureId;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    @TableField(value = "name")
    private String name;

    /**
     * 工序别名
     */
    @Schema(description = "工序别名")
    @TableField(value = "alias")
    private String alias;

    /**
     * 工序定义编号
     */
    @Schema(description = "工序定义编号")
    @TableField(value = "procedure_code")
    private String procedureCode;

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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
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
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    private String stateName;

    /**
     * 创建人中文名
     */
    @Schema(description = "创建人中文名")
    @TableField(exist = false)
    private String createByNickname;

    /**
     * 更新人中文名
     */
    @Schema(description = "更新人中文名")
    @TableField(exist = false)
    private String updateByNickname;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    @TableField(value = "approver")
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    @TableField(exist = false)
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @TableField(value = "actual_approver")
    private String actualApprover;

    /**
     * 实际审批人签名地址
     */
    @Schema(description = "实际审批人签名地址")
    @TableField(exist = false)
    private String actualApproverSignatureUrl;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    @TableField(exist = false)
    private String actualApproverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @TableField(value = "approval_status")
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    @TableField(exist = false)
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    @TableField(value = "approval_suggestion")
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
     * 关联的制造单元模型名称
     */
    @Schema(description = "关联的制造单元模型名称")
    @TableField(value = "line_model_names")
    private String lineModelNames;

    /**
     * {@link com.yelink.dfscommon.constant.dfs.OutsourcingProcedureEnum}
     * 是否为委外工序(默认为否) 0：否、1：完全、2：部分
     */
    @Schema(description = "{@link com.yelink.dfscommon.constant.dfs.OutsourcingProcedureEnum} 是否为委外工序(默认为否) 0：否、1：完全、2：部分")
    @TableField(value = "is_sub_contracting_operation")
    private Integer isSubContractingOperation;
    /**
     * 是否为委外工序名称
     */
    @Schema(description = "是否为委外工序名称")
    @TableField(exist = false)
    private String isSubContractingOperationName;

    /**
     * 委外供应商
     */
    @Schema(description = "委外供应商")
    @TableField(value = "out_sourcing_supplier")
    private String outSourcingSupplier;

    /**
     * 委外供应商编码
     * 新版本2.21支持多选
     */
    @Schema(description = "委外供应商编码 新版本2.21支持多选")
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
    @Schema(description = "产线-工位类型的级联选择器需要回显的JSON数据(前端非要这个字段)")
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
     * 基本生产单元类型名称
     */
    @Schema(description = "基本生产单元类型名称")
    @TableField(exist = false)
    private String typeName;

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

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 合格检查 0-否 1-是
     */
    @Schema(description = "合格检查 0-否 1-是")
    @TableField(value = "qualified_check")
    private Boolean qualifiedCheck;

    /**
     * 是否启用
     */
    @Schema(description = "是否启用")
    @TableField(value = "is_enable")
    private Boolean isEnable;

    /**
     * 生效时间
     */
    @Schema(description = "生效时间")
    @TableField(value = " release_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date releaseTime;

    /**
     * 有无工艺参数
     */
    @Schema(description = "有无工艺参数")
    @TableField(exist = false)
    private Boolean haveProcessParameter;


    @Schema(description = "工序检验项")
    @TableField(exist = false)
    private List<ProcedureDefInspectionConfigVO> inspectionConfigEntities;

    @Schema(description = "工序不良项目")
    @TableField(exist = false)
    private List<ProcedureDefDefectDefineVO> defectDefineEntities;

    @Schema(description = "工序工艺参数")
    @TableField(exist = false)
    private List<ProcedureDefProcessParameterVO> processParameterEntities;

    @Schema(description = "工序用料")
    @TableField(exist = false)
    private List<ProcedureDefMaterialUsedVO> processMaterialUsedEntities;

    @Schema(description = "工序工时")
    @TableField(exist = false)
    private ProcedureDefRelationWorkHoursVO procedureDefRelationWorkHoursEntity;

    @Schema(description = "附件文件")
    @TableField(exist = false)
    private List<ProcedureDefFileVO> procedureDefFileEntities;

    @Schema(description = "工序检验方案")
    @TableField(exist = false)
    private List<ProcedureDefInspectControllerVO> procedureDefInspectControllerEntities;

    @Schema(description = "工序控制")
    @TableField(exist = false)
    private ProcedureDefControllerConfigVO procedureDefControllerConfigEntity;

    @Schema(description = "工序工装")
    @TableField(exist = false)
    private List<ProcedureDefProcessAssemblyVO> procedureDefProcessAssemblyEntities;

    @Schema(description = "工序质检")
    @TableField(exist = false)
    private ProcedureDefDefectSchemeVO procedureDefDefectSchemeEntity;

    @Schema(description = "工序维修")
    @TableField(exist = false)
    private ProcedureDefMaintainSchemeVO procedureDefMaintainSchemeEntity;

    @Schema(description = "工序人力")
    @TableField(exist = false)
    private List<ProcedureDefPostVO> procedureDefPostEntities;

}
