package com.yelink.dfs.entity.product;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.product.ProcedureStateEnum;
import com.yelink.dfs.entity.model.ModelEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.dfs.OutsourcingProcedureEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.oplog.formatter.DateFormatter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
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
// @LogTag(bean = "procedureServiceImpl", method = "getEntityById", param = "procedureId")
@TableName("dfs_procedure")
public class ProcedureEntity extends Model<ProcedureEntity> {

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
    @Schema(description = "工序名称")
    @TableField(value = "name")
    // @LogTag(name = "工序名称")
    @OpLogField(name = "工序名称")
    private String name;

    /**
     * 工序别名
     */
    @Schema(description = "工序别名")
    @TableField(value = "alias")
    // @LogTag(name = "工序别名")
    @OpLogField(name = "工序别名")
    private String alias;

    /**
     * 工序定义编号
     */
    @Schema(description = "工序定义编号")
    @TableField(value = "procedure_code")
    // @LogTag(name = "工序定义编号")
    @OpLogField(name = "工序定义编号", isKey = true)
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
    @OpLogField(name = "工序状态", enumClass = ProcedureStateEnum.class)
    private Integer state;

    /**
     * 附件文件
     */
    @Schema(description = "附件文件")
    @TableField(exist = false)
    private List<ProcedureFileEntity> fileList;

    /**
     * 关联的工位类型id
     */
    @Schema(description = "关联的工位类型id")
    @TableField(exist = false)
    private String facModelId;
    /**
     * 关联的工位类型(实体类列表)
     */
    @Schema(description = "关联的工位类型(实体类列表)")
    @TableField(exist = false)
    private List<ModelEntity> facModel;


    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    // @LogTag(name = "状态")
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
    @Schema(description = "审批人")
    @TableField(value = "approver")
    // @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "审批人")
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
    // @LogTag(name = "审核人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "实际审批人")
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
    // @LogTag(name = "审批状态")
    @OpLogField(name = "审批状态", enumClass = ApprovalStatusEnum.class)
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
    // @LogTag(name = "审批建议")
    @OpLogField(name = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @OpLogField(name = "审批时间", formatter = DateFormatter.class)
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
    @OpLogField(name = "关联的制造单元模型名称")
    private String lineModelNames;

    /**
     * {@link com.yelink.dfscommon.constant.dfs.OutsourcingProcedureEnum}
     * 是否为委外工序(默认为否) 0：否、1：完全、2：部分
     */
    @Schema(description = "是否为委外工序(默认为否)0：否、1：完全、2：部分")
    @TableField(value = "is_sub_contracting_operation")
    @OpLogField(name = "是否为委外工序", enumClass = OutsourcingProcedureEnum.class)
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
    @OpLogField(name = "委外供应商")
    private String outSourcingSupplier;

    /**
     * 委外供应商编码
     * 新版本2.21支持多选
     */
    @Schema(description = "委外供应商编码")
    @TableField(value = "out_sourcing_supplier_code")
    @OpLogField(name = "委外供应商编码")
    private String outSourcingSupplierCode;

    /**
     * 是否为检验工序(默认为否)
     */
    @Schema(description = "是否为检验工序(默认为否)")
    @TableField(value = "is_inspection_operation")
    @OpLogField(name = "是否为检验工序")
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
    @OpLogField(name = "是否维修工序")
    private Boolean isMaintenanceProcedure;

    /**
     * 是否质检工序(默认为否)
     */
    @Schema(description = "是否质检工序(默认为否)")
    @TableField(value = "is_quality_process")
    @OpLogField(name = "是否质检工序")
    private Boolean isQualityProcess;


    /**
     * 基本生产单元类型
     */
    @Schema(description = "基本生产单元类型")
    @TableField(value = "type")
    @OpLogField(name = "基本生产单元类型", enumClass = WorkCenterTypeEnum.class)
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
    @OpLogField(name = "关联的多个工作中心名称")
    private String workCenterNames;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 合格检查 0-否 1-是
     */
    @TableField(value = "qualified_check")
    @OpLogField(name = "合格检查")
    private Boolean qualifiedCheck;

    /**
     * 是否启用
     */
    @TableField(value = "is_enable")
    @Deprecated
    private Boolean isEnable;

    /**
     * 工序定义的默认检验项
     */
    @TableField(exist = false)
    @OpLogField(name = "工序定义的默认检验项")
    private List<ProcedureDefInspectionConfigEntity> inspectionConfigEntities;

    /**
     * 工序定义的默认不良项目
     */
    @TableField(exist = false)
    @OpLogField(name = "工序定义的默认不良项目")
    private List<ProcedureDefDefectDefineEntity> defectDefineEntities;

    /**
     * 工序工艺参数
     */
    @TableField(exist = false)
    @OpLogField(name = "工序工艺参数")
    private List<ProcedureProcessParameterEntity> processParameterEntities;

    /**
     * 工序用料
     */
    @TableField(exist = false)
    @OpLogField(name = "工序用料")
    private List<ProcedureDefMaterialUsedEntity> processMaterialUsedEntities;

    /**
     * 工序设备类型
     */
    @TableField(exist = false)
    @OpLogField(name = "工序设备类型")
    private List<ProcedureDefDeviceTypeEntity> procedureDefDeviceTypeEntities;

    /**
     * 工序工时
     */
    @TableField(exist = false)
    @OpLogField(name = "工序工时")
    private ProcedureDefRelationWorkHoursEntity procedureDefRelationWorkHoursEntity;

    /**
     * 工序附件
     */
    @TableField(exist = false)
    @OpLogField(name = "工序附件")
    private List<ProcedureDefFileEntity> procedureDefFileEntities;

    /**
     * 工序检验方案
     */
    @TableField(exist = false)
    @OpLogField(name = "工序检验方案")
    private List<ProcedureDefInspectControllerEntity> procedureDefInspectControllerEntities;

    /**
     * 工序控制
     */
    @TableField(exist = false)
    @OpLogField(name = "工序控制")
    private ProcedureDefControllerConfigEntity procedureDefControllerConfigEntity;

    /**
     * 工序工装
     */
    @TableField(exist = false)
    @OpLogField(name = "工序工装")
    private List<ProcedureDefProcessAssemblyEntity> procedureDefProcessAssemblyEntities;

    /**
     * 工序质检
     */
    @TableField(exist = false)
    @OpLogField(name = "工序质检")
    private ProcedureDefDefectSchemeEntity procedureDefDefectSchemeEntity;

    /**
     * 工序维修
     */
    @TableField(exist = false)
    @OpLogField(name = "工序维修")
    private ProcedureDefMaintainSchemeEntity procedureDefMaintainSchemeEntity;
    /**
     * 工序人力
     */
    @TableField(exist = false)
    @OpLogField(name = "工序人力")
    private List<ProcedureDefPostEntity> procedureDefPostEntities;

    /**
     * 有无工艺参数
     */
    @Schema(description = "有无工艺参数")
    @TableField(exist = false)
    @OpLogField(name = "有无工艺参数")
    private Boolean haveProcessParameter;

    @Schema(description = "生效时间")
    @TableField(value = " release_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date releaseTime;

    /**
     * 关联的能力标签
     */
    @TableField(exist = false)
    @OpLogField(name = "关联的能力标签")
    private List<ProcedureDefCapacityLabelRelationEntity> labelRelationEntities;

    /**
     * 使用到的编码规则id
     *
     * @param
     * @return
     */
    @TableField(exist = false)
    @ExcelIgnore
    private Integer numberRuleId;

    @Override
    public Serializable pkVal() {
        return this.procedureId;
    }

}
