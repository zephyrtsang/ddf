package com.yelink.dfs.entity.product.dto;

import com.asyncexcel.core.annotation.DynamicExcelProperty;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.product.BomStateEnum;
import com.yelink.dfs.constant.product.MaterialSortEnum;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrEntity;
import com.yelink.dfscommon.entity.dfs.MaterialProcessAssemblyEntity;
import com.yelink.dfscommon.enums.MaterialCraftStatusEnum;
import com.yelink.dfscommon.utils.converter.AddOrDelBooleanConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.stream.Collectors;

/**
 * @author zhuang
 * @description 物料关联的数据对象
 * @Date 2021/4/23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialExcelDTO {

    /**
     * 物料编码
     */
    @DynamicExcelProperty
    private String code;

    /**
     * 物料名称
     */
    @DynamicExcelProperty
    private String name;

    /**
     * 物料类型名称
     */
    @DynamicExcelProperty
    private String typeName;

    /**
     * 物料规格
     */
    @DynamicExcelProperty
    private String standard;

    /**
     * 单位
     */
    @DynamicExcelProperty
    private String comp;

    /**
     * 分类（采购品-purchase  生产品-product）
     */
    @DynamicExcelProperty(fieldCode = "sortName")
    private String sort;

    /**
     * 版本
     */
    @DynamicExcelProperty
    private String version;

    /**
     * 是否为双单位 0-false 1-true
     */
    @DynamicExcelProperty(defaultValue = "是否为双单位", converter = AddOrDelBooleanConverter.class)
    private Boolean isDoubleUnit;
    /**
     * 是否为辅料 0-false 1-true
     */
    @DynamicExcelProperty(converter = AddOrDelBooleanConverter.class)
    private Boolean isAuxiliaryMaterial;

    /**
     * 换算系数
     */
    @DynamicExcelProperty(defaultValue = "换算系数")
    private Double scaleFactor;

    /**
     * 计量系数分子
     */
    @DynamicExcelProperty
    private Double unitNumerator;

    /**
     * 计量系数分母
     */
    @DynamicExcelProperty
    private Double unitDenominator;

    /**
     * 计量单位
     */
    @DynamicExcelProperty(defaultValue = "计量单位")
    private String unit;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）
     */
    @DynamicExcelProperty(fieldCode = "stateName")
    private String state;

    /**
     * 物料等级（A\B\C）
     */
    @DynamicExcelProperty
    private String level;

    /**
     * 损耗率
     */
    @DynamicExcelProperty
    private Double loseRate;

    /**
     * 特征参数
     */
    @DynamicExcelProperty
    private String skuName;

    /**
     * 有无bom
     */
    @DynamicExcelProperty
    protected String haveBom;
    /**
     * 有无工艺
     */
    @DynamicExcelProperty(fieldCode = "craftStatus")
    protected String craftStatus;

    //protected String haveCraft;

    /**
     * 是否按批次管理(1-是  0-否)
     */
    @DynamicExcelProperty(converter = AddOrDelBooleanConverter.class)
    private Boolean isBatchMag;

    /**
     * 是否生产流水码管理
     */
    //@DynamicExcelProperty(converter = AddOrDelBooleanConverter.class)
    //private Boolean isSupportCodeManage;

    /**
     * 创建人
     */
    @DynamicExcelProperty(fieldCode = "createByNickname")
    private String createByName;

    /**
     * 创建时间
     */
    @DynamicExcelProperty
    private Date createTime;

    /**
     * 修改时间
     */
    @DynamicExcelProperty
    private Date updateTime;

    /**
     * 备注
     */
    @DynamicExcelProperty
    private String remark;

    /**
     * 图号
     */
    @DynamicExcelProperty
    private String drawingNumber;

    /**
     * 该物料单价
     */
    @DynamicExcelProperty
    private Double materialPrice;

    /**
     * 材质
     */
    @DynamicExcelProperty
    private String rawMaterial;

    /**
     * 物料英文名称
     */
    @DynamicExcelProperty
    private String nameEnglish;

    /**
     * 最小生产批量
     */
    @DynamicExcelProperty
    private Double minimumProductionLot;

    /**
     * 工厂型号
     */
    @DynamicExcelProperty
    private String factoryModel;

    /**
     * 扩展字段1
     */
    @DynamicExcelProperty(fieldCode = "customFieldOne", moduleCode = "materialExtendField")
    private String customFieldOneName;
    /**
     * 扩展字段2
     */
    @DynamicExcelProperty(fieldCode = "customFieldTwo", moduleCode = "materialExtendField")
    private String customFieldTwoName;
    /**
     * 扩展字段3
     */
    @DynamicExcelProperty(fieldCode = "customFieldThree", moduleCode = "materialExtendField")
    private String customFieldThreeName;
    /**
     * 扩展字段4
     */
    @DynamicExcelProperty(fieldCode = "customFieldFour", moduleCode = "materialExtendField")
    private String customFieldFourName;
    /**
     * 扩展字段5
     */
    @DynamicExcelProperty(fieldCode = "customFieldFive", moduleCode = "materialExtendField")
    private String customFieldFiveName;
    /**
     * 扩展字段6
     */
    @DynamicExcelProperty(fieldCode = "customFieldSix", moduleCode = "materialExtendField")
    private String customFieldSixName;
    /**
     * 扩展字段7
     */
    @DynamicExcelProperty(fieldCode = "customFieldSeven", moduleCode = "materialExtendField")
    private String customFieldSevenName;
    /**
     * 扩展字段8
     */
    @DynamicExcelProperty(fieldCode = "customFieldEight", moduleCode = "materialExtendField")
    private String customFieldEightName;
    /**
     * 扩展字段9
     */
    @DynamicExcelProperty(fieldCode = "customFieldNine", moduleCode = "materialExtendField")
    private String customFieldNineName;
    /**
     * 扩展字段10
     */
    @DynamicExcelProperty(fieldCode = "customFieldTen", moduleCode = "materialExtendField")
    private String customFieldTenName;
    /**
     * 扩展字段11
     */
    @DynamicExcelProperty(fieldCode = "customFieldEleven", moduleCode = "materialExtendField")
    private String customFieldElevenName;

    /**
     * 理论寿命
     */
    @DynamicExcelProperty(defaultValue = "理论寿命")
    private Double theoryLife;

    /**
     * 寿命单位
     */
    @DynamicExcelProperty(defaultValue = "寿命单位")
    private String lifeUnit;

    /**
     * 寿命通知上限
     */
    @DynamicExcelProperty(defaultValue = "寿命通知上限")
    private Double lifeNoticeUp;

    /**
     * 是否启用序列号管理(1-是  0-否)
     */
    @DynamicExcelProperty(converter = AddOrDelBooleanConverter.class)
    private Boolean isSupportSerial;

    public static MaterialExcelDTO convertDTO(MaterialEntity entity) {
        String materialAuxiliaryAttr = null;
        if (!CollectionUtils.isEmpty(entity.getAuxiliaryAttrEntities())) {
            materialAuxiliaryAttr = entity.getAuxiliaryAttrEntities().stream().map(MaterialAuxiliaryAttrEntity::getAuxiliaryAttrName).collect(Collectors.joining(Constant.SEP));
        }
        MaterialExcelDTO build = MaterialExcelDTO.builder()
                .code(entity.getCode())
                .name(entity.getName())
                .typeName(entity.getTypeName())
                .standard(entity.getStandard())
                .comp(entity.getComp())
                .sort(MaterialSortEnum.getNameByCode(entity.getSort()))
                .version(entity.getVersion())
                .isDoubleUnit(entity.getIsDoubleUnit())
                .isAuxiliaryMaterial(entity.getIsAuxiliaryMaterial())
                .state(BomStateEnum.getNameByCode(entity.getState()))
                .level(entity.getLevel())
                .loseRate(entity.getLoseRate())
                .skuName(materialAuxiliaryAttr)
                .haveBom(entity.getHaveBom() ? "有" : "无")
                //.haveCraft(MaterialCraftStatusEnum.getNameByCode(entity.getCraftStatus()))
                .craftStatus(MaterialCraftStatusEnum.getNameByCode(entity.getCraftStatus()))
                .isBatchMag(entity.getIsBatchMag())
                //.isSupportCodeManage(entity.getIsSupportCodeManage())
                .isSupportSerial(entity.getIsSupportSerial())
                .createByName(entity.getCreateByNickname())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .remark(entity.getRemark())
                .drawingNumber(entity.getDrawingNumber())
                .materialPrice(entity.getMaterialPrice())
                .rawMaterial(entity.getRawMaterial())
                .nameEnglish(entity.getNameEnglish())
                .minimumProductionLot(entity.getMinimumProductionLot())
                .factoryModel(entity.getFactoryModel())
                .customFieldOneName(entity.getCustomFieldOne() == null ? "" : entity.getCustomFieldOne())
                .customFieldTwoName(entity.getCustomFieldTwo() == null ? "" : entity.getCustomFieldTwo())
                .customFieldThreeName(entity.getCustomFieldThree() == null ? "" : entity.getCustomFieldThree())
                .customFieldFourName(entity.getCustomFieldFour() == null ? "" : entity.getCustomFieldFour())
                .customFieldFiveName(entity.getCustomFieldFive() == null ? "" : entity.getCustomFieldFive())
                .customFieldSixName(entity.getCustomFieldSix() == null ? "" : entity.getCustomFieldSix())
                .customFieldSevenName(entity.getCustomFieldSeven() == null ? "" : entity.getCustomFieldSeven())
                .customFieldEightName(entity.getCustomFieldEight() == null ? "" : entity.getCustomFieldEight())
                .customFieldNineName(entity.getCustomFieldNine() == null ? "" : entity.getCustomFieldNine())
                .customFieldTenName(entity.getCustomFieldTen() == null ? "" : entity.getCustomFieldTen())
                .customFieldElevenName(entity.getCustomFieldEleven() == null ? "" : entity.getCustomFieldEleven())
                .build();
        if (entity.getIsDoubleUnit()) {
            build.setScaleFactor(entity.getScaleFactor());
            build.setUnitNumerator(entity.getUnitNumerator());
            build.setUnitDenominator(entity.getUnitDenominator());
            build.setUnit(entity.getUnit());
        }
        MaterialProcessAssemblyEntity processAssemblyEntity = entity.getProcessAssemblyEntity();
        if (processAssemblyEntity != null) {
            build.setTheoryLife(processAssemblyEntity.getTheoryLife());
            build.setLifeUnit(processAssemblyEntity.getLifeUnit());
            build.setLifeNoticeUp(processAssemblyEntity.getLifeNoticeUp());
        }
        return build;
    }
}
