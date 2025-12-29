package com.yelink.dfscommon.entity.dfs.barcode;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import com.yelink.dfscommon.constant.dfs.barcode.BarCodeTypeEnum;
import com.yelink.dfscommon.dto.dfs.InspectPrintDTO;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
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
@TableName("dfs_bar_code")
public class BarCodeEntity extends Model<BarCodeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * BarCodeId
     */
    @Schema(description = "BarCodeId")
    @TableId(value = "bar_code_id", type = IdType.AUTO)
    private Integer barCodeId;

    /**
     * 条码号/标签号
     */
    @Schema(description = "条码号/标签号")
    @TableField(value = "bar_code")
    private String barCode;

    /**
     * 关联单据类型
     */
    @TableField(value = "rule_type")
    private String ruleType;

    /**
     * 关联单据类型名字（不同类型关联不同单号）
     */
    @Schema(description = "关联单据类型名字（不同类型关联不同单号）")
    @TableField(exist = false)
    private String ruleTypeName;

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
    @UnitColumn
    private String materialCode;

    /**
     * 状态
     */
    @Schema(description = "状态")
    @TableField(value = "state")
    private Integer state;

    /**
     * 数量
     */
    @Schema(description = "数量")
    @TableField(value = "count")
    @UnitFormatColumn
    private Double count;

    /**
     * 总数量
     */
    @Schema(description = "总数量")
    @TableField(exist = false)
    private Double batchCount;

    /**
     * 条码组成信息
     */
    @Schema(description = "条码组成信息")
    @TableField(value = "code_info")
    private String codeInfo;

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
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    @TableField(value = "supplier")
    private String supplier;

    /**
     * 扩展字段
     */
    @Schema(description = "扩展字段，此字段仅供内部dfs使用，如需使用请使用带barCodeExtendField前缀的字段")
    @TableField(value = "extend_fields")
    private String extendFields;

    /**
     * 批次扩展字段1
     */
    @Schema(description = "批次扩展字段1")
    @TableField(value = "bar_code_extend_field_one")
    private String barCodeExtendFieldOne;

    /**
     * 新增批次时所属的模块 ()
     * {@link BarCodeTypeEnum}
     */
    @Schema(description = "新增批次时所属的模块\n" +
            "finished--生产批次号\n" +
            "purchase--采购批次号\n" +
            "productBarCode--订单批次号\n" +
            "subcontractingReceiptBatch--委外收货批次号" +
            "productFlowCode--生产流水码\n" +
            "finishedProductCode--生产成品码\n" +
            "purchaseSingleProductCode--采购单品码\n", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(exist = false)
    private String moduleType;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    private String stateName;

    /**
     * 批量新增数量
     */
    @Schema(description = "批量新增数量")
    @TableField(exist = false)
    private Integer num;

    /**
     * 批号规则id
     */
    @Schema(description = "批号规则id")
    @TableField(exist = false)
    private Integer numberRuleId;

    /**
     * 批次号规则
     */
    @Schema(description = "批次号规则")
    @TableField(exist = false)
    private String batchNumberRule;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    private String createByNickName;

    /**
     * 生成规则json
     */
    @Schema(description = "生成规则json")
    @TableField(exist = false)
    private String ruleDetail;

    /**
     * 校验次数是否需要加1
     */
    @TableField(exist = false)
    private boolean isCheckTimesNeedAddOne;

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
     * 供应商批号
     */
    @Schema(description = "供应商批号")
    @TableField(exist = false)
    private String supplierCode;

    /**
     * 等级
     */
    @Schema(description = "等级")
    @TableField(value = "grade")
    private String grade;

    /**
     * 批次规格
     */
    @Schema(description = "批次规格")
    @TableField(value = "batch_specs")
    private Double batchSpecs;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 关联单据对象
     * 第一个string为关联单号类型
     * 第二个string为关联单号（可以是生产工单号、销售订单号、采购订单。。。多种单号）
     * 举例说明：
     * 生成采购单品码
     * relatedMap 需传 relatedMap: {"purchase": "值为具体的采购订单号"}
     */
    @TableField(exist = false)
    private Map<String, String> relatedMap;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 是否已打印
     */
    @Schema(description = "是否已打印")
    @TableField(value = "is_print")
    private Boolean isPrint;

    /**
     * 生产数量
     */
    @Schema(description = "生产数量")
    @TableField(value = "finish_count")
    @UnitFormatColumn
    private Double finishCount;

    /**
     * 不良数量
     */
    @Schema(description = "不良数量")
    @TableField(value = "unqualified")
    @UnitFormatColumn
    private Double unqualified;

    /**
     * 采购时间
     */
    @Schema(description = "采购时间")
    @TableField(value = "purchase_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date purchaseTime;


    /**
     * 生产时间
     */
    @Schema(description = "生产时间")
    @TableField(value = "production_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date productionTime;

    /**
     * 批次扩展属性
     */
    @TableField(exist = false)
    private Map<String, String> extendMap;

    /**
     * 批次打印需要的来料检验单信息
     */
    @TableField(exist = false)
    private InspectPrintDTO inspectPrint;


    @Schema(description = "入库数量")
    @TableField(value = "inventory_quantity")
    @UnitFormatColumn
    private Double inventoryQuantity;

    @Override
    public Serializable pkVal() {
        return this.barCodeId;
    }

}
