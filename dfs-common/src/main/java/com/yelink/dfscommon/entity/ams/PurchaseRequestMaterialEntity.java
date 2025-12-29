package com.yelink.dfscommon.entity.ams;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-04-08 15:06
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@LogTag(bean = "requestMaterialServiceImpl", method = "getById", param = "id")
@TableName("ams_purchase_request_material")
public class PurchaseRequestMaterialEntity extends Model<PurchaseRequestMaterialEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @Schema(description = "ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 需求表ID
     */
    @Schema(description = "需求表ID")
    @TableField(value = "request_id")
    private Integer requestId;

    /**
     * 需求表编号
     */
    @Schema(description = "需求表编号")
    @TableField(value = "request_num")
    private String requestNum;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "code")
    @LogTag(isKey = true, name = "物料编码")
    private String code;

    /**
     * 物料id
     */
    @Schema(description = "物料id")
    @TableField(value = "material_id")
    private Integer materialId;

    /**
     * 所需物料数量, 1.18.1变更改为 计划数量
     */
    @Schema(description = "所需物料数量, 1.18.1变更改为 计划数量")
    @TableField(value = "num")
    @LogTag(name = "计划数量")
    private Double num;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "material_remark")
    private String materialRemarks;

    /**
     * 该物料是否存在与供应商（false-否 true-是）
     */
    @Schema(description = "该物料是否存在与供应商（false-否 true-是）")
    @TableField(exist = false)
    private boolean existMaterial;

    /**
     * 订单id
     */
    @Schema(description = "订单id")
    @TableField(exist = false)
    private Integer orderId;

    /**
     * 采购数量(关联的采购订单数量，计划数量之和)
     */
    @Schema(description = "采购数量(关联的采购订单数量，计划数量之和)")
    @TableField(value = "purchase_request_num")
    private Double purchaseRequestNum;

    /**
     * 物料 当前库存数量
     */
    @Schema(description = "物料 当前库存数量")
    @TableField(exist = false)
    private Double stockQuantity;

    /**
     * 采购数量：采购需求对应的采购订单，对应数量求和，除创建和取消状态的单据。
     */
    @Schema(description = "采购数量：采购需求对应的采购订单，对应数量求和，除创建和取消状态的单据。")
    @TableField(exist = false)
    private Double purchaseQuantity;

    /**
     * 收货数量：采购需求对应的采购订单所关联的收货单，对应收货数量求和，除创建和取消状态的单据。
     */
    @Schema(description = "收货数量：采购需求对应的采购订单所关联的收货单，对应收货数量求和，除创建和取消状态的单据。")
    @TableField(exist = false)
    private Double receiptQuantity;

    /**
     * 入库数量：关联的入库单(类型为采购入库)，对应数量求和，除创建和取消状态的单据。
     */
    @Schema(description = "入库数量：关联的入库单(类型为采购入库)，对应数量求和，除创建和取消状态的单据。")
    @TableField(exist = false)
    private Double inventoryQuantity;

    /**
     * 检验合格数量：关联的来料检验单(合格类型为合格)，对应的数量求和。
     */
    @Schema(description = "检验合格数量：关联的来料检验单(合格类型为合格)，对应的数量求和。")
    @TableField(exist = false)
    private Double qualifiedQuantity;

    /**
     * 检验不合格数量：关联的来料检验单(合格类型为不合格)，对应的数量求和。
     */
    @Schema(description = "检验不合格数量：关联的来料检验单(合格类型为不合格)，对应的数量求和。")
    @TableField(exist = false)
    private Double unqualifiedQuantity;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 要货日期
     */
    @Schema(description = "要货日期")
    @TableField(value = "purchase_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date purchaseDate;

    /**
     * 建议供应商
     */
    @Schema(description = "建议供应商")
    @TableField(value = "suggested_supplier")
    private String suggestedSupplier;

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

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
