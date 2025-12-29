package com.yelink.dfs.entity.order.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.asyncexcel.core.annotation.DynamicExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.statement.dto.MaterialTypeConfigFieldExportDTO;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.dto.dfs.BomVO;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;

/**
 * @author zhuangweiqin
 * @Date 2021-12-20 20:01
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderMaterialListExportDTO extends MaterialTypeConfigFieldExportDTO {
    /**
     * 生产工单用料清单编号
     */
    @DynamicExcelProperty
    private String materialListCode;

    @DynamicExcelProperty(fieldCode = "state")
    private String stateName;

    /**
     * 单据类型
     */
    @DynamicExcelProperty(fieldCode = "orderType")
    private String orderTypeName;

    /**
     * 业务类型
     */
    @DynamicExcelProperty(fieldCode = "businessType")
    private String businessTypeName;


    @DynamicExcelProperty(fieldCode = "relateType")
    private String relateTypeName;
    /**
     * 关联单据编号
     */
    @DynamicExcelProperty
    private String relateNumber;
    /**
     * 关联单据物料编码
     */
    @DynamicExcelProperty
    @UnitColumn
    private String relateMaterialCode;
    /**
     * 关联单据数量
     */
    @DynamicExcelProperty
    private Double relateQuantity;

    /**
     * 创建人名字
     */
    @DynamicExcelProperty
    private String createName;
    /**
     * 创建时间
     */
    @DynamicExcelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 备注
     */
    @DynamicExcelProperty
    private String remark;

    /**
     * 物料编码
     */
    @DynamicExcelProperty(fieldCode = "code", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String materialCode;
    @DynamicExcelProperty(fieldCode = "name", moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String materialName;
    @DynamicExcelProperty(fieldCode = "standard", moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String standard;
    /**
     * 计划数量
     */
    @ExcelIgnore
    private BigDecimal planQuantity;
    @DynamicExcelProperty(fieldCode = "planQuantity", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    @UnitFormatColumn
    private String planQuantityStr;
    /**
     * 实际数量
     */
    @ExcelIgnore
    private BigDecimal actualQuantity;
    @DynamicExcelProperty(fieldCode = "actualQuantity", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    @UnitFormatColumn
    private String actualQuantityStr;
    /**
     * bom分子
     */
    @DynamicExcelProperty(fieldCode = "bomNumerator", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private BigDecimal bomNumerator;
    /**
     * bom分母
     */
    @DynamicExcelProperty(fieldCode = "bomDenominator", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private BigDecimal bomDenominator;

    /**
     * 参考数量
     */
    @ExcelIgnore
    private BigDecimal referenceQuantity;
    @DynamicExcelProperty(fieldCode = "referenceQuantity", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    @UnitFormatColumn
    private String referenceQuantityStr;

    /**
     * 累计补料出库数
     */
    @ExcelIgnore
    private BigDecimal totalMaterialIssued;
    @DynamicExcelProperty(fieldCode = "totalMaterialIssued", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    @UnitFormatColumn
    private String totalMaterialIssuedStr;

    /**
     * 退料数量
     */
    @ExcelIgnore
    private BigDecimal returnQuantity;
    @DynamicExcelProperty(fieldCode = "returnQuantity", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    @UnitFormatColumn
    private String returnQuantityStr;

    /**
     * 子项类型名称(1001-标准件  1002-替代件)
     */
    @DynamicExcelProperty(fieldCode = "subTypeName", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String subTypeName;

    /**
     * 替代数量
     */
    @ExcelIgnore
    private BigDecimal replaceQuantity;
    @DynamicExcelProperty(fieldCode = "replaceQuantity", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    @UnitFormatColumn
    private String replaceQuantityStr;

//    /**
//     * 主物料编号
//     */
//    @DynamicExcelProperty(fieldCode = "code", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
//    private String mainMaterialCode;

    /**
     * 业务主体编码
     */
    @DynamicExcelProperty(defaultValue = "业务主体编码")
    private String businessUnitCode;
    /**
     * 业务主体名称
     */
    @DynamicExcelProperty(defaultValue = "业务主体名称")
    private String businessUnitName;

    /**
     * bom编码
     */
    @DynamicExcelProperty(defaultValue = "bom编码")
    private String bomNum;

    /**
     * bom版本号
     */
    @DynamicExcelProperty(defaultValue = "bom版本号")
    private String bomVersion;

    /**
     * 生产工单用料清单扩展字段1
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String materialListExtendFieldOne;
    /**
     * 生产工单用料清单扩展字段2
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String materialListExtendFieldTwo;
    /**
     * 生产工单用料清单扩展字段3
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String materialListExtendFieldThree;
    /**
     * 生产工单用料清单扩展字段4
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String materialListExtendFieldFour;
    /**
     * 生产工单用料清单扩展字段5
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String materialListExtendFieldFive;

    /**
     * 生产工单用料清单扩展字段6
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String materialListExtendFieldSix;
    /**
     * 生产工单用料清单扩展字段7
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String materialListExtendFieldSeven;
    /**
     * 生产工单用料清单扩展字段8
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String materialListExtendFieldEight;
    /**
     * 生产工单用料清单扩展字段9
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String materialListExtendFieldNine;
    /**
     * 生产工单用料清单扩展字段10
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String materialListExtendFieldTen;

    /**
     * 生产工单用料清单物料扩展字段1
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String materialListMaterialExtendFieldOne;
    /**
     * 生产工单用料清单物料扩展字段2
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String materialListMaterialExtendFieldTwo;
    /**
     * 生产工单用料清单物料扩展字段3
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String materialListMaterialExtendFieldThree;
    /**
     * 生产工单用料清单物料扩展字段4
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String materialListMaterialExtendFieldFour;
    /**
     * 生产工单用料清单物料扩展字段5
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String materialListMaterialExtendFieldFive;

    /**
     * 生产工单用料清单物料扩展字段6
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String materialListMaterialExtendFieldSix;
    /**
     * 生产工单用料清单物料扩展字段7
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String materialListMaterialExtendFieldSeven;
    /**
     * 生产工单用料清单物料扩展字段8
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String materialListMaterialExtendFieldEight;
    /**
     * 生产工单用料清单物料扩展字段9
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String materialListMaterialExtendFieldNine;
    /**
     * 生产工单用料清单物料扩展字段10
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String materialListMaterialExtendFieldTen;

    public static List<WorkOrderMaterialListExportDTO> convertToExportDTO(List<WorkOrderMaterialListEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        List<WorkOrderMaterialListExportDTO> exports = new ArrayList<>();

        for (WorkOrderMaterialListEntity record : list) {
            WorkOrderMaterialListMaterialEntity lineMaterial = record.getRelatedMaterial() != null ? record.getRelatedMaterial() : new WorkOrderMaterialListMaterialEntity();
            MaterialEntity materialEntity = lineMaterial.getMaterialFields() != null ? lineMaterial.getMaterialFields() : new MaterialEntity();
            BomVO bomVO = record.getBomVO();
            WorkOrderMaterialListExportDTO build = WorkOrderMaterialListExportDTO.builder()
                    .materialListCode(record.getMaterialListCode())
                    .stateName(record.getStateName())
                    .orderTypeName(record.getOrderTypeName())
                    .businessTypeName(record.getBusinessTypeName())
                    .relateTypeName(record.getRelateTypeName())
                    .relateNumber(record.getRelateNumber())
                    .relateMaterialCode(record.getRelateMaterialCode())
                    .relateQuantity(record.getRelateQuantity())
                    .createName(record.getCreateName())
                    .createTime(record.getCreateTime())
                    .bomNum(Objects.isNull(bomVO) ? null : bomVO.getBomNum())
                    .bomVersion(Objects.isNull(bomVO) ? null : bomVO.getVersion())
                    .remark(record.getRemark())
                    .materialCode(lineMaterial.getMaterialCode())
                    .materialName(materialEntity.getName())
                    .standard(materialEntity.getStandard())
                    .planQuantity(lineMaterial.getPlanQuantity())
                    .actualQuantity(lineMaterial.getActualQuantity())
                    .bomNumerator(lineMaterial.getBomNumerator())
                    .bomDenominator(lineMaterial.getBomDenominator())
                    .referenceQuantity(lineMaterial.getReferenceQuantity())
                    .totalMaterialIssued(lineMaterial.getTotalMaterialIssued())
                    .returnQuantity(lineMaterial.getReturnQuantity())
                    .subTypeName(lineMaterial.getSubTypeName())
                    .replaceQuantity(lineMaterial.getReplaceQuantity())
//                    .mainMaterialCode(lineMaterial.getMainMaterialCode())
                    .businessUnitCode(lineMaterial.getBusinessUnitCode())
                    .businessUnitName(lineMaterial.getBusinessUnitName())
                    .materialListExtendFieldOne(record.getMaterialListExtendFieldOne())
                    .materialListExtendFieldTwo(record.getMaterialListExtendFieldTwo())
                    .materialListExtendFieldThree(record.getMaterialListExtendFieldThree())
                    .materialListExtendFieldFour(record.getMaterialListExtendFieldFour())
                    .materialListExtendFieldFive(record.getMaterialListExtendFieldFive())
                    .materialListExtendFieldSix(record.getMaterialListExtendFieldSix())
                    .materialListExtendFieldSeven(record.getMaterialListExtendFieldSeven())
                    .materialListExtendFieldEight(record.getMaterialListExtendFieldEight())
                    .materialListExtendFieldNine(record.getMaterialListExtendFieldNine())
                    .materialListExtendFieldTen(record.getMaterialListExtendFieldTen())
                    .materialListMaterialExtendFieldOne(lineMaterial.getMaterialListMaterialExtendFieldOne())
                    .materialListMaterialExtendFieldTwo(lineMaterial.getMaterialListMaterialExtendFieldTwo())
                    .materialListMaterialExtendFieldThree(lineMaterial.getMaterialListMaterialExtendFieldThree())
                    .materialListMaterialExtendFieldFour(lineMaterial.getMaterialListMaterialExtendFieldFour())
                    .materialListMaterialExtendFieldFive(lineMaterial.getMaterialListMaterialExtendFieldFive())
                    .materialListMaterialExtendFieldSix(lineMaterial.getMaterialListMaterialExtendFieldSix())
                    .materialListMaterialExtendFieldSeven(lineMaterial.getMaterialListMaterialExtendFieldSeven())
                    .materialListMaterialExtendFieldEight(lineMaterial.getMaterialListMaterialExtendFieldEight())
                    .materialListMaterialExtendFieldNine(lineMaterial.getMaterialListMaterialExtendFieldNine())
                    .materialListMaterialExtendFieldTen(lineMaterial.getMaterialListMaterialExtendFieldTen())
                    .build();
            MaterialTypeConfigFieldExportDTO.setMaterialFieldVale(build, JacksonUtil.convertObject(materialEntity, com.yelink.dfscommon.entity.dfs.MaterialEntity.class));
            exports.add(build);
        }
        return exports;
    }

    public void buildUnitColumn() {
        planQuantityStr = Optional.ofNullable(planQuantity).map(Objects::toString).orElse(null);
        actualQuantityStr =  Optional.ofNullable(actualQuantity).map(Objects::toString).orElse(null);
        referenceQuantityStr = Optional.ofNullable(referenceQuantity).map(Objects::toString).orElse(null);
        totalMaterialIssuedStr = Optional.ofNullable(totalMaterialIssued).map(Objects::toString).orElse(null);
        returnQuantityStr =  Optional.ofNullable(returnQuantity).map(Objects::toString).orElse(null);
        replaceQuantityStr =  Optional.ofNullable(replaceQuantity).map(Objects::toString).orElse(null);
    }

}
