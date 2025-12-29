package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.dto.dfs.BomKeyDTO;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.qms.QualityInspectionSchemeEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialEntity implements Serializable {

    protected static final long serialVersionUID = 1L;

    /**
     * 物料ID,也用于订单物料行ID
     */
    @Schema(description = "物料ID,也用于订单物料行ID")
    @TableId(value = "id", type = IdType.AUTO)
    protected Integer id;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）")
    @TableField(value = "state")
    protected Integer state;

    /**
     * 物料编码（根据生成规则生成或输入）
     */
    @Schema(description = "物料编码（根据生成规则生成或输入）")
    @TableField(value = "code")
    protected String code;

    /**
     * 物料类型
     */
    @Schema(description = "物料类型")
    @TableField(value = "type")
    @LogTag(name = "物料类型", bean = "dictServiceImpl", method = "getNameById")
    protected Integer type;

    /**
     * 物料类型名称
     */
    @Schema(description = "物料类型名称")
    @TableField(value = "type_name")
    protected String typeName;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(value = "name")
    @LogTag(name = "物料名称")
    protected String name;

    /**
     * 物料英文名称
     */
    @Schema(description = "物料英文名称")
    @TableField(value = "name_english")
    protected String nameEnglish;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    @TableField(value = "standard")
    @LogTag(name = "物料规格")
    protected String standard;

    /**
     * 是否为双单位 0-false 1-true
     */
    @Schema(description = "是否为双单位 0-false 1-true")
    @TableField(value = "is_double_unit")
    @LogTag(name = "是否为双单位")
    protected Boolean isDoubleUnit;

    /**
     * 单位2
     */
    @Schema(description = "单位2")
    @TableField(value = "unit")
    @LogTag(name = "单位2")
    protected String unit;
    /**
     * 换算系数
     */
    @Schema(description = "换算系数")
    @TableField(value = "scale_factor")
    @LogTag(name = "换算系数")
    protected Double scaleFactor;
    /**
     * 单位
     */
    @Schema(description = "单位")
    @TableField(value = "comp")
    @LogTag(name = "单位")
    protected String comp;


    /**
     * 版本
     */
    @Schema(description = "版本")
    @TableField(value = "version")
    @LogTag(name = "版本")
    protected String version;

    /**
     * 分类（采购品-purchase  生产品-product）
     */
    @Schema(description = "分类（采购品-purchase  生产品-product）")
    @TableField(value = "sort")
    protected String sort;
    /**
     * 物料等级
     */
    @Schema(description = "物料等级")
    @TableField(value = "level")
    protected String level;


    /**
     * 分类名称
     */
    @Schema(description = "分类名称")
    @TableField(exist = false)
    @LogTag(name = "分类")
    protected String sortName;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    protected String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    protected String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date createTime;

    /**
     * 子物料
     */
    @Schema(description = "子物料")
    @TableField(exist = false)
    protected List<MaterialEntity> materialEntities;

    /**
     * 成品/半成品 关联的bom清单
     */
    @Schema(description = "成品/半成品 关联的bom清单")
    @TableField(exist = false)
    protected List<BomEntity> bomEntities;

    /**
     * 数量
     */
    @Schema(description = "数量")
    @TableField(exist = false)
    protected Double quantity;

    /**
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    @TableField(exist = false)
    protected String createByNickname;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    @LogTag(name = "状态")
    protected String stateName;
    /**
     * 实际数量
     */
    @Schema(description = "实际数量")
    @TableField(exist = false)
    protected Double actualQuantity;
    /**
     * 单价
     */
    @Schema(description = "单价")
    @TableField(exist = false)
    protected Double price;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    @TableField(exist = false)
    protected String relateNumber;

    /**
     * 物料备注
     */
    @Schema(description = "物料备注")
    @TableField(exist = false)
    protected String materialRemark;

    /**
     * 附件URL
     */
    @Schema(description = "附件URL")
    @TableField(value = "file_url")
    protected String fileUrl;

    /**
     * 是否按批量管理(1-是  0-否)
     */
    @Schema(description = "是否按批量管理(1-是  0-否)")
    @TableField(value = "is_batch_mag")
    protected Boolean isBatchMag;

    /**
     * 出库规则(1-顺序出库-入库日期（默认） 0-无)
     */
    @Schema(description = "出库规则(1-顺序出库-入库日期（默认） 0-无)")
    @TableField(value = "delivery_rules")
    protected Integer deliveryRules;
    /**
     * 计划开始生产时间
     */
    @Schema(description = "计划开始生产时间")
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    protected Date plannedDeliveryDate;

    /**
     * 实际交货日期
     */
    @Schema(description = "实际交货日期")
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    protected Date deliveryDate;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    @TableField(value = "approver")
    @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    protected String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    @TableField(exist = false)
    protected String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @TableField(value = "actual_approver")
    @LogTag(name = "审核人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    protected String actualApprover;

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
    protected String actualApproverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @TableField(value = "approval_status")
    @LogTag(name = "审批状态")
    protected Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    @TableField(exist = false)
    protected String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    @TableField(value = "approval_suggestion")
    @LogTag(name = "审批建议")
    protected String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date approvalTime;
    /**
     * 是否为辅料
     */
    @Schema(description = "是否为辅料")
    @TableField(value = "is_auxiliary_material")
    protected Boolean isAuxiliaryMaterial;

    /**
     * 扩展字段
     */
    @Schema(description = "扩展字段")
    @TableField(value = "extend")
    protected String extend;

    /**
     * 图号
     */
    @Schema(description = "图号")
    @TableField(value = "drawing_number")
    protected String drawingNumber;
    /**
     * 该物料单价
     */
    @Schema(description = "该物料单价")
    @TableField(value = "material_price")
    protected Double materialPrice;
    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    protected String remark;
    /**
     * 材质
     */
    @Schema(description = "材质")
    @TableField(value = "raw_material")
    protected String rawMaterial;
    /**
     * 有无bom
     */
    @Schema(description = "有无bom")
    @TableField(value = "have_bom")
    protected Boolean haveBom;
    /**
     * 有无工艺
     */
    @Schema(description = "有无工艺")
    @TableField(value = "have_craft")
    protected Boolean haveCraft;

    /**
     * 工艺状态：0-无，1-已关联工艺，2-已关联工艺模板
     */
    @Schema(description = "有无工艺：0-无，1-已关联工艺，2-已关联工艺模板")
    @TableField(value = "craft_status")
    protected Integer craftStatus;

    /**
     * 附件集合
     */
    @Schema(description = "附件集合")
    @TableField(exist = false)
    protected List<AppendixEntity> appendixEntities;

    /**
     * 是否生产流水码管理
     */
    @Schema(description = "是否生产流水码管理")
    @TableField(value = "is_support_code_manage")
    protected Boolean isSupportCodeManage;

    /**
     * 工序Id
     */
    @Schema(description = "工序Id")
    @TableField(exist = false)
    protected Integer craftId;

    /**
     * 合单状态(0-否 1-被合 2-合)
     */
    @Schema(description = "合单状态(0-否 1-被合 2-合)")
    @TableField(exist = false)
    protected Integer mergedState;

    /**
     * 物料 当前库存数量
     */
    @Schema(description = "物料 当前库存数量")
    @TableField(exist = false)
    protected Double stockQuantity;

    /**
     * 损耗率
     */
    @Schema(description = "损耗率")
    @TableField(value = "lose_rate")
    protected Double loseRate;

    /**
     * 物料总价
     */
    @Schema(description = "物料总价")
    @TableField(exist = false)
    protected Double totalPrice;

    /**
     * 最小生产批量
     */
    @Schema(description = "最小生产批量")
    @TableField(value = "minimum_production_lot")
    private Double minimumProductionLot;

    /**
     * 工厂型号
     */
    @Schema(description = "工厂型号")
    @TableField(exist = false)
    protected String factoryModel;

    /**
     * 实际数量
     */
    @Schema(description = "实际数量")
    @TableField(exist = false)
    protected Double actualAmount;
    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    @TableField(exist = false)
    protected Double planQuantity;


    /**
     * 质检方案
     */
    @Schema(description = "质检方案")
    @TableField(exist = false)
    protected QualityInspectionSchemeEntity qualityInspectionSchemeEntity;

    /**
     * 质检方案名称
     */
    @Schema(description = "质检方案名称")
    @TableField(exist = false)
    protected String qualityInspectionSchemeName;

    /**
     * 质检方案集合
     */
    @Schema(description = "质检方案集合")
    @TableField(exist = false)
    protected List<QualityInspectionSchemeEntity> qualityInspectionSchemeEntitys;

    /**
     * 特征参数
     */
    @Schema(description = "特征参数")
    @TableField(exist = false)
    private List<MaterialAuxiliaryAttrEntity> auxiliaryAttrEntities;

    /**
     * 物料sku字段
     */
    @Schema(description = "物料sku字段")
    @TableField(exist = false)
    private SkuEntity skuEntity;

    /**
     * bom编码
     */
    @Schema(description = "bom编码")
    @TableField(exist = false)
    private String bomNum;

    /**
     * bom版本
     */
    @Schema(description = "bom版本")
    @TableField(exist = false)
    private String bomVersion;

    /**
     * 特征参数唯一key
     */
    @Schema(description = "特征参数唯一key")
    private BomKeyDTO bomKeyDTO;

    /**
     * 扩展字段1
     */
    @TableField(value = "custom_field_one")
    @Schema(description = "扩展字段1")
    private Object customFieldOne;
    /**
     * 扩展字段2
     */
    @TableField(value = "custom_field_two")
    @Schema(description = "扩展字段2")
    private Object customFieldTwo;
    /**
     * 扩展字段3
     */
    @TableField(value = "custom_field_three")
    @Schema(description = "扩展字段3")
    private Object customFieldThree;
    /**
     * 扩展字段4
     */
    @TableField(value = "custom_field_four")
    @Schema(description = "扩展字段4")
    private Object customFieldFour;
    /**
     * 扩展字段5
     */
    @TableField(value = "custom_field_five")
    @Schema(description = "扩展字段5")
    private Object customFieldFive;
    /**
     * 扩展字段6
     */
    @TableField(value = "custom_field_six")
    @Schema(description = "扩展字段6")
    private Object customFieldSix;
    /**
     * 扩展字段7
     */
    @TableField(value = "custom_field_seven")
    @Schema(description = "扩展字段7")
    private Object customFieldSeven;
    /**
     * 扩展字段8
     */
    @TableField(value = "custom_field_eight")
    @Schema(description = "扩展字段8")
    private Object customFieldEight;
    /**
     * 扩展字段9
     */
    @TableField(value = "custom_field_nine")
    @Schema(description = "扩展字段9")
    private Object customFieldNine;
    /**
     * 扩展字段10
     */
    @TableField(value = "custom_field_ten")
    @Schema(description = "扩展字段10")
    private Object customFieldTen;
    /**
     * 扩展字段11
     */
    @TableField(value = "custom_field_eleven")
    @Schema(description = "扩展字段11")
    private Object customFieldEleven;

    /**
     * 物料属性清单
     */
    @Schema(description = "物料属性清单")
    @TableField(exist = false)
    private List<MaterialAttributeListEntity> materialAttributeListEntities;

    /**
     * 质量等级(多个按逗号分隔)
     */
    @Schema(description = "质量等级(多个按逗号分隔)")
    @TableField(value = "quality_level")
    private String qualityLevel;

    /**
     * 是否是工装品
     */
    @Schema(description = "是否是工装品")
    @TableField(exist = false)
    private Boolean isProcessAssembly;

    /**
     * 工装参数
     */
    @Schema(description = "工装参数")
    @TableField(exist = false)
    private MaterialProcessAssemblyEntity processAssemblyEntity;

}
