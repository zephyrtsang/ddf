package com.yelink.dfscommon.utils.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.yelink.dfscommon.utils.MathUtil;

import java.util.Objects;

/**
 * 百分率 装换
 * @author sunwu
 * @Date 2023/4/27 21:35
 */
public class DoubleToPercentConverter implements Converter<Double> {

    @Override
    public WriteCellData<String> convertToExcelData(Double percentDouble, ExcelContentProperty excelContentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        if (Objects.isNull(percentDouble)) {
            return new WriteCellData<>("");
        } else {
            return new WriteCellData<>(MathUtil.mulToKeepTwoDecimalPlaces(percentDouble, 100) + "%");
        }
    }

}
