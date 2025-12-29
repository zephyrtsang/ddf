package com.yelink.dfs.open.v2.code.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.code.ProductFlowCodeExtendEntity;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.dfscommon.constant.dfs.code.CodeRelationTypeEnum;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.Map;

/**
 * @author yangyang
 * @Description 单品码表
 * @Date 2022/3/31 14:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeVO {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 条码
     */
    @Schema(description = "条码")
    @TableField(value = "product_flow_code")
    private String productFlowCode;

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
     * 维修状态
     */
    @Schema(description = "维修状态")
    @TableField(value = "maintain_state")
    private Integer maintainState;

    /**
     * 维修状态名称
     */
    @Schema(description = "维修状态名称")
    @TableField(exist = false)
    private String maintainStateName;

    /**
     * 质检状态
     */
    @Schema(description = "质检状态")
    @TableField(value = "quality_state")
    private Integer qualityState;

    /**
     * 质检状态名称
     */
    @Schema(description = "质检状态名称")
    @TableField(exist = false)
    private String qualityStateName;

    /**
     * 类型
     */
    @Schema(description = "类型")
    @TableField(value = "type")
    private Integer type;


    /**
     * 类型名称
     */
    @Schema(description = "类型名称")
    @TableField(exist = false)
    private String typeName;

    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型")
    @TableField(value = "relation_type")
    private Integer relationType;

    /**
     * 关联单据类型编码
     */
    @Schema(description = "关联单据类型编码")
    @TableField(exist = false)
    private String relationTypeCode;

    public String getRelationTypeCode() {
        return CodeRelationTypeEnum.getCodeStrByCode(relationType);
    }

    /**
     * 关联单据类型名称
     */
    @Schema(description = "关联单据类型名称")
    @TableField(exist = false)
    private String relationTypeName;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    @TableField(value = "relation_number")
    private String relationNumber;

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
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料类型
     */
    @Schema(description = "物料类型")
    @TableField(value = "material_type")
    private Integer materialType;

    /**
     * 版本号
     */
    @Schema(description = "版本号")
    @TableField(value = "version")
    private Integer version;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 条码组成信息
     */
    @Schema(description = "条码组成信息")
    @TableField(value = "bar_code_info")
    private String barCodeInfo;

    /**
     * 条码生成规则编号
     */
    @Schema(description = "条码生成规则编号")
    @TableField(value = "rule_code")
    private String ruleCode;

    /**
     * 自增字段
     */
    @Schema(description = "自增字段")
    @TableField(value = "seq")
    private Integer seq;

    /**
     * 投入时间
     */
    @Schema(description = "投入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "start_time")
    private Date startTime;

    /**
     * 产出时间
     */
    @Schema(description = "产出时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "end_time")
    private Date endTime;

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
     * 物料相关信息
     */
    @Schema(description = "物料相关信息")
    @TableField(exist = false)
    private MaterialFieldVO materialFields;

    /**
     * 关联批次
     */
    @Schema(description = "关联批次")
    @TableField(value = "batch")
    private String batch;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    @TableField(value = "supplier_code")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    @TableField(exist = false)
    private String supplierName;

    /**
     * 采购时间
     */
    @Schema(description = "采购时间")
    @TableField(value = "purchase_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date purchaseTime;

    /**
     * 客户编号
     */
    @Schema(description = "客户编号")
    @TableField(value = "customer_code")
    private String customerCode;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    @TableField(value = "customer_name")
    private String customerName;

    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料编码")
    @TableField(value = "customer_material_code")
    private String customerMaterialCode;

    /**
     * 客户物料名称
     */
    @Schema(description = "客户物料名称")
    @TableField(value = "customer_material_name")
    private String customerMaterialName;

    /**
     * 客户物料规格
     */
    @Schema(description = "客户物料规格")
    @TableField(value = "customer_specification")
    private String customerSpecification;

    /**
     * 供应商物料编码
     */
    @Schema(description = "供应商物料编码")
    @TableField(value = "supplier_material_code")
    private String supplierMaterialCode;

    /**
     * 供应商物料名称
     */
    @Schema(description = "供应商物料名称")
    @TableField(value = "supplier_material_name")
    private String supplierMaterialName;

    /**
     * 供应商物料规格
     */
    @Schema(description = "供应商物料规格")
    @TableField(value = "supplier_specification")
    private String supplierSpecification;

    /**
     * 扩展属性
     */
    @Schema(description = "扩展属性")
    @TableField(exist = false)
    private Map<String, String> extendMap;

    /**
     * 数量
     */
    @Schema(description = "数量")
    @TableField(exist = false)
    private Double count;

    /**
     * 内部扩展信息
     */
    @Schema(description = "内部扩展信息")
    @TableField(exist = false)
    private ProductFlowCodeExtendEntity codeExtendEntity;

    public String getTypeName() {
        return ProductFlowCodeTypeEnum.getNameByCode(type);
    }

}
