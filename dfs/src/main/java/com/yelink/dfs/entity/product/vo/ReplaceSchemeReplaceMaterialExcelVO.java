package com.yelink.dfs.entity.product.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.entity.product.ReplaceSchemeEntity;
import com.yelink.dfs.entity.product.ReplaceSchemeMaterialEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.Optional;

/**
 * 替代方案替代料导出
 * @author idea
 */
@Data
@ToString
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ReplaceSchemeReplaceMaterialExcelVO extends ReplaceSchemeExcelVO {
    
    
    @ExcelProperty(value = "替代物料-编码")
    private String replaceMaterialCode;

    @ExcelProperty(value = "替代物料-名称")
    private String replaceMaterialName;

    @ExcelProperty(value = "替代物料-分类")
    private String replaceMaterialSortName;

    @ExcelProperty(value = "替代物料-备注")
    private String replaceMaterialRemark;
    
    @ExcelProperty(value = "替代物料-特征参数")
    private String replaceMaterialSkuName;

    @ExcelProperty(value = "替代物料-用量分子")
    private Double replaceMaterialUnitNumerator;

    @ExcelProperty(value = "替代物料-用量分母")
    private Double replaceMaterialUnitDenominator;

    public static ReplaceSchemeReplaceMaterialExcelVO covert(ReplaceSchemeEntity entity) {
        ReplaceSchemeReplaceMaterialExcelVO r = JacksonUtil.convertObject(ReplaceSchemeExcelVO.covert(entity), ReplaceSchemeReplaceMaterialExcelVO.class);
        // 替代物料
        Optional.ofNullable(entity.getSchemeMaterialEntity()).map(ReplaceSchemeMaterialEntity::getMaterialFields).ifPresent(material -> {
            r.setReplaceMaterialCode(material.getCode());
            r.setReplaceMaterialName(material.getName());
            r.setReplaceMaterialSortName(material.getSortName());
            r.setReplaceMaterialRemark(material.getRemark());
            r.setReplaceMaterialUnitNumerator(material.getUnitNumerator());
            r.setReplaceMaterialUnitDenominator(material.getUnitDenominator());
            r.setReplaceMaterialSkuName(Optional.ofNullable(material.getSkuEntity()).map(SkuEntity::getSkuName).orElse(null));
        });
        return r;
    }
}
