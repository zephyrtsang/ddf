package com.yelink.dfs.entity.product;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.product.BomItemTypeEnum;
import com.yelink.dfs.constant.product.MaterialReplaceStrategyEnum;
import com.yelink.dfs.constant.product.ReplaceSchemeStateEnum;
import com.yelink.dfs.entity.product.vo.ReplaceSchemeRelateBomVO;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.oplog.formatter.DateFormatter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 物料替代方案
 * @author zhuangwq
 * @Date 2022-12-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "replaceSchemeServiceImpl", method = "getById", param = "id")
@TableName("dfs_replace_scheme")
public class ReplaceSchemeEntity extends Model<ReplaceSchemeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 方案编码
     */
    @Schema(description = "方案编码")
    @TableField(value = "scheme_code")
    @OpLogField(name = "方案编码", isKey = true)
    private String schemeCode;

    /**
     * 方案名称
     */
    @Schema(description = "方案名称")
    @TableField(value = "scheme_name")
    // @LogTag(name = "方案名称")
    @OpLogField(name = "方案名称")
    private String schemeName;

    /**
     * 状态（1-创建，2-生效，3- 完成 4-关闭 5-取消）
     */
    @Schema(description = "状态（1-创建，2-生效，3- 完成 4-关闭 5-取消）")
    @TableField(value = "state")
    // @LogTag(name = "状态")
    @OpLogField(name = "状态", enumClass = ReplaceSchemeStateEnum.class)
    private Integer state;

    /**
     * 替代策略（不限制：noLimit）
     */
    @Schema(description = "替代策略（不限制：noLimit）")
    @TableField(value = "replace_strategy")
    // @LogTag(name = "替代策略")
    @OpLogField(name = "替代策略", enumClass = MaterialReplaceStrategyEnum.class)
    private String replaceStrategy = MaterialReplaceStrategyEnum.MIXED_AND_BATCH_REPLACE.getCode();

    /**
     * 替代策略中文名
     */
    @TableField(exist = false)
    private String replaceStrategyName;

    /**
     * 主物料编码
     */
    @Schema(description = "主物料编码")
    @TableField(value = "main_material_code")
    @OpLogField(name = "主物料编码")
    private String mainMaterialCode;

    /**
     * 主bom子项类型（1001-标准件）
     */
    @Schema(description = "主bom子项类型（1001-标准件）")
    @TableField(value = "main_bom_type")
    @OpLogField(name = "主bom子项类型", enumClass = BomItemTypeEnum.class)
    private Integer mainBomType;

    /**
     * 主用量：分子
     */
    @Schema(description = "主用量：分子")
    @TableField(value = "main_molecule")
    @OpLogField(name = "主用量：分子")
    private Double mainMolecule;

    /**
     * 主用量：分母
     */
    @Schema(description = "主用量：分母")
    @TableField(value = "main_denominator")
    @OpLogField(name = "主用量：分母")
    private Double mainDenominator;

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
     * 方案备注
     * @param
     * @return
     */
    @Schema(description = "方案备注")
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;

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
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 关联的替代物料(以物料维度展示)
     */
    @Schema(description = "关联的替代物料（以物料维度展示）")
    @TableField(exist = false)
    private ReplaceSchemeMaterialEntity schemeMaterialEntity;

    /**
     * 关联的替代物料
     */
    @Schema(description = "关联的替代物料")
    @TableField(exist = false)
    @OpLogField(name = "绑定的替代物料")
    private List<ReplaceSchemeMaterialEntity> schemeMaterialEntities;

    /**
     * 替代物料关联数量
     */
    @Schema(description = "替代物料关联数量")
    @TableField(exist = false)
    private Long replaceMaterialRelatedCount;

    /**
     * 替代料关联的bom
     */
    @Schema(description = "替代料关联的bom")
    @TableField(exist = false)
    private List<ReplaceSchemeRelateBomVO> replaceSchemeRelateBomVOS;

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
        return this.id;
    }

}
