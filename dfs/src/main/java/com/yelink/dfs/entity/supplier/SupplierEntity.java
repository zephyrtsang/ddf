package com.yelink.dfs.entity.supplier;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.supplier.SupplierCategoryEnum;
import com.yelink.dfs.constant.supplier.SupplierStateEnum;
import com.yelink.dfs.constant.supplier.SupplierTypeEnum;
import com.yelink.dfs.entity.product.MaterialEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.dto.dfs.GenerateRuleDetailDTO;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.oplog.formatter.DateFormatter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Optional;


/**
 * @author zhuangweiqin
 * @Date 2021-04-08 10:08
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "supplierServiceImpl", method = "getEntityByCode", param = "code")
@TableName("dfs_supplier")
public class SupplierEntity extends Model<SupplierEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 供应商ID
     */
    @Schema(description = "供应商ID")
    @TableId(value = "id", type = IdType.AUTO)
    @ExcelIgnore
    private Integer id;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    @TableField(value = "code")
    // @LogTag(name = "供应商编码")
    @OpLogField(name = "供应商编码",isKey = true)
    @ExcelProperty(value = "供应商编码")
    private String code;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    @NotBlank(message = "名称不能为空")
    @TableField(value = "name")
    // @LogTag(name = "供应商名称")
    @OpLogField(name = "供应商名称")
    @ExcelProperty(value = "供应商名称")
    private String name;

    /**
     * 简称
     */
    @Schema(description = "简称")
    @TableField(value = "short_name")
    // @LogTag(name = "简称")
    @OpLogField(name = "简称")
    @ExcelProperty(value = "简称")
    private String shortName;

    /**
     * 联系方式
     */
    @Schema(description = "联系方式")
    @TableField(value = "phone")
    // @LogTag(name = "供应商联系方式")
    @OpLogField(name = "供应商联系方式")
    @ExcelProperty(value = "供应商联系方式")
    private String phone;

    /**
     * 地址
     */
    @Schema(description = "地址")
    @TableField(value = "addr")
    // @LogTag(name = "供应商地址")
    @OpLogField(name = "供应商地址")
    @ExcelProperty(value = "供应商地址")
    private String addr;

    /**
     * 类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004 委外供应商：1005）
     * {@link SupplierTypeEnum}
     */
    @Schema(description = "类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004 委外供应商：1005）")
    @TableField(value = "type")
    @ExcelProperty(value = "供应商类型")
    @OpLogField(name = "供应商类型", enumClass = SupplierTypeEnum.class)
    private String type;

    @NotNull(message = "供应商类为空")
    @ExcelIgnore
    @Schema(description = "供应类别编码")
    @TableField(value = "category")
    private SupplierCategoryEnum category;

    public String getCategoryName() {
        return Optional.ofNullable(category).map(SupplierCategoryEnum::getName).orElse(null);
    }

    @ExcelProperty(value = "供应类别")
    @Schema(description = "供应类别名称")
    @TableField(exist = false)
    private String categoryName;

    /**
     * 状态
     * {@link SupplierStateEnum}
     */
    @Schema(description = "状态  (1-创建 2-生效 3-停用)", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "state")
    @ExcelIgnore
    @OpLogField(name = "供应商类型", enumClass = SupplierStateEnum.class)
    private Integer state;

    /**
     * 联系人
     */
    @Schema(description = "联系人")
    @TableField(value = "contacts")
    @ExcelIgnore
    private String contacts;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    @ExcelIgnore
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    @ExcelIgnore
    private String createBy;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    @ExcelProperty(value = "创建人")
    private String createByName;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelIgnore
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 关联的原料ID
     */
    @Schema(description = "关联的原料ID")
    @TableField(exist = false)
    @ExcelIgnore
    private List<Integer> materialIds;

    /**
     * 关联的物料对象
     */
    @Schema(description = "关联的物料对象")
    @TableField(exist = false)
    @ExcelIgnore
    @OpLogField(name = "绑定的供应商物料")
    private List<SupplierMaterialEntity> supplierMaterialList;

    /**
     * 关联的原料对象
     */
    @Schema(description = "关联的原料对象")
    @TableField(exist = false)
    // @LogTag(name = "物料")
    @ExcelIgnore
    private List<MaterialEntity> bomEntities;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    // @LogTag(name = "状态")
    @OpLogField(name = "状态")
    private String stateName;

    /**
     * 联系人名称
     */
    @Schema(description = "联系人名称")
    @TableField(exist = false)
    // @LogTag(name = "联系人")
    @OpLogField(name = "联系人")
    @ExcelProperty(value = "供应商联系人")
    private String contactsName;

    /**
     * 审核人
     */
    @Schema(description = "审批人")
    @TableField(value = "approver")
    // @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "审批人")
    @ExcelIgnore
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    @TableField(exist = false)
    @ExcelProperty(value = "审批人")
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @TableField(value = "actual_approver")
    // @LogTag(name = "审核人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "实际审批人")
    @ExcelIgnore
    private String actualApprover;

    /**
     * 实际审批人签名地址
     */
    @Schema(description = "实际审批人签名地址")
    @TableField(exist = false)
    @ExcelIgnore
    private String actualApproverSignatureUrl;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    @TableField(exist = false)
    @ExcelIgnore
    private String actualApproverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @TableField(value = "approval_status")
    // @LogTag(name = "审批状态")
    @OpLogField(name = "审批状态", enumClass = ApprovalStatusEnum.class)
    @ExcelIgnore
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    @TableField(exist = false)
    @ExcelProperty(value = "审批状态名称")
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    @TableField(value = "approval_suggestion")
    // @LogTag(name = "审批建议")
    @OpLogField(name = "审批建议")
    @ExcelIgnore
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelIgnore
    @OpLogField(name = "审批时间", formatter = DateFormatter.class)
    private Date approvalTime;

    /**
     * 综合评价
     */
    @Schema(description = "综合评价")
    @TableField(value = "comprehensive_evaluation")
    @ExcelProperty(value = "综合评价")
    @OpLogField(name = "综合评价")
    private String comprehensiveEvaluation;

    /**
     * 质量评价
     */
    @Schema(description = "质量评价")
    @TableField(value = "quality_evaluation")
    @ExcelProperty(value = "质量评价")
    @OpLogField(name = "质量评价")
    private String qualityEvaluation;

    /**
     * 交付评价
     */
    @Schema(description = "交付评价")
    @TableField(value = "delivery_evaluation")
    @ExcelProperty(value = "交付评价")
    @OpLogField(name = "交付评价")
    private String deliveryEvaluation;

    /**
     * 价格水平评价
     */
    @Schema(description = "价格水平评价")
    @TableField(value = "price_level_evaluation")
    @ExcelProperty(value = "价格水平评价")
    @OpLogField(name = "价格水平评价")
    private String priceLevelEvaluation;

    /**
     * 服务评价
     */
    @Schema(description = "服务评价")
    @TableField(value = "service_evaluation")
    @ExcelProperty(value = "服务评价")
    @OpLogField(name = "服务评价")
    private String serviceEvaluation;

    /**
     * 管理能力评价
     */
    @Schema(description = "管理能力评价")
    @TableField(value = "manage_evaluation")
    @ExcelProperty(value = "管理能力评价")
    @OpLogField(name = "管理能力评价")
    private String manageEvaluation;

    /**
     * 本厂对接人
     */
    @Schema(description = "本厂对接人")
    @TableField(value = "counterpart")
    @ExcelIgnore
    private String counterpart;

    /**
     * 本厂对接人姓名
     */
    @Schema(description = "本厂对接人姓名")
    @TableField(exist = false)
    @ExcelProperty(value = "本厂对接人")
    @OpLogField(name = "本厂对接人")
    private String counterpartName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    @ExcelProperty(value = "备注")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 等级 A类、B类、C类
     */
    @Schema(description = "等级 A类、B类、C类")
    @TableField(value = "level")
    @ExcelProperty(value = "等级")
    @OpLogField(name = "等级")
    private String level;

    /**
     * 前端传递的编码规则对象
     */
    @TableField(exist = false)
    @ExcelIgnore
    private GenerateRuleDetailDTO generateRuleDetailDTO;

    @TableField(value = "supplier_extend_field_one", updateStrategy = FieldStrategy.ALWAYS)
    @ExcelProperty(value = "扩展字段1")
    @OpLogField(name = "扩展字段1")
    private String supplierExtendFieldOne;

    @TableField(value = "supplier_extend_field_two", updateStrategy = FieldStrategy.ALWAYS)
    @ExcelProperty(value = "扩展字段2")
    @OpLogField(name = "扩展字段2")
    private String supplierExtendFieldTwo;

    @TableField(value = "supplier_extend_field_three", updateStrategy = FieldStrategy.ALWAYS)
    @ExcelProperty(value = "扩展字段3")
    @OpLogField(name = "扩展字段3")
    private String supplierExtendFieldThree;

    @TableField(value = "supplier_extend_field_four", updateStrategy = FieldStrategy.ALWAYS)
    @ExcelProperty(value = "扩展字段4")
    @OpLogField(name = "扩展字段4")
    private String supplierExtendFieldFour;

    @TableField(value = "supplier_extend_field_five", updateStrategy = FieldStrategy.ALWAYS)
    @ExcelProperty(value = "扩展字段5")
    @OpLogField(name = "扩展字段5")
    private String supplierExtendFieldFive;

    @TableField(value = "supplier_extend_field_six", updateStrategy = FieldStrategy.ALWAYS)
    @ExcelProperty(value = "扩展字段6")
    @OpLogField(name = "扩展字段6")
    private String supplierExtendFieldSix;

    @TableField(value = "supplier_extend_field_seven", updateStrategy = FieldStrategy.ALWAYS)
    @ExcelProperty(value = "扩展字段7")
    @OpLogField(name = "扩展字段7")
    private String supplierExtendFieldSeven;

    @TableField(value = "supplier_extend_field_eight", updateStrategy = FieldStrategy.ALWAYS)
    @ExcelProperty(value = "扩展字段8")
    @OpLogField(name = "扩展字段8")
    private String supplierExtendFieldEight;

    @TableField(value = "supplier_extend_field_nine", updateStrategy = FieldStrategy.ALWAYS)
    @ExcelProperty(value = "扩展字段9")
    @OpLogField(name = "扩展字段9")
    private String supplierExtendFieldNine;

    @TableField(value = "supplier_extend_field_ten", updateStrategy = FieldStrategy.ALWAYS)
    @ExcelProperty(value = "扩展字段10")
    @OpLogField(name = "扩展字段10")
    private String supplierExtendFieldTen;

    @Schema(description = "是否更新附件")
    @TableField(exist = false)
    @ExcelIgnore
    private Boolean updateAppendix;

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
     * 附件集合
     */
    @Schema(description = "附件集合")
    @TableField(exist = false)
    @ExcelIgnore
    protected List<AppendixEntity> appendixes;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
