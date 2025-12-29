package com.yelink.dfs.entity.order.dto;

import com.asyncexcel.core.annotation.DynamicExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfs.entity.stock.DeliveryApplicationMaterialEntity;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.dfs.order.DeliveryApplicationStateEnum;
import com.yelink.dfscommon.entity.wms.StockInventoryDetailEntity;
import com.yelink.dfscommon.utils.converter.AddOrDelBooleanConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 销售出货导出
 *
 * @author lx
 * @Date 2025/9/12
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryApplicationExportDTO {


    /**
     *
     * 销售出货单号
     */
    @DynamicExcelProperty
    private String applicationNum;

    /**
     * 状态
     * {@link DeliveryApplicationStateEnum}
     */
    @DynamicExcelProperty
    private String stateName;

    /**
     * 业务类型
     */
    @DynamicExcelProperty
    private String businessTypeName;

    /**
     * 单据类型
     */
    @DynamicExcelProperty
    private String orderTypeName;

    /**
     * 订单编号(销售订单)
     */
    @DynamicExcelProperty
    private String saleOrderNumber;

    /**
     * 客户名称
     */
    @DynamicExcelProperty
    private String customerName;

    /**
     * 客户物料编码
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String customerMaterialCode;

    /**
     * 客户物料名称
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String customerMaterialName;

    /**
     * 物料所在仓库（多个使用‘,’拼接）
     */
    @DynamicExcelProperty(fieldCode = "relateWarehouses")
    private String warehouseName;


    /**
     * 计划出货时间
     */
    @DynamicExcelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planDeliveryTime;

    /**
     * 客户编码
     */
    /*@DynamicExcelProperty(defaultValue = "客户编码")
    private String customerCode;*/


    /**
     * 备注
     */
    /*@DynamicExcelProperty(defaultValue = "备注")
    private String remark;*/

    /**
     * 创建人
     */
    @DynamicExcelProperty
    private String createByName;

    /**
     * 更新人
     */
    /*@DynamicExcelProperty(defaultValue = "更新人")
    private String updateByName;*/

    /**
     * 创建时间
     */
    @DynamicExcelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    /*@DynamicExcelProperty(defaultValue = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;*/


    /**
     * 销售订单名称
     */
    /*@DynamicExcelProperty
    private String saleOrderName;*/

    /**
     * 审核人名字
     */
    /*@DynamicExcelProperty
    private String approverName;*/

    /**
     * 实际审批人签名地址
     */
    /*@DynamicExcelProperty
    private String actualApproverSignatureUrl;*/

    /**
     * 实际审批人名字
     */
//    @DynamicExcelProperty
//    private String actualApproverName;
//
//    /**
//     * 审批状态名称
//     */
//    @DynamicExcelProperty
//    private String approvalStatusName;
//
//    /**
//     * 审批建议
//     */
//    @DynamicExcelProperty
//    private String approvalSuggestion;
//
//    /**
//     * 审批时间
//     */
//    @DynamicExcelProperty
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
//    private Date approvalTime;

    /**
     *
     * 出货数量
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Double materialNum;

    /**
     * 申请人名称
     */
//    @DynamicExcelProperty
//    private String applicantName;
//
//    /**
//     * 仓库编码
//     */
//    @DynamicExcelProperty
//    private String warehouseCode;
//
//    /**
//     * 使用到的编码规则id
//     *
//     * @param
//     * @return
//     */
//    @DynamicExcelProperty
//    private Integer numberRuleId;
//
//
//    /**
//     * 物料数量（单据下物料数量之和）
//     */
//    @DynamicExcelProperty
//    private Double sumSalesQuantity;
//
//    /**
//     * 物料数量（单据下物料数量之和）
//     */
//    @DynamicExcelProperty
//    private Double sumAmount;
//
//    /**
//     * 关联物料行中最早的要货日期
//     */
//    @DynamicExcelProperty
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
//    private Date earliestRequireGoodsDate;
//
//    /**
//     * 是否提交审批，默认否
//     */
//    @DynamicExcelProperty(converter = AddOrDelBooleanConverter.class)
//    private Boolean isSubmitApprove;
//
//    /**
//     * 外部审批编号
//     */
//    @DynamicExcelProperty
//    private String outerApproveNumber;

    /**
     * 物料编码
     */
    @UnitColumn
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD, fieldCode = "code")
    private String materialCode;

    /**
     * 是否赠品
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD, converter = AddOrDelBooleanConverter.class)
    private Boolean isGift;

    /**
     * 销售数量
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    @UnitFormatColumn
    private Double salesQuantity;

    /**
     * 物料规格
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String standard;

    /**
     * 物料名称
     */
    @DynamicExcelProperty(fieldCode = "name", moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String materialName;

    /**
     * 分类名称
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String sortName;

    /**
     * 物料类型名称
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String typeName;

    /**
     * 物料状态（1-创建 2-启用 3-停用 4-废弃）
     */
    @DynamicExcelProperty(fieldCode = "state", moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String materialStateName;

    /**
     * 物料单位
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String comp;

    /**
     * 物料等级
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String level;

    /**
     * 物料版本
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String version;

    /**
     * 物料是否按批次管理(1-是  0-否)
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, converter = AddOrDelBooleanConverter.class)
    private Boolean isBatchMag;

    /**
     * 物料是否按流水码管理
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, converter = AddOrDelBooleanConverter.class)
    private Boolean isSupportCodeManage;

    /**
     * 物料是否辅料
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, converter = AddOrDelBooleanConverter.class)
    private Boolean isAuxiliaryMaterial;

    /**
     * 物料是否为双单位 0-false 1-true
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, converter = AddOrDelBooleanConverter.class)
    private Boolean isDoubleUnit = false;

    /**
     * 物料编制人
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String editorName;

    /**
     * 物料创建人
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String createByNickname;

    /**
     * 物料创建时间
     */
    @DynamicExcelProperty(fieldCode = "createTime", moduleCode = Constants.MATERIAL_BASE_FIELD)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date materialCreateTime;

    /**
     * 物料更新人
     */
    @DynamicExcelProperty(fieldCode = "updateByName", moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String materialUpdateByName;

    /**
     * 物料更新时间
     */
    @DynamicExcelProperty(fieldCode = "updateTime", moduleCode = Constants.MATERIAL_BASE_FIELD)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date materialUpdateTime;

    /**
     * 物料计量单位
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String unit;

    /**
     * 物料质量等级(多个按逗号分隔)
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String qualityLevel;

    /**
     * 物料计量系数分子
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private Double unitNumerator;

    /**
     * 物料计量系数分母
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private Double unitDenominator;

    /**
     * 物料规格
     */
    @DynamicExcelProperty(fieldCode = "standard", moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String materialStandard;

    /**
     * 物料备注
     */
    @DynamicExcelProperty(fieldCode = "remark", moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String materialRemark;

    /**
     * 图号
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String drawingNumber;

    /**
     * 物料单价
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private Double materialPrice;

    /**
     * 损耗率
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private Double loseRate;

    /**
     * 材质
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String rawMaterial;

    /**
     * 物料英文名称
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String nameEnglish;

    /**
     * 最小生产批量
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private Double minimumProductionLot;

    /**
     * 工厂型号
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String factoryModel;

    /**
     * 销售出货单单扩展字段1
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String deliveryApplicationExtendFieldOne;

    /**
     * 销售出货单单扩展字段2
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String deliveryApplicationExtendFieldTwo;

    /**
     * 销售出货单单扩展字段3
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String deliveryApplicationExtendFieldThree;

    /**
     * 销售出货单单扩展字段4
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String deliveryApplicationExtendFieldFour;

    /**
     * 销售出货单单扩展字段5
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String deliveryApplicationExtendFieldFive;

    /**
     * 销售出货单单扩展字段6
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String deliveryApplicationExtendFieldSix;

    /**
     * 销售出货单单扩展字段7
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String deliveryApplicationExtendFieldSeven;

    /**
     * 销售出货单单扩展字段8
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String deliveryApplicationExtendFieldEight;

    /**
     * 销售出货单单扩展字段9
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String deliveryApplicationExtendFieldNine;

    /**
     * 销售出货单单扩展字段10
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String deliveryApplicationExtendFieldTen;


    /**
     * 销售出货单物料扩展字段1
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String deliveryApplicationMaterialExtendFieldOne;

    /**
     * 销售出货单物料扩展字段2
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String deliveryApplicationMaterialExtendFieldTwo;

    /**
     * 销售出货单物料扩展字段3
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String deliveryApplicationMaterialExtendFieldThree;

    /**
     * 销售出货单物料扩展字段4
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String deliveryApplicationMaterialExtendFieldFour;

    /**
     * 销售出货单物料扩展字段5
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String deliveryApplicationMaterialExtendFieldFive;

    /**
     * 销售出货单物料扩展字段6
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String deliveryApplicationMaterialExtendFieldSix;

    /**
     * 销售出货单物料扩展字段7
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String deliveryApplicationMaterialExtendFieldSeven;

    /**
     * 销售出货单物料扩展字段8
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String deliveryApplicationMaterialExtendFieldEight;

    /**
     * 销售出货单物料扩展字段9
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String deliveryApplicationMaterialExtendFieldNine;

    /**
     * 销售出货单物料扩展字段10
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String deliveryApplicationMaterialExtendFieldTen;


    /**
     * 扩展字段1
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldOne;

    /**
     * 扩展字段2
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldTwo;

    /**
     * 扩展字段3
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldThree;

    /**
     * 扩展字段4
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldFour;

    /**
     * 扩展字段5
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldFive;

    /**
     * 扩展字段6
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldSix;

    /**
     * 扩展字段7
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldSeven;

    /**
     * 扩展字段8
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldEight;

    /**
     * 扩展字段9
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldNine;

    /**
     * 扩展字段10
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldTen;

    /**
     * 扩展字段11
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldEleven;


    public static List<DeliveryApplicationExportDTO> convertData(List<DeliveryApplicationEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<DeliveryApplicationExportDTO> deliveryApplicationExportDTOS = new ArrayList<>();
        records.forEach(deliveryApplicationEntity -> {
            DeliveryApplicationMaterialEntity deliveryApplicationMaterial = Objects.isNull(deliveryApplicationEntity.getDeliveryApplicationMaterialEntity()) ? new DeliveryApplicationMaterialEntity() : deliveryApplicationEntity.getDeliveryApplicationMaterialEntity();
            MaterialEntity materialEntity = Objects.isNull(deliveryApplicationEntity.getMaterialFields()) ? new MaterialEntity() : deliveryApplicationEntity.getMaterialFields();
            //仓库
            List<StockInventoryDetailEntity> stockInventoryDetailEntities = deliveryApplicationEntity.getStockInventoryDetailEntities();
            String warehouseName = "";
            if (!CollectionUtils.isEmpty(stockInventoryDetailEntities)) {
                warehouseName = stockInventoryDetailEntities.stream().map(StockInventoryDetailEntity::getWarehouseName).distinct().collect(Collectors.joining(","));
            }
            DeliveryApplicationExportDTO build = DeliveryApplicationExportDTO.builder()
                    .saleOrderNumber(deliveryApplicationEntity.getSaleOrderNumber())
                    .applicationNum(deliveryApplicationEntity.getApplicationNum())
                    .stateName(deliveryApplicationEntity.getStateName())
                    .warehouseName(warehouseName)
                    .planDeliveryTime(deliveryApplicationEntity.getPlanDeliveryTime())
                    .customerName(deliveryApplicationEntity.getCustomerName())
                    .createByName(deliveryApplicationEntity.getCreateByName())
                    .createTime(deliveryApplicationEntity.getCreateTime())
                    .orderTypeName(deliveryApplicationEntity.getOrderTypeName())
                    .businessTypeName(deliveryApplicationEntity.getBusinessTypeName())
                    .materialCode(deliveryApplicationMaterial.getMaterialCode())
                    .isGift(deliveryApplicationMaterial.getIsGift())
                    .materialNum(deliveryApplicationMaterial.getAmount())
                    .salesQuantity(deliveryApplicationMaterial.getSalesQuantity())
                    .standard(materialEntity.getStandard())
                    .customerMaterialCode(deliveryApplicationMaterial.getCustomerMaterialCode())
                    .customerMaterialName(deliveryApplicationMaterial.getCustomerMaterialName())
                    .materialName(materialEntity.getName())
                    .sortName(materialEntity.getSortName())
                    .typeName(materialEntity.getTypeName())
                    .materialStateName(materialEntity.getStateName())
                    .comp(materialEntity.getComp())
                    .level(materialEntity.getLevel())
                    .version(materialEntity.getVersion())
                    .isBatchMag(materialEntity.getIsBatchMag())
                    .isSupportCodeManage(materialEntity.getIsSupportCodeManage())
                    .isAuxiliaryMaterial(materialEntity.getIsAuxiliaryMaterial())
                    .isDoubleUnit(materialEntity.getIsDoubleUnit())
                    .editorName(materialEntity.getEditorName())
                    .createByNickname(materialEntity.getCreateByNickname())
                    .materialCreateTime(materialEntity.getCreateTime())
                    .materialUpdateByName(materialEntity.getUpdateByName())
                    .materialUpdateTime(materialEntity.getUpdateTime())
                    .unit(materialEntity.getUnit())
                    .qualityLevel(materialEntity.getQualityLevel())
                    .unitNumerator(materialEntity.getUnitNumerator())
                    .unitDenominator(materialEntity.getUnitDenominator())
                    .standard(materialEntity.getStandard())
                    .materialRemark(materialEntity.getRemark())
                    .drawingNumber(materialEntity.getDrawingNumber())
                    .materialPrice(materialEntity.getMaterialPrice())
                    .loseRate(materialEntity.getLoseRate())
                    .rawMaterial(materialEntity.getRawMaterial())
                    .nameEnglish(materialEntity.getNameEnglish())
                    .minimumProductionLot(materialEntity.getMinimumProductionLot())
                    .factoryModel(materialEntity.getFactoryModel())
                    .deliveryApplicationExtendFieldOne(deliveryApplicationEntity.getDeliveryApplicationExtendFieldOne())
                    .deliveryApplicationExtendFieldTwo(deliveryApplicationEntity.getDeliveryApplicationExtendFieldTwo())
                    .deliveryApplicationExtendFieldThree(deliveryApplicationEntity.getDeliveryApplicationExtendFieldThree())
                    .deliveryApplicationExtendFieldFour(deliveryApplicationEntity.getDeliveryApplicationExtendFieldFour())
                    .deliveryApplicationExtendFieldFive(deliveryApplicationEntity.getDeliveryApplicationExtendFieldFive())
                    .deliveryApplicationExtendFieldSix(deliveryApplicationEntity.getDeliveryApplicationExtendFieldSix())
                    .deliveryApplicationExtendFieldSeven(deliveryApplicationEntity.getDeliveryApplicationExtendFieldSeven())
                    .deliveryApplicationExtendFieldEight(deliveryApplicationEntity.getDeliveryApplicationExtendFieldEight())
                    .deliveryApplicationExtendFieldNine(deliveryApplicationEntity.getDeliveryApplicationExtendFieldNine())
                    .deliveryApplicationExtendFieldTen(deliveryApplicationEntity.getDeliveryApplicationExtendFieldTen())
                    .deliveryApplicationMaterialExtendFieldOne(deliveryApplicationMaterial.getDeliveryApplicationMaterialExtendFieldOne())
                    .deliveryApplicationMaterialExtendFieldTwo(deliveryApplicationMaterial.getDeliveryApplicationMaterialExtendFieldTwo())
                    .deliveryApplicationMaterialExtendFieldThree(deliveryApplicationMaterial.getDeliveryApplicationMaterialExtendFieldThree())
                    .deliveryApplicationMaterialExtendFieldFour(deliveryApplicationMaterial.getDeliveryApplicationMaterialExtendFieldFour())
                    .deliveryApplicationMaterialExtendFieldFive(deliveryApplicationMaterial.getDeliveryApplicationMaterialExtendFieldFive())
                    .deliveryApplicationMaterialExtendFieldSix(deliveryApplicationMaterial.getDeliveryApplicationMaterialExtendFieldSix())
                    .deliveryApplicationMaterialExtendFieldSeven(deliveryApplicationMaterial.getDeliveryApplicationMaterialExtendFieldSeven())
                    .deliveryApplicationMaterialExtendFieldEight(deliveryApplicationMaterial.getDeliveryApplicationMaterialExtendFieldEight())
                    .deliveryApplicationMaterialExtendFieldNine(deliveryApplicationMaterial.getDeliveryApplicationMaterialExtendFieldNine())
                    .deliveryApplicationMaterialExtendFieldTen(deliveryApplicationMaterial.getDeliveryApplicationMaterialExtendFieldTen())
                    .customFieldOne(materialEntity.getCustomFieldOne())
                    .customFieldTwo(materialEntity.getCustomFieldTwo())
                    .customFieldThree(materialEntity.getCustomFieldThree())
                    .customFieldFour(materialEntity.getCustomFieldFour())
                    .customFieldFive(materialEntity.getCustomFieldFive())
                    .customFieldSix(materialEntity.getCustomFieldSix())
                    .customFieldSeven(materialEntity.getCustomFieldSeven())
                    .customFieldEight(materialEntity.getCustomFieldEight())
                    .customFieldNine(materialEntity.getCustomFieldNine())
                    .customFieldTen(materialEntity.getCustomFieldTen())
                    .customFieldEleven(materialEntity.getCustomFieldEleven())
                    .build();
            deliveryApplicationExportDTOS.add(build);
        });
        return deliveryApplicationExportDTOS;
    }

}
