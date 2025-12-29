package com.yelink.dfs.entity.product.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ReplaceSchemeEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.Optional;

/**
 * 替代方案导出
 * @author idea
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ReplaceSchemeExcelVO {


    @ExcelProperty(value = "替代方案编码", order = 1)
    private String schemeCode;

    @ExcelProperty(value = "替代方案名称", order = 1)
    private String schemeName;

    @ExcelProperty(value = "替代策略", order = 1)
    private String replaceStrategyName;

    @ExcelProperty(value = "主物料-编码", order = 1)
    private String mainMaterialCode;

    @ExcelProperty(value = "主物料-名称", order = 1)
    private String mainMaterialName;

    @ExcelProperty(value = "主物料-分类", order = 1)
    private String mainMaterialSortName;

    @ExcelProperty(value = "主物料-特征参数", order = 1)
    private String mainMaterialSkuName;

    @ExcelProperty(value = "主物料-备注", order = 1)
    private String mainMaterialRemark;

    @ExcelProperty(value = "主物料-用量分子", order = 1)
    private Double mainMaterialUnitNumerator;

    @ExcelProperty(value = "主物料-用量分母", order = 1)
    private Double mainMaterialUnitDenominator;


    public static ReplaceSchemeExcelVO covert(ReplaceSchemeEntity entity) {
        MaterialEntity material = entity.getMaterialFields();
        ReplaceSchemeExcelVO r = ReplaceSchemeExcelVO.builder()
                .schemeCode(entity.getSchemeCode())
                .schemeName(entity.getSchemeName())
                .replaceStrategyName(entity.getReplaceStrategyName())
                .mainMaterialCode(entity.getMainMaterialCode())
                .build();
        if(material != null) {
            r.setMainMaterialName(material.getName());
            r.setMainMaterialSortName(material.getSortName());
            r.setMainMaterialRemark(material.getRemark());
            r.setMainMaterialUnitNumerator(material.getUnitNumerator());
            r.setMainMaterialUnitDenominator(material.getUnitDenominator());
            r.setMainMaterialSkuName(Optional.ofNullable(material.getSkuEntity()).map(SkuEntity::getSkuName).orElse(null));
        }
        return r;
    }
}
