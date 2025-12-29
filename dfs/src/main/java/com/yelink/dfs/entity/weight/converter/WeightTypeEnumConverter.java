package com.yelink.dfs.entity.weight.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.yelink.dfs.controller.weight.constant.WeightTypeEnum;

/**
 * @author sunwu
 * @Date 2022/7/25 16:56
 */
public class WeightTypeEnumConverter implements Converter<WeightTypeEnum> {

    @Override
    public Class supportJavaTypeKey() {
        return null;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return null;
    }

    @Override
    public WriteCellData<String> convertToExcelData(WeightTypeEnum value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        WriteCellData<String> cellData = new WriteCellData<>();
        if (WeightTypeEnum.FEEDING_TYPE == value) {
            cellData.setData(WeightTypeEnum.FEEDING_TYPE.getName());
        } else if (WeightTypeEnum.BLANKING_TYPE == value) {
            cellData.setData(WeightTypeEnum.FEEDING_TYPE.getName());
        } else if (WeightTypeEnum.WASTE_TYPE == value) {
            cellData.setData(WeightTypeEnum.WASTE_TYPE.getName());
        }
        return cellData;
    }

}
