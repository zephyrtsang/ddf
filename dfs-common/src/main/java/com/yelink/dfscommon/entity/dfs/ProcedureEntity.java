package com.yelink.dfscommon.entity.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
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
 * @author wuzhipan
 * @Date 2023-11-28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工序id
     */
    @Schema(description = "工序id")
    private Integer procedureId;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String name;

    /**
     * 工序别名
     */
    @Schema(description = "工序别名")
    private String alias;

    /**
     * 工序定义编号
     */
    @Schema(description = "工序定义编号")
    private String procedureCode;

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
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 工序状态（1-创建 2-已审核 3-已批准 4-发放）
     */
    @Schema(description = "工序状态（1-创建 2-已审核 3-已批准 4-发放）")
    private Integer state;

    /**
     * 附件文件
     */
    @Schema(description = "附件文件")
    private List<ProcedureFileEntity> fileList;

    /**
     * 关联的工位类型id
     */
    @Schema(description = "关联的工位类型id")
    private String facModelId;
    /**
     * 关联的工位类型(实体类列表)
     */
    @Schema(description = "关联的工位类型(实体类列表)")
    private List<ModelEntity> facModel;


    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private String stateName;

    /**
     * 创建人中文名
     */
    @Schema(description = "创建人中文名")
    private String createByNickname;

    /**
     * 更新人中文名
     */
    @Schema(description = "更新人中文名")
    private String updateByNickname;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 实际审批人签名地址
     */
    @Schema(description = "实际审批人签名地址")
    private String actualApproverSignatureUrl;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    private String actualApproverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 关联的制造单元模型ID多个
     */
    @Schema(description = "关联的制造单元模型ID多个")
    private String lineModelIds;

    /**
     * 关联的制造单元模型对象
     */
    @Schema(description = "关联的制造单元模型对象")
    private List<ModelEntity> lineModelList;

    /**
     * 关联的制造单元模型名称
     */
    @Schema(description = "关联的制造单元模型名称")
    private String lineModelNames;

    /**
     * {@link com.yelink.dfscommon.constant.dfs.OutsourcingProcedureEnum}
     * 是否为委外工序(默认为否) 0：否、1：完全、2：部分
     */
    @Schema(description = "是否为委外工序(默认为否) 0：否、1：完全、2：部分")
    private Integer isSubContractingOperation;

    /**
     * 委外供应商
     */
    @Schema(description = "委外供应商")
    private String outSourcingSupplier;

    /**
     * 委外供应商编码
     * 新版本2.21支持多选
     */
    @Schema(description = "委外供应商编码")
    private String outSourcingSupplierCode;

    /**
     * 是否为检验工序(默认为否)
     */
    @Schema(description = "是否为检验工序(默认为否)")
    private Boolean isInspectionOperation;

    /**
     * 产线-工位类型的级联选择器需要回显的JSON数据(前端非要这个字段)
     */
    @Schema(description = "产线-工位类型的级联选择器需要回显的JSON数据(前端非要这个字段)")
    private String cascaderJsonStr;

    /**
     * 是否维修工序(默认为否)
     */
    @Schema(description = "是否维修工序(默认为否)")
    private Boolean isMaintenanceProcedure;

    /**
     * 是否质检工序(默认为否)
     */
    @Schema(description = "是否质检工序(默认为否)")
    private Boolean isQualityProcess;


    /**
     * 基本生产单元类型
     */
    @Schema(description = "基本生产单元类型")
    private String type;

    /**
     * 基本生产单元类型名称
     */
    @Schema(description = "基本生产单元类型名称")
    private String typeName;
    /**
     * 关联的多个工作中心ID
     */
    @Schema(description = "关联的多个工作中心ID")
    private String workCenterIds;

    /**
     * 关联的多个工作中心名称
     */
    @Schema(description = "关联的多个工作中心名称")
    private String workCenterNames;

    /**
     * 备注
     */
    private String remark;

    /**
     * 合格检查 0-否 1-是
     */
    private Boolean qualifiedCheck;
}
