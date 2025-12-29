package com.yelink.dfs.entity.product;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.product.CraftStateEnum;
import com.yelink.dfs.constant.product.CraftTypeEnum;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfs.constant.product.ProductionStateEnum;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.dto.dfs.GenerateRuleDetailDTO;
import com.yelink.oplog.formatter.DateFormatter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author zengzhengfu
 * @Date 2021-03-15 19:39
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "craftServiceImpl", method = "getEntityById", param = "craftId")
@TableName("dfs_craft")
public class CraftEntity extends Model<CraftEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 工艺id
     */
    @Schema(description = "工艺id")
    @TableId(value = "craft_id", type = IdType.AUTO)
    private Integer craftId;

    /**
     * 工艺编号
     */
    @Schema(description = "工艺编号")
    @TableField(value = "craft_code")
    @NotNull(groups = {Insert.class}, message = "工艺编码不能为空")
    @OpLogField(name = "工艺编码", isKey = true)
    private String craftCode;

    /**
     * 工艺版本号
     */
    @Schema(description = "工艺版本号")
    @TableField(value = "craft_version")
    @OpLogField(name = "工艺版本号", isKey = true)
    private String craftVersion;

    /**
     * 工艺名称
     */
    @Schema(description = "工艺名称")
    @TableField(value = "name")
    @NotNull(groups = {Insert.class}, message = "工艺名称不能为空")
    @OpLogField(name = "工艺名称")
    private String name;

    /**
     * 物料（成品/半成品）id
     */
    @Schema(description = "物料（成品/半成品）id")
    @TableField(value = "material_id")
//    @NotNull(groups = {Insert.class, Update.class}, message = "物料id不能为空")
    private Integer materialId;

    /**
     * 生产品物料编号
     */
    @Schema(description = "生产品物料编号")
    @TableField(value = "material_code")
//    @NotNull(groups = {Insert.class, Update.class}, message = "物料编号不能为空")
    // @LogTag(name = "物料编码")
    @OpLogField(name = "物料编码")
    private String materialCode;
    @TableField(exist = false)
    private String materialName;

    /**
     * 描述
     */
    @Schema(description = "描述")
    @TableField(value = "craft_desc")
    // @LogTag(name = "工艺描述")
    @OpLogField(name = "工艺描述")
    private String craftDesc;

    /**
     * 有效期开始时间
     */
    @Schema(description = "有效期开始时间")
    @TableField(value = "validity_from")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date validityFrom;

    /**
     * 有效期结束时间
     */
    @Schema(description = "有效期结束时间")
    @TableField(value = "validity_to")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date validityTo;

    /**
     * 工艺状态（1-创建 2-已审核 3-已批准 4-发放）
     */
    @Schema(description = "工艺状态（1-创建 2-已审核 3-已批准 4-发放）")
    @TableField(value = "state")
    @OpLogField(name = "工艺状态", enumClass = CraftStateEnum.class)
    private Integer state;

    @Schema(description = "生产状态")
    @TableField(value = "production_state")
    @OpLogField(name = "生产状态", enumClass = ProductionStateEnum.class)
    private String productionState;

    @Schema(description = "生产状态名称")
    @TableField(exist = false)
    private String productionStateName;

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
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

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
     * 修改人中文名
     */
    @Schema(description = "修改人中文名")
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
     * 工序控制检查
     */
    @Schema(description = "工序控制检查")
    @TableField(value = "procedure_controller_check")
    @OpLogField(name = "工序控制检查")
    private Boolean procedureControllerCheck;

    /**
     * 工艺扩展字段
     */
    @Schema(description = "工艺扩展字段")
    @TableField(value = "extend")
    @OpLogField(name = "工艺扩展字段")
    private String extend;

    /**
     * 编制人
     */
    @Schema(description = "编制人")
    @TableField(value = "editor")
    @OpLogField(name = "编制人")
    private String editor;

    /**
     * 编制人中文名
     */
    @Schema(description = "编制人姓名")
    @TableField(value = "editor_name")
    @OpLogField(name = "编制人姓名")
    private String editorName;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 父模板ID
     */
    @Schema(description = "父模板ID")
    @TableField(value = "parent_template_id")
    private Integer parentTemplateId;

    /**
     * 是否是模板，默认否
     */
    @Schema(description = "是否是模板，默认否")
    @TableField(value = "is_template")
    private Boolean isTemplate;

    /**
     * 类型
     * {@link CraftTypeEnum}
     */
    @Schema(description = "类型(normal--正常，rework--返工)")
    @TableField(value = "type")
    @OpLogField(name = "类型", enumClass = CraftTypeEnum.class)
    private String type;

    /**
     * 类型名称
     * {@link CraftTypeEnum}
     */
    @Schema(description = "类型名称(normal--正常，rework--返工)")
    @TableField(exist = false)
    private String typeName;

    /**
     * 工艺工序
     */
    @Schema(description = "工序工艺参数配置表")
    @TableField(exist = false)
    @OpLogField(name = "绑定的工艺工序")
    private List<CraftProcedureEntity> craftProcedureEntities;

    /**
     * 有无工艺参数
     */
    @Schema(description = "有无工艺参数")
    @TableField(exist = false)
    private Boolean haveProcessParameter;

    @Schema(description = "工序物料名称")
    @TableField(exist = false)
    private String procedureMaterialNames;

    /**
     * 前端传递的编码规则对象
     */
    @TableField(exist = false)
    @ExcelIgnore
    private GenerateRuleDetailDTO generateRuleDetailDTO;

    @Schema(description = "工艺原始id")
    @TableField(value = "origin_id")
    private Integer originId;

    @Schema(description = "工艺原始编号")
    @TableField(value = "origin_code")
    private String originCode;

    @Schema(description = "工艺原始名称")
    @TableField(value = "origin_name")
    private String originName;


    @Schema(description = "保存为新版本")
    @TableField(exist = false)
    private Boolean saveToCopy;


    /**
     * 使用到的编码规则id
     *
     * @param
     * @return
     */
    @TableField(exist = false)
    @ExcelIgnore
    private Integer numberRuleId;

    /**
     * 当保存为新版本时
     * 1. 如果版本号与之前的没变, 则校验编码规则
     * 2. 如果版本号有变化, 直接使用新的版本（需要校验）
     */
    public Boolean getSaveToCopy() {
        return Optional.ofNullable(saveToCopy).orElse(false);
    }
    @Schema(description = "是否内部操作")
    @TableField(exist = false)
    private Boolean innerOperate;
    public Boolean getInnerOperate() {
        return Optional.ofNullable(innerOperate).orElse( false);
    }

    @Schema(description = "生效时间")
    @TableField(value = " release_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date releaseTime;

    /**
     * 版本最大修订次数
     */
    @Schema(description = "版本最大修订次数")
    @TableField(exist = false)
    private Integer versionRevision;

    /**
     * 工艺模板关联的物料列表
     */
    @Schema(description = "工艺模板关联的物料列表")
    @TableField(exist = false)
    private List<String> craftTempMaterialCodes;

    public String buildUniCode() {
        return originCode + Constant.SEP
                + craftVersion + Constant.SEP
                + isTemplate;
    }

    @Override
    public Serializable pkVal() {
        return this.craftId;
    }

    public interface Insert {
    }

    public interface Update {
    }
}
