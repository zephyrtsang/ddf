package com.yelink.dfscommon.utils.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

/**
 * @author xiong
 * excel自定义Boolean类型转换类
 */
public class AddOrDelBooleanConverter implements Converter<Boolean> {

    @Override
    public Class supportJavaTypeKey() {
        return null;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return null;
    }


    @Override
    public WriteCellData<String> convertToExcelData(Boolean aBoolean, ExcelContentProperty excelContentProperty, GlobalConfiguration globalConfiguration) {
        String result;
        if(aBoolean != null) {
            result = aBoolean? "是": "否";
        }else {
            result = "";
        }
        return  new WriteCellData<>(result);
    }
}

