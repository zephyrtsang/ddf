package com.yelink.dfscommon.utils.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

/**
 * @author xiong
 * excel自定义String类型转换类
 */
public class AddOrDelStringConverter implements Converter<String> {
    private static final String PRODUCT_ON_FIRST = "produceOnFirst";
    private static final String STOCK_ON_FIRST = "stockOnFirst";
    private static final String PURCHASE = "purchase";
    private static final String PRODUCT = "product";

    @Override
    public Class supportJavaTypeKey() {
        return null;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return null;
    }


    @Override
    public WriteCellData<String> convertToExcelData(String value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        if (PRODUCT_ON_FIRST.equals(value)) {
            return new WriteCellData<>("优先生产");
        } else if (STOCK_ON_FIRST.equals(value)) {
            return new WriteCellData<>("优先库存");
        } else if (PURCHASE.equals(value)){
            return new WriteCellData<>("采购品");
        } else if (PRODUCT.equals(value)) {
            return new WriteCellData<>("生产品");
        }
        return new WriteCellData<>("");
    }
}

