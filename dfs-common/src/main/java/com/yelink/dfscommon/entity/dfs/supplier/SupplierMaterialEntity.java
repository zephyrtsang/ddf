package com.yelink.dfscommon.entity.dfs.supplier;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @Date 2021-04-07 15:26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierMaterialEntity extends Model<SupplierMaterialEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 供应商ID
     */
    @TableField(value = "supplier_id")
    private Integer supplierId;

    /**
     * 供应商编号
     */
    @TableField(value = "supplier_code")
    private String supplierCode;

    /**
     * 原料ID
     */
    @TableField(value = "material_id")
    private Integer materialId;

    /**
     * 供应商物料编码
     */
    @TableField(value = "supplier_material_code")
    private String supplierMaterialCode;

    /**
     * 状态
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 审批状态
     */
    @TableField(value = "approval_status")
    private Integer approvalStatus;

    /**
     * 审批意见
     */
    @TableField(value = "approval_suggestion")
    private Integer approvalSuggestion;

    /**
     * 审核人
     */
    @TableField(value = "reviewer")
    private String reviewer;

    /**
     * 批准人
     */
    @TableField(value = "approver")
    private String approver;

    /**
     * 审核人中文名
     */
    @TableField(exist = false)
    @LogTag(name = "审核人")
    private String reviewerNickname;

    /**
     * 批准人中文名
     */
    @TableField(exist = false)
    @LogTag(name = "批准人")
    private String approverNickname;

    /**
     * 审批状态名称
     */
    @TableField(exist = false)
    private String approvalStatusName;

    /**
     * 物料相关字段
     */
    @TableField(exist = false)
    private MaterialEntity materialFields;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
