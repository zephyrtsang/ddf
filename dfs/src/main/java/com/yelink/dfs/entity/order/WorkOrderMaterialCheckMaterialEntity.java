package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ProcedureMaterialUsedEntity;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderMaterialListMaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-12-20 20:01
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_order_material_check_material")
public class WorkOrderMaterialCheckMaterialEntity extends Model<ProductOrderMaterialListMaterialEntity> {

    /**
     * 上料防错物料id
     */
    @Schema(description = "上料防错物料id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * bom分子
     */
    @Schema(description = "bom分子")
    @TableField(value = "bom_numerator")
    private BigDecimal bomNumerator;

    /**
     * bom分母
     */
    @Schema(description = "bom分母")
    @TableField(value = "bom_denominator")
    private BigDecimal bomDenominator;

    /**
     * 物料字段
     */
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 子项类型(1001-标准件  1002-替代件)
     */
    @TableField(value = "sub_type")
    private Integer subType;

    /**
     * 子项类型名称(1001-标准件  1002-替代件)
     */
    @TableField(exist = false)
    private String subTypeName;

    /**
     * 上料顺序
     */
    @TableField(value = "seq")
    private Integer seq;

    /**
     * 单品码前缀
     */
    @TableField(value = "code_prefix")
    private String codePrefix;

    /**
     * 是否支持生产流水码管理(1-是 0-否)
     */
    @TableField(value = "is_support_code_manage")
    private Boolean isSupportCodeManage;

    /**
     * 上料工序名称
     */
    @TableField(exist = false)
    private String feedProcedureNames;


    /**
     * 工序用料列表
     */
    @TableField(exist = false)
    private List<ProcedureMaterialUsedEntity> procedureMaterialUsedList;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * CreateBy
     */
    @Schema(description = "CreateBy")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    private String createName;

    /**
     * 更新人
     */
    @Schema(description = "UpdateBy")
    @TableField(value = "update_by")
    private String updateBy;

    @TableField(exist = false)
    private String updateByName;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 主物料编号
     */
    @TableField(value = "main_material_code")
    private String mainMaterialCode;

    /**
     * 可供选择的替代物id（多个则按逗号分隔)
     */
    @Schema(description = "可供选择的替代物id（多个则按逗号分隔）")
    @TableField(value = "replace_material_id")
    private String replaceMaterialId;

    /**
     * 已选择的替代物id（多个则按逗号分隔)
     */
    @Schema(description = "已选择的替代物id（多个则按逗号分隔）")
    @TableField(value = "selected_replace_material_id")
    private String selectedReplaceMaterialId;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 已选择的替代物物料编码（多个则按逗号分隔）
     */
    @Schema(description = "已选择的替代物物料编码（多个则按逗号分隔）")
    @TableField(exist = false)
    private String selectedReplaceMaterialCode;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
