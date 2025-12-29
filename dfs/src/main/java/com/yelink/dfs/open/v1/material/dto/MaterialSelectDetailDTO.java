package com.yelink.dfs.open.v1.material.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.entity.qms.QualityInspectionSchemeEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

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
public class MaterialSelectDetailDTO {

    protected static final long serialVersionUID = 1L;

    /**
     * 物料ID,也用于订单物料行ID
     */
    @Schema(description = "物料ID")
    protected Integer id;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）")
    protected Integer state;

    /**
     * 物料编码（根据生成规则生成或输入）
     */
    @Schema(description = "物料编码（根据生成规则生成或输入）")
    protected String code;

    /**
     * 物料类型
     */
    @Schema(description = "物料类型")
    protected Integer type;

    /**
     * 物料类型名称
     */
    @Schema(description = "物料类型名称")
    protected String typeName;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    protected String name;

    /**
     * 物料英文名称
     */
    @Schema(description = "物料英文名称")
    protected String nameEnglish;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    protected String standard;

    /**
     * 是否为双单位 0-false 1-true
     */
    @Schema(description = "是否为双单位 0-false 1-true")
    protected Boolean isDoubleUnit;

    /**
     * 换算系数
     */
    @Schema(description = "换算系数，该字段dfs3.12版本已废弃，请使用计量系数分子、计量系数分母，此字段算法为计量系数分子/计量系数分母")
    protected Double scaleFactor;

    /**
     * 计量系数分子
     */
    @Schema(description = "计量系数分子")
    private Double unitNumerator;

    /**
     * 计量系数分母
     */
    @Schema(description = "计量系数分母")
    private Double unitDenominator;
    /**
     * 单位
     */
    @Schema(hidden = true)
    protected String comp;

    public void setComp(String comp) {
        if (StringUtils.isNotBlank(comp)) {
            this.comp = comp;
            this.unitOne = comp;
        }
    }

    /**
     * 单位
     */
    @Schema(description = "单位(该单位需要在dfs中创建,支持模糊查询)")
    private String unitOne;


    /**
     * 单位
     */
    @Schema(hidden = true)
    protected String unit;

    public void setUnit(String unit) {
        if (StringUtils.isNotBlank(unit)) {
            this.unit = unit;
            this.unitTwo = unit;
        }
    }


    /**
     * 单位2
     */
    @Schema(description = "单位2,支持模糊查询")
    private String unitTwo;


    /**
     * 版本
     */
    @Schema(description = "版本")
    protected String version;

    /**
     * 分类（采购品-purchase  生产品-product）
     */
    @Schema(description = "分类（采购品-purchase  生产品-product）")
    protected String sort;

    /**
     * 物料等级
     */
    @Schema(description = "物料等级")
    protected String level;

    /**
     * 分类名称
     */
    @Schema(description = "分类名称")
    protected String sortName;


    //public String getSortName() {
    //    return MaterialSortEnum.getNameByCode(this.sort);
    //}

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    protected String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    protected String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date createTime;

    /**
     * 子物料
     */
    @Schema(description = "子物料")
    protected List<MaterialSelectDetailDTO> materialEntities;
//
//    /**
//     * 成品/半成品 关联的bom清单
//     */
//    @Schema(description = "成品/半成品 关联的bom清单")
//    protected List<BomEntity> bomEntities;

    /**
     * 数量
     */
    @Schema(description = "数量")
    protected Double quantity;

    /**
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    protected String createByNickname;

    /**
     * 修改人姓名
     */
    @Schema(description = "修改人姓名")
    protected String updateByName;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    protected String stateName;
    /**
     * 实际数量
     */
    @Schema(description = "实际数量")
    protected Double actualQuantity;
    /**
     * 单价
     */
    @Schema(description = "单价")
    protected Double price;
//    /**
//     * 物料需要停用/废弃时，关联的数据
//     */
//    @Schema(description = "物料需要停用/废弃时，关联的数据")
//    List<MaterialRelateDataDTO> materialRelateDataDTOS;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    protected String relateNumber;

    /**
     * 物料备注
     */
    @Schema(description = "物料备注")
    protected String materialRemark;

    /**
     * 附件URL
     */
    protected String fileUrl;

    /**
     * 是否按批次管理(1-是  0-否)
     */
    @Schema(description = "是否按批次管理(1-是  0-否)")
    protected Boolean isBatchMag;

    /**
     * 出库规则(1-顺序出库-入库日期（默认） 0-无)
     */
    @Schema(description = "出库规则(1-顺序出库-入库日期（默认） 0-无)")
    protected Integer deliveryRules;
    /**
     * 计划开始生产时间
     */
    @Schema(description = "计划开始生产时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    protected Date plannedDeliveryDate;

    /**
     * 实际交货日期
     */
    @Schema(description = "实际交货日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    protected Date deliveryDate;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    protected String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    protected String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    protected String actualApprover;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    protected String actualApproverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    protected Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    protected String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    protected String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date approvalTime;
    /**
     * 是否为辅料
     */
    @Schema(description = "是否为辅料")
    protected Boolean isAuxiliaryMaterial;

    /**
     * 扩展字段
     */
    @Schema(description = "扩展字段")
    protected String extend;

    /**
     * 图号
     */
    @Schema(description = "图号")
    protected String drawingNumber;
    /**
     * 该物料单价
     */
    @Schema(description = "该物料单价")
    protected Double materialPrice;
    /**
     * 备注
     */
    @Schema(description = "备注")
    protected String remark;
    /**
     * 材质
     */
    @Schema(description = "材质")
    protected String rawMaterial;
    /**
     * 有无bom
     */
    @Schema(description = "有无bom")
    protected Boolean haveBom;
    /**
     * 有无工艺
     */
    @Schema(description = "有无工艺(废弃),新版请用craftStatus")
    @Deprecated
    protected Boolean haveCraft;

    /**
     * 有无工艺：0-无，1-已关联工艺，2-已关联工艺模板
     */
    @Schema(description = "有无工艺：0-无，1-已关联工艺，2-已关联工艺模板")
    protected Integer craftStatus;
//
//    /**
//     * 质检方案
//     */
//    @Schema(description = "质检方案")
//    protected QualityInspectionSchemeEntity qualityInspectionSchemeEntity;
//    /**
//     * 质检方案名称
//     */
//    @Schema(description = "质检方案名称")
//    protected String qualityInspectionSchemeName;

    /**
     * 质检方案集合（详情需要用到，api需提供）
     */
    @Schema(description = "质检方案集合")
    @TableField(exist = false)
    protected List<QualityInspectionSchemeEntity> qualityInspectionSchemeEntities;

    /**
     * 附件集合
     */
    @Schema(description = "附件集合")
    protected List<AppendixEntity> appendixEntities;

    /**
     * 是否生产流水码管理
     */
    @Schema(description = "是否生产流水码管理")
    protected Boolean isSupportCodeManage;

    /**
     * 工序Id
     */
    @Schema(description = "工序Id")
    protected Integer craftId;

    /**
     * 合单状态(0-否 1-被合 2-合)
     */
    @Schema(description = "合单状态(0-否 1-被合 2-合)")
    protected Integer mergedState;

    /**
     * 物料 当前库存数量
     */
    @Schema(description = "物料 当前库存数量")
    protected Double stockQuantity;

    /**
     * 损耗率
     */
    @Schema(description = "损耗率")
    protected Double loseRate;

    /**
     * 物料总价
     */
    @Schema(description = "物料总价")
    protected Double totalPrice;

    /**
     * 最小生产批量
     */
    @Schema(description = "最小生产批量")
    private Double minimumProductionLot;

    /**
     * 工厂型号
     */
    @Schema(description = "工厂型号")
    protected String factoryModel;

    /**
     * 物料扩展字段 友娟说前端不好处理扩展字段
     */
    @Schema(description = "物料扩展字段")
    private MaterialSelectDetailDTO materialFields;

    /**
     * 编制人
     */
    @Schema(description = "编制人")
    private String editor;

    /**
     * 编制人中文名
     */
    @Schema(description = "编制人")
    private String editorName;

    /**
     * 特征参数
     */
    @Schema(description = "特征参数")
    private List<MaterialAuxiliaryAttrEntity> auxiliaryAttrEntities;

    /**
     * 物料sku字段
     */
    @Schema(description = "物料sku字段")
    private SkuEntity skuEntity;

    /**
     * bom编码
     */
    @Schema(description = "bom编码")
    private String bomNum;

    /**
     * bom版本
     */
    @Schema(description = "bom版本")
    private String bomVersion;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    private Object customFieldOne;
    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    private Object customFieldTwo;
    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    private Object customFieldThree;
    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    private Object customFieldFour;
    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    private Object customFieldFive;
    /**
     * 扩展字段6
     */
    @Schema(description = "扩展字段6")
    private Object customFieldSix;
    /**
     * 扩展字段7
     */
    @Schema(description = "扩展字段7")
    private Object customFieldSeven;
    /**
     * 扩展字段8
     */
    @Schema(description = "扩展字段8")
    private Object customFieldEight;
    /**
     * 扩展字段9
     */
    @Schema(description = "扩展字段9")
    private Object customFieldNine;
    /**
     * 扩展字段10
     */
    @Schema(description = "扩展字段10")
    private Object customFieldTen;
    /**
     * 扩展字段11
     */
    @Schema(description = "扩展字段11")
    private Object customFieldEleven;

    /**
     * 质量等级(多个按逗号分隔)
     */
    @Schema(description = "质量等级(多个按逗号分隔)")
    private String qualityLevel;

    /**
     * 是否启用保质期
     */
    @Schema(description = "是否启用保质期")
    private Boolean isEnableShelfLife;

    /**
     * 保质期
     */
    @Schema(description = "保质期")
    private Double shelfLifeTime;

    /**
     * 保质期单位
     */
    @Schema(description = "保质期单位")
    private String shelfLifeUnit;

    /**
     * 储藏条件
     */
    @Schema(description = "储藏条件")
    private String storageConditions;

    /**
     * 是否启用序列号管理
     */
    @Schema(description = "是否启用序列号管理")
    private Boolean isSupportSerial;

    /**
     * 转换类型（auto-自动换算  manual-手动填写）
     */
    @Schema(description = "转换类型（auto-自动换算  manual-手动填写）")
    private String conversionType;
}
