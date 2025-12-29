package com.yelink.dfs.entity.code;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.vo.ProcedureRecordVO;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.dfs.code.CodeRelationTypeEnum;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeListEntity;
import com.yelink.oplog.annotation.OpLogField;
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
 * @author yangyang
 * @Description 单品码表
 * @Date 2022/3/31 14:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_product_flow_code")
// @LogTag(bean = "ProductFlowCodeServiceImpl", method = "getFlowCodeByCode", param = "productFlowCode")
public class ProductFlowCodeEntity extends Model<ProductFlowCodeEntity> {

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
    @OpLogField(name = "流水码", isKey = true)
    private String productFlowCode;

    /**
     * 成品码
     */
    @Schema(description = "成品码")
    @TableField(exist = false)
    private String finishedProductCode;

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
     * 生产订单号
     */
    @Schema(description = "生产订单号")
    @TableField(exist = false)
    private String productOrderNumber;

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
     * 物料类型名称
     */
    @Schema(description = "物料类型名称")
    @TableField(exist = false)
    private String materialTypeName;
    /**
     * 版本号
     */
    @Schema(description = "版本号")
    @TableField(value = "version")
    private Integer version;

    /**
     * 数量
     */
    @Schema(description = "数量")
    @TableField(exist = false)
    private Integer num;

    /**
     * 批号规则id
     */
    @Schema(description = "批号规则id")
    @TableField(exist = false)
    private Integer numberRuleId;


    /**
     * 生成规则json
     */
    @Schema(description = "生成规则json")
    @TableField(exist = false)
    private String ruleDetail;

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
     * 关联单据对象
     * 第一个string为关联单号类型
     * 第二个string为关联单号（可以是生产工单号、销售订单号、采购订单。。。多种单号）
     * 举例说明：
     *       生成采购单品码
     *       relatedMap 需传 relatedMap: {"purchase": "值为具体的采购订单号"}
     */
    @TableField(exist = false)
    private Map<String, String> relatedMap;

    /**
     * 工序过站信息
     */
    @Schema(description = "工序过站信息")
    @TableField(exist = false)
    private List<ProcedureRecordVO> recordVOList;

    /**
     * 工序过站状态
     */
    @Schema(description = "工序过站状态")
    @TableField(exist = false)
    private String recordStateName;

    /**
     * 关联条码
     */
    @TableField(exist = false)
    private String codeRelevance;

    /**
     * 物料名称
     */
    @TableField(exist = false)
    private String materialNames;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

/**
     * 特征参数skuCode
     */
    @Schema(description = "特征参数skuCode")
    @TableField(exist = false)
    private String skuCode;

    /**
     * 特征参数skuName
     */
    @Schema(description = "特征参数skuName")
    @TableField(exist = false)
    private String skuName;


    /**
     * 是否已打印
     */
    @Schema(description = "是否已打印")
    @TableField(value = "is_print")
    private Boolean isPrint;

    /**
     * 生产订单相关信息
     */
    @Schema(description = "生产订单相关信息")
    @TableField(exist = false)
    private ProductOrderEntity productOrderEntity;

    /**
     * 物料相关信息
     */
    @Schema(description = "物料相关信息")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 状态
     */
    @TableField(exist = false)
    private Integer orderState;

    @TableField(exist = false)
    private Map<String, String> numberMap;

    /**
     * 关联批次
     */
    @Schema(description = "关联批次")
    @TableField(value = "batch")
    private String batch;

    /**
     * 单品属性
     */
    @TableField(exist = false)
    private Map<String,String> targetMap;

    /**
     * 关联条码
     */
    @TableField(exist = false)
    private List<ProductFlowCodeEntity> relevanceCodes;

    /**
     * 关联属性列表
     */
    @TableField(exist = false)
    List<MaterialAttributeListEntity> materialAttributeListEntityList;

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
     * 层级
     */
    @Schema(description = "层级")
    @TableField(exist = false)
    private Integer level;

    /**
     * 批次扩展属性
     */
    @TableField(exist = false)
    private Map<String, String> extendMap;

    /**
     * 数量
     */
    @Schema(description = "数量")
    @TableField(exist = false)
    private Double count;

    /**
     * 条码日志描述
     */
    @Schema(description = "条码日志描述")
    @TableField(exist = false)
    private String codeLogDes;

    /**
     * 人工输入的编码
     */
    @Schema(description = "人工输入的编码", hidden = true)
    @TableField(exist = false)
    private String artificialCode;

    /**
     * 内部扩展信息
     */
    @Schema(description = "内部扩展信息")
    @TableField(exist = false)
    private ProductFlowCodeExtendEntity codeExtendEntity;

    public class Delete {
    }
    public class Update {
    }

    public String getTypeName() {
        return ProductFlowCodeTypeEnum.getNameByCode(type);
    }

}
