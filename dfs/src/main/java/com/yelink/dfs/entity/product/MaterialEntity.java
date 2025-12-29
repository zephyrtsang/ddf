package com.yelink.dfs.entity.product;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.product.MaterialSortEnum;
import com.yelink.dfs.entity.pack.PackageSchemeEntity;
import com.yelink.dfs.entity.supplier.dto.SupplierMaterialByMaterialDTO;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.ConversionTypeEnum;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.common.validate.FieldValueValidate;
import com.yelink.dfscommon.constant.MaterialStateEnum;
import com.yelink.dfscommon.dto.dfs.CustomerMaterialByMaterialDTO;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeListEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrEntity;
import com.yelink.dfscommon.entity.dfs.MaterialProcessAssemblyEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.entity.dfs.material.MaterialInspectMethodEntity;
import com.yelink.dfscommon.entity.dfs.material.MaterialInspectTriggerConditionEntity;
import com.yelink.dfscommon.entity.qms.QualityInspectionSchemeEntity;
import com.yelink.oplog.formatter.DateFormatter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
// @LogTag(bean = "materialServiceImpl", method = "selectByMaterialCode", param = "code")
@TableName("dfs_material")
public class MaterialEntity extends Model<MaterialEntity> {

    protected static final long serialVersionUID = 1L;

    /**
     * 物料ID,也用于订单物料行ID
     */
    @Schema(description = "物料ID")
    @TableId(value = "id", type = IdType.AUTO)
    protected Integer id;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）")
    @TableField(value = "state")
    @OpLogField(name = "状态", enumClass = MaterialStateEnum.class)
    protected Integer state;

    /**
     * 物料编码（根据生成规则生成或输入）
     */
    @Schema(description = "物料编码（根据生成规则生成或输入）")
    @TableField(value = "code")
    @OpLogField(name = "物料编码", isKey = true)
    protected String code;

    /**
     * 物料类型
     */
    @Schema(description = "物料类型")
    @TableField(value = "type")
    // @LogTag(name = "物料类型", bean = "dictServiceImpl", method = "getNameById")
    protected Integer type;

    /**
     * 物料类型名称
     */
    @Schema(description = "物料类型名称")
    @TableField(value = "type_name")
    @OpLogField(name = "物料类型")
    protected String typeName;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(value = "name")
    // @LogTag(name = "物料名称")
    @OpLogField(name = "物料名称")
    protected String name;

    /**
     * 物料英文名称
     */
    @Schema(description = "物料英文名称")
    @TableField(value = "name_english")
    @OpLogField(name = "物料英文名称")
    protected String nameEnglish;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    @TableField(value = "standard")
    // @LogTag(name = "物料规格")
    @OpLogField(name = "物料规格")
    protected String standard;

    /**
     * 是否为双单位 0-false 1-true
     */
    @Schema(description = "是否为双单位 0-false 1-true")
    @TableField(value = "is_double_unit")
    // @LogTag(name = "是否为双单位")
    @OpLogField(name = "是否为双单位")
    protected Boolean isDoubleUnit = false;

    /**
     * 单位2
     */
    @Schema(description = "单位2")
    @TableField(value = "unit")
    // @LogTag(name = "单位2")
    @OpLogField(name = "单位2")
    protected String unit;
    /**
     * 换算系数
     */
    @Schema(description = "换算系数，该字段dfs3.12版本已废弃，请使用计量系数分子、计量系数分母，此字段算法为计量系数分子/计量系数分母")
    @TableField(value = "scale_factor")
    // @LogTag(name = "换算系数")
    @OpLogField(name = "换算系数")
    @Deprecated
    protected Double scaleFactor;

    /**
     * 计量系数分子
     */
    @Schema(description = "计量系数分子")
    @TableField(value = "unit_numerator")
    @OpLogField(name = "计量系数分子")
    private Double unitNumerator = 1.0;

    /**
     * 计量系数分母
     */
    @Schema(description = "计量系数分母")
    @TableField(value = "unit_denominator")
    @OpLogField(name = "计量系数分母")
    private Double unitDenominator = 1.0;
    /**
     * 单位
     */
    @Schema(description = "单位")
    @TableField(value = "comp")
    // @LogTag(name = "单位")
    @OpLogField(name = "单位")
    protected String comp;

    /**
     * 版本
     */
    @Schema(description = "版本")
    @TableField(value = "version")
    // @LogTag(name = "版本")
    @OpLogField(name = "版本")
    protected String version;

    /**
     * 分类（采购品-purchase  生产品-product）
     */
    @Schema(description = "分类（采购品-purchase  生产品-product）")
    @TableField(value = "sort")
    @OpLogField(name = "分类", enumClass = MaterialSortEnum.class)
    protected String sort;

    /**
     * 物料等级
     */
    @Schema(description = "物料等级")
    @TableField(value = "level")
    @OpLogField(name = "物料等级")
    protected String level;

    /**
     * 分类名称
     */
    @Schema(description = "分类名称")
    @TableField(exist = false)
    // @LogTag(name = "分类")
    protected String sortName;

    public String getSortName() {
        return Optional.ofNullable(sortName).orElse(MaterialSortEnum.getNameByCode(this.sort));
    }

    public String getStateName() {
        return MaterialStateEnum.getNameByCode(this.state);
    }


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
     * 成品/半成品 关联的bom清单
     */
    @Schema(description = "成品/半成品 关联的bom清单")
    @TableField(exist = false)
    protected List<BomEntity> bomEntities;

    /**
     * 成品/半成品 关联的原料
     */
    @Schema(description = "成品/半成品 关联的原料")
    @TableField(exist = false)
    // @LogTag(name = "物料信息")
//    @UnitFormatContainer
    @Valid
    private List<BomRawMaterialEntity> bomRawMaterialEntities;


    /**
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    @TableField(exist = false)
    protected String createByNickname;

    /**
     * 修改人姓名
     */
    @Schema(description = "修改人姓名")
    @TableField(exist = false)
    protected String updateByName;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    // @LogTag(name = "状态")
    protected String stateName;

    /**
     * 附件URL
     */
    @TableField(value = "file_url")
    protected String fileUrl;

    /**
     * 是否按批次管理(1-是  0-否)
     */
    @Schema(description = "是否按批次管理(1-是  0-否)")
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
    @Schema(description = "审批人")
    @TableField(value = "approver")
    // @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "审批人")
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
    // @LogTag(name = "审核人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "实际审批人")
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
    // @LogTag(name = "审批状态")
    @OpLogField(name = "审批状态", enumClass = ApprovalStatusEnum.class)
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
    // @LogTag(name = "审批建议")
    @OpLogField(name = "审批建议")
    protected String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @OpLogField(name = "审批时间", formatter = DateFormatter.class)
    protected Date approvalTime;
    /**
     * 是否为辅料
     */
    @Schema(description = "是否为辅料")
    @TableField(value = "is_auxiliary_material")
    @OpLogField(name = "是否为辅料")
    protected Boolean isAuxiliaryMaterial;

    /**
     * 扩展字段
     */
    @Schema(description = "扩展字段")
    @TableField(value = "extend")
    @OpLogField(name = "扩展字段")
    protected String extend;

    /**
     * 图号
     */
    @Schema(description = "图号")
    @TableField(value = "drawing_number")
    @OpLogField(name = "图号")
    protected String drawingNumber;
    /**
     * 该物料单价
     */
    @Schema(description = "该物料单价")
    @TableField(value = "material_price")
    @OpLogField(name = "物料单价")
    protected Double materialPrice;
    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    protected String remark;
    /**
     * 材质
     */
    @Schema(description = "材质")
    @TableField(value = "raw_material")
    @OpLogField(name = "材质")
    protected String rawMaterial;
    /**
     * 有无bom
     */
    @Schema(description = "有无bom")
    @TableField(value = "have_bom")
    protected Boolean haveBom;
    /**
     * 有无工艺：0-无，1-已关联工艺，2-已关联工艺模板
     */
    @Schema(description = "有无工艺：0-无，1-已关联工艺，2-已关联工艺模板")
    @TableField(value = "have_craft")
    @Deprecated
    protected Boolean haveCraft;

    /**
     * 工艺状态：0-无，1-已关联工艺，2-已关联工艺模板
     */
    @Schema(description = "有无工艺：0-无，1-已关联工艺，2-已关联工艺模板")
    @TableField(value = "craft_status")
    protected Integer craftStatus;

    /**
     * 检验方式控制配置
     */
    @Schema(description = "检验方式控制配置")
    @TableField(exist = false)
    protected Map<String, List<MaterialInspectMethodEntity>> inspectMethodMap;

    /**
     * 检验触发条件配置
     */
    @Schema(description = "检验触发条件配置")
    @TableField(exist = false)
    protected Map<String, List<MaterialInspectTriggerConditionEntity>> inspectTriggerConditionMap;

    /**
     * 质检方案（新增编辑时需要用到）
     */
    @Schema(description = "质检方案")
    @TableField(exist = false)
    protected QualityInspectionSchemeEntity qualityInspectionSchemeEntity;

    /**
     * 质检方案集合（详情需要用到，api需提供）
     */
    @Schema(description = "质检方案集合")
    @TableField(exist = false)
    protected List<QualityInspectionSchemeEntity> qualityInspectionSchemeEntities;

    /**
     * 质检方案集合（详情需要用到）
     */
    @Schema(description = "质检方案集合(详情)")
    @TableField(exist = false)
    protected Map<String, List<QualityInspectionSchemeEntity>> qualityInspectionSchemeMap;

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
    @OpLogField(name = "损耗率")
    protected Double loseRate;

    /**
     * 最小生产批量
     */
    @Schema(description = "最小生产批量")
    @TableField(value = "minimum_production_lot")
    @OpLogField(name = "最小生产批量")
    private Double minimumProductionLot;

    /**
     * 工厂型号
     */
    @Schema(description = "工厂型号")
    @TableField(value = "factory_model")
    @OpLogField(name = "工厂型号")
    protected String factoryModel;


    /**
     * 编制人
     */
    @Schema(description = "编制人")
    @TableField(value = "editor")
    @OpLogField(name = "编制人账号")
    private String editor;

    /**
     * 编制人中文名
     */
    @Schema(description = "编制人")
    @TableField(value = "editor_name")
    @OpLogField(name = "编制人姓名")
    private String editorName;

    /**
     * 物料扩展字段 由于前端工作量无法估量，暂时取消注释
     */
    @Schema(description = "物料扩展字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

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
     * 采购收货小程序
     * 供应商物料编码
     */
    @Schema(description = "供应商物料编码")
    @TableField(exist = false)
    private String supplierMaterialCode;

    /**
     * 扩展字段1
     */
    @TableField(value = "custom_field_one")
    @OpLogField(name = "扩展字段1")
    private String customFieldOne;
    /**
     * 扩展字段2
     */
    @TableField(value = "custom_field_two")
    @OpLogField(name = "扩展字段2")
    private String customFieldTwo;
    /**
     * 扩展字段3
     */
    @TableField(value = "custom_field_three")
    @OpLogField(name = "扩展字段3")
    private String customFieldThree;
    /**
     * 扩展字段4
     */
    @TableField(value = "custom_field_four")
    @OpLogField(name = "扩展字段4")
    private String customFieldFour;
    /**
     * 扩展字段5
     */
    @TableField(value = "custom_field_five")
    @OpLogField(name = "扩展字段5")
    private String customFieldFive;
    /**
     * 扩展字段6
     */
    @TableField(value = "custom_field_six")
    @OpLogField(name = "扩展字段6")
    private String customFieldSix;
    /**
     * 扩展字段7
     */
    @TableField(value = "custom_field_seven")
    @OpLogField(name = "扩展字段7")
    private String customFieldSeven;
    /**
     * 扩展字段8
     */
    @TableField(value = "custom_field_eight")
    @OpLogField(name = "扩展字段8")
    private String customFieldEight;
    /**
     * 扩展字段9
     */
    @TableField(value = "custom_field_nine")
    @OpLogField(name = "扩展字段9")
    private String customFieldNine;
    /**
     * 扩展字段10
     */
    @TableField(value = "custom_field_ten")
    @OpLogField(name = "扩展字段10")
    private String customFieldTen;
    /**
     * 扩展字段11
     */
    @TableField(value = "custom_field_eleven")
    @OpLogField(name = "扩展字段11")
    private String customFieldEleven;

    /**
     * 扩展字段1
     */
    @TableField(exist = false)
    private String customFieldOneName;
    /**
     * 扩展字段2
     */
    @TableField(exist = false)
    private String customFieldTwoName;
    /**
     * 扩展字段3
     */
    @TableField(exist = false)
    private String customFieldThreeName;
    /**
     * 扩展字段4
     */
    @TableField(exist = false)
    private String customFieldFourName;
    /**
     * 扩展字段5
     */
    @TableField(exist = false)
    private String customFieldFiveName;
    /**
     * 扩展字段6
     */
    @TableField(exist = false)
    private String customFieldSixName;
    /**
     * 扩展字段7
     */
    @TableField(exist = false)
    private String customFieldSevenName;
    /**
     * 扩展字段8
     */
    @TableField(exist = false)
    private String customFieldEightName;
    /**
     * 扩展字段9
     */
    @TableField(exist = false)
    private String customFieldNineName;
    /**
     * 扩展字段10
     */
    @TableField(exist = false)
    private String customFieldTenName;
    /**
     * 扩展字段11
     */
    @TableField(exist = false)
    private String customFieldElevenName;

    /**
     * 包装方案编码
     */
    @TableField(value = "package_scheme_code")
    private String packageSchemeCode;

    /**
     * 是否已打印
     */
    @Schema(description = "是否已打印")
    @TableField(value = "is_print")
    private Boolean isPrint;

    /**
     * 包装方案
     */
    @TableField(exist = false)
    private List<PackageSchemeEntity> packageSchemeEntities;

    /**
     * 是否是批次码
     */
    @Schema(description = "是否是批次码")
    @TableField(exist = false)
    private Boolean isBarCode;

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
    @OpLogField(name = "质量等级")
    @FieldValueValidate
    private String qualityLevel;

    /**
     * 二维码信息
     */
    @Schema(description = "二维码信息")
    @TableField(exist = false)
    private String qrCode;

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

    /**
     * 是否启用保质期
     */
    @Schema(description = "是否启用保质期")
    @TableField(value = "is_enable_shelf_life")
    @OpLogField(name = "是否启用保质期")
    private Boolean isEnableShelfLife;

    /**
     * 保质期
     */
    @Schema(description = "保质期")
    @TableField(value = "shelf_life_time")
    @OpLogField(name = "保质期")
    private Double shelfLifeTime;

    /**
     * 保质期单位
     */
    @Schema(description = "保质期单位")
    @TableField(value = "shelf_life_unit")
    @OpLogField(name = "保质期单位")
    private String shelfLifeUnit;

    /**
     * 储藏条件
     */
    @Schema(description = "储藏条件")
    @TableField(value = "storage_conditions")
    @OpLogField(name = "储藏条件")
    private String storageConditions;

    @Schema(description = "是否上传附件")
    @TableField(exist = false)
    private Boolean uploadFile;

    /**
     * 客户物料列表
     */
    @TableField(exist = false)
    private List<CustomerMaterialByMaterialDTO.CustomerMaterialDTO> customerMaterials;

    /**
     * 供应商物料列表
     */
    @TableField(exist = false)
    private List<SupplierMaterialByMaterialDTO.SupplierMaterialDTO> supplierMaterials;

//    /**
//     * 前端传递的编码规则对象
//     */
//    @TableField(exist = false)
//    @ExcelIgnore
//    private GenerateRuleDetailDTO generateRuleDetailDTO;

    /**
     * 使用到的编码规则id
     *
     * @param
     * @return
     */
    @TableField(exist = false)
    @ExcelIgnore
    private Integer numberRuleId;

    @Schema(description = "生效时间")
    @TableField(value = " release_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date releaseTime;

    /**
     * 是否启用序列号管理(1-是  0-否)
     */
    @Schema(description = "是否启用序列号管理(1-是  0-否)")
    @TableField(value = "is_support_serial")
    @OpLogField(name = "是否启用序列号管理")
    protected Boolean isSupportSerial;

    /**
     * 转换类型（auto-自动换算  manual-手动填写）
     */
    @Schema(description = "转换类型（auto-自动换算  manual-手动填写）")
    @TableField(value = "conversion_type")
    @OpLogField(name = "换算类型", enumClass = ConversionTypeEnum.class)
    private String conversionType;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
