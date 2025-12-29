package com.yelink.dfs.open.v1.barcode.dto;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeSimpleDTO extends Model<BarCodeSimpleDTO> {

    /**
     * BarCodeId
     */
    @Schema(description = "批次ID")
    @TableId(value = "bar_code_id", type = IdType.AUTO)
    private Integer barCodeId;

    /**
     * 条码号/标签号
     */
    @Schema(description = "条码号/标签号")
    @TableField(value = "bar_code")
    private String barCode;

    /**
     * 条码生成规则编号
     */
    @Schema(description = "条码生成规则编号")
    @TableField(value = "rule_code")
    private String ruleCode;

    /**
     * 条码类型（不同类型关联不同单号）
     */
    @Schema(description = "条码类型（不同类型关联不同单号）")
    @TableField(value = "rule_type")
    private String ruleType;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    @TableField(value = "relate_number")
    private String relateNumber;

    /**
     * 关联物料行Id,用于区分同一个单据中出现的相同物料
     */
    @Schema(description = "关联物料行Id")
    @TableField(value = "relate_material_id")
    private Integer relateMaterialId;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 状态
     */
    @Schema(description = "状态")
    @TableField(value = "state")
    private Integer state;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    private String stateName;

    /**
     * 默认数量
     */
    @Schema(description = "默认数量")
    @TableField(value = "count")
    private Double count;

    /**
     * 打印时间
     */
    @Schema(description = "打印时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "print_time")
    private Date printTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    private String createByNickName;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 供应商批号
     */
    @Schema(description = "供应商批号")
    @TableField(value = "supplier_batch")
    private String supplierBatch;

    /**
     * 供应商
     */
    @Schema(description = "供应商")
    @TableField(value = "supplier")
    private String supplier;

    /**
     * 入库日期
     */
    @Schema(description = "入库日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "warehousing_date")
    private Date warehousingDate;

    /**
     * 出库日期
     */
    @Schema(description = "出库日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "delivery_date")
    private Date deliveryDate;

    /**
     * 当前所在仓库名字
     */
    @Schema(description = "当前所在仓库名字")
    @TableField(value = "warehouse_name")
    private String warehouseName;

    /**
     * 当前所在仓库代号
     */
    @Schema(description = "当前所在仓库代号")
    @TableField(value = "warehouse_code")
    private String warehouseCode;

    /**
     * 当前库存
     */
    @Schema(description = "当前库存")
    @TableField(value = "current_inventory")
    private Double currentInventory;

    /**
     * 出库数量
     */
    @Schema(description = "出库数量")
    @TableField(value = "outbound_quantity")
    private Double outboundQuantity;

    /**
     * 入库数量
     */
    @Schema(description = "入库数量")
    @TableField(value = "receipt_quantity")
    private Double receiptQuantity;

    /**
     * 库位编码
     */
    @Schema(description = "库位编码")
    @TableField(value = "stock_location_num", updateStrategy = FieldStrategy.ALWAYS)
    private String stockLocationNum;

    /**
     * 库位名称
     */
    @Schema(description = "库位名称")
    @TableField(value = "stock_location_name", updateStrategy = FieldStrategy.ALWAYS)
    private String stockLocationName;

    /**
     * 是否已上架
     */
    @Schema(description = "是否已上架")
    @TableField(value = "is_stack")
    private Boolean isStack;

    /**
     * 自增字段
     */
    @Schema(description = "自增字段")
    @TableField(value = "seq")
    private Integer seq;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remarks;

    /**
     * 来源批次
     */
    @Schema(description = "来源批次")
    @TableField(value = "source_batch")
    private String sourceBatch;

    /**
     * 扩展字段
     */
    @Schema(description = "扩展字段")
    @TableField(value = "extend_fields")
    private String extendFields;

    /**
     * 等级
     */
    @Schema(description = "等级")
    @TableField(value = "grade")
    private String grade;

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
     * 生产数量
     */
    @Schema(description = "生产数量")
    @TableField(value = "finish_count")
    private Double finishCount;

    /**
     * 不良数量
     */
    @Schema(description = "不良数量")
    @TableField(value = "unqualified")
    private Double unqualified;

    @Schema(description = "是否已打印")
    private Boolean isPrint;


    /**
     * 生产时间
     */
    @Schema(description = "生产时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date productionTime;

    /**
     * 批次扩展属性
     */
    @Schema(description = "批次扩展属性")
    private Map<String, String> extendMap;

    /**
     * 关联的条码信息
     */
    @Schema(description = "关联的条码信息")
    private List<ProductFlowCodeEntity> codeEntities;

}
