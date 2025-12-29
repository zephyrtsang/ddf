package com.yelink.dfs.entity.product;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.product.BomStateEnum;
import com.yelink.dfs.entity.product.dto.MaterialRelateDataDTO;
import com.yelink.dfs.entity.product.vo.ReplaceSchemeVO;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.dto.dfs.GenerateRuleDetailDTO;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.oplog.formatter.DateFormatter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zhuangweiqin
 * @Date 2021-04-06 19:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "bomServiceImpl", method = "selectById", param = "id")
@TableName("dfs_bom")
public class BomEntity extends Model<BomEntity> {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @Schema(description = "ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * bom单号
     */
    @Schema(description = "bom单号")
    @TableField(value = "bom_num")
    @OpLogField(name = "bom单号", isKey = true)
    private String bomNum;

    /**
     * bom名称
     */
    @Schema(description = "bom名称")
    @TableField(value = "bom_name")
    // @LogTag(name = "BOM名称")
    @OpLogField(name = "BOM名称")
    private String bomName;

    /**
     * bom状态（1-创建 2-生效 3-停用 4-废弃）
     */
    @Schema(description = "bom状态（1-创建 2-生效 3-停用 4-废弃）")
    @TableField(value = "state")
    @OpLogField(name = "bom状态", enumClass = BomStateEnum.class)
    private Integer state;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
//    @NotBlank(message = "物料编码不能为空")
    @TableField(value = "code")
    // @LogTag(name = "物料编码")
    @OpLogField(name = "物料编码")
    private String code;

    /**
     * erp关联单据编号
     */
    @Schema(description = "erp关联单据编号")
    @TableField(value = "erp_document_code")
    // @LogTag(name = "erp关联单据编号")
    @OpLogField(name = "erp关联单据编号")
    private String erpDocumentCode;

    /**
     * 描述
     */
    @Schema(description = "描述")
    @TableField(value = "bom_describe")
    @OpLogField(name = "描述")
    private String bomDescribe;

    /**
     * 版本
     */
    @Schema(description = "版本")
    @TableField(value = "version")
    @OpLogField(name = "版本")
    private String version;

    /**
     * 版本最大修订次数
     */
    @Schema(description = "版本最大修订次数")
    @TableField(exist = false)
    private Integer versionRevision;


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
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 是否弃用
     */
    @Schema(description = "是否弃用")
    @TableField(value = "is_stop_using")
    private Integer stopUsing;

    /**
     * 子物料
     */
    @Schema(description = "子物料")
    @TableField(exist = false)
    private List<BomEntity> bomEntities;

    /**
     * 成品/半成品 关联的原料
     */
    @Schema(description = "成品/半成品 关联的原料")
    @TableField(exist = false)
    // @LogTag(name = "物料信息")
    @OpLogField(name = "绑定的子物料")
//    @UnitFormatContainer
    @Valid
    private List<BomRawMaterialEntity> bomRawMaterialEntities;

//    /**
//     * 子物料的替代方案
//     */
//    @Schema(description = "子物料的替代方案")
//    @TableField(exist = false)
//    private List<ReplaceSchemeVO> replaceSchemes;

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
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    // @LogTag(name = "状态")
    private String stateName;

    /**
     * 物料需要停用/废弃时，关联的数据
     */
    @Schema(description = "物料需要停用/废弃时，关联的数据")
    @TableField(exist = false)
    List<MaterialRelateDataDTO> materialRelateDataDTOS;


    /**
     * 审核人
     */
    @Schema(description = "审核人")
    @TableField(value = "approver")
    // @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "审核人")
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
     * 导入时间
     */
    @Schema(description = "导入时间")
    @TableField(value = "import_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date importTime;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 工艺编号
     */
    @Schema(description = "工艺编号")
    @TableField(value = "craft_code")
    // @LogTag(name = "工艺编号")
    @OpLogField(name = "工艺编号")
    private String craftCode;

    /**
     * 工艺版本号
     */
    @Schema(description = "工艺版本号")
    @TableField(value = "craft_version")
    // @LogTag(name = "工艺版本号")
    @OpLogField(name = "工艺版本号")
    private String craftVersion;

    /**
     * 工艺id
     */
    @Schema(description = "工艺id")
    @TableField(exist = false)
    private Integer craftId;

    /**
     * 附件集合
     */
    @Schema(description = "附件集合")
    @TableField(exist = false)
    protected List<AppendixEntity> appendixEntities;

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
     * 特征参数
     */
    @Schema(description = "特征参数")
    @TableField(exist = false)
    private SkuEntity skuEntity;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * BOM扩展字段1
     */
    @Schema(description = "BOM扩展字段1")
    @TableField(value = "bom_extend_one")
    @OpLogField(name = "BOM扩展字段1")
    private String bomExtendOne;

    /**
     * BOM扩展字段2
     */
    @Schema(description = "BOM扩展字段2")
    @TableField(value = "bom_extend_two")
    @OpLogField(name = "BOM扩展字段2")
    private String bomExtendTwo;

    /**
     * BOM扩展字段3
     */
    @Schema(description = "BOM扩展字段3")
    @TableField(value = "bom_extend_three")
    @OpLogField(name = "BOM扩展字段3")
    private String bomExtendThree;

    /**
     * BOM扩展字段4
     */
    @Schema(description = "BOM扩展字段4")
    @TableField(value = "bom_extend_four")
    @OpLogField(name = "BOM扩展字段4")
    private String bomExtendFour;

    /**
     * BOM扩展字段5
     */
    @Schema(description = "BOM扩展字段5")
    @TableField(value = "bom_extend_five")
    @OpLogField(name = "BOM扩展字段5")
    private String bomExtendFive;

    /**
     * BOM扩展字段6
     */
    @Schema(description = "BOM扩展字段6")
    @TableField(value = "bom_extend_six")
    @OpLogField(name = "BOM扩展字段6")
    private String bomExtendSix;

    /**
     * BOM扩展字段7
     */
    @Schema(description = "BOM扩展字段7")
    @TableField(value = "bom_extend_seven")
    @OpLogField(name = "BOM扩展字段7")
    private String bomExtendSeven;

    /**
     * BOM扩展字段8
     */
    @Schema(description = "BOM扩展字段8")
    @TableField(value = "bom_extend_eight")
    @OpLogField(name = "BOM扩展字段8")
    private String bomExtendEight;

    /**
     * BOM扩展字段9
     */
    @Schema(description = "BOM扩展字段9")
    @TableField(value = "bom_extend_nine")
    @OpLogField(name = "BOM扩展字段9")
    private String bomExtendNine;

    /**
     * BOM扩展字段10
     */
    @Schema(description = "BOM扩展字段10")
    @TableField(value = "bom_extend_ten")
    @OpLogField(name = "BOM扩展字段10")
    private String bomExtendTen;

    @Schema(description = "扩展字段1名称")
    @TableField(exist = false)
    private String bomExtendOneName;

    @Schema(description = "扩展字段2名称")
    @TableField(exist = false)
    private String bomExtendTwoName;

    @Schema(description = "扩展字段3名称")
    @TableField(exist = false)
    private String bomExtendThreeName;

    @Schema(description = "扩展字段4名称")
    @TableField(exist = false)
    private String bomExtendFourName;

    @Schema(description = "扩展字段5名称")
    @TableField(exist = false)
    private String bomExtendFiveName;

    @Schema(description = "扩展字段6名称")
    @TableField(exist = false)
    private String bomExtendSixName;

    @Schema(description = "扩展字段7名称")
    @TableField(exist = false)
    private String bomExtendSevenName;

    @Schema(description = "扩展字段8名称")
    @TableField(exist = false)
    private String bomExtendEightName;

    @Schema(description = "扩展字段9名称")
    @TableField(exist = false)
    private String bomExtendNineName;

    @Schema(description = "扩展字段10名称")
    @TableField(exist = false)
    private String bomExtendTenName;

    @Schema(description = "生效时间")
    @TableField(value = " release_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date releaseTime;

    @Schema(description = "bom原始id")
    @TableField(value = "origin_id")
    private Integer originId;

    @Schema(description = "bom原始编号")
    @TableField(value = "origin_num")
    private String originNum;

    @Schema(description = "保存为新版本")
    @TableField(exist = false)
    private Boolean saveToCopy;

    @Schema(description = "生产状态")
    @TableField(value = "production_state")
    private String productionState;

    @Schema(description = "生产状态名称")
    @TableField(exist = false)
    private String productionStateName;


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

    public void initReleaseTime() {
        if(releaseTime == null && Objects.equals(BomStateEnum.RELEASED.getCode(), this.state)) {
            releaseTime = new Date();
        }
    }

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
