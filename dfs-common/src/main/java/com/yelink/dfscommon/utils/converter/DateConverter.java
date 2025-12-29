package com.yelink.dfscommon.utils.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.utils.DateUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Objects;

/**
 * 导入数据装换成Date类型
 *      支持：yyyy/MM/dd、yyyy/MM/dd HH:mm:ss、yyyy-MM-dd、yyyy-MM-dd HH:mm:ss、yyyy.MM.dd、yyyy.MM.dd HH:mm:ss
 *      自定义日期
 *
 * @author sunwu
 * @Date 2023/4/27 21:35
 */
public class DateConverter implements Converter<Date> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return Date.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public Date convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        // 支持：yyyy/MM/dd、yyyy/MM/dd HH:mm:ss、yyyy-MM-dd、yyyy-MM-dd HH:mm:ss、yyyy.MM.dd、yyyy.MM.dd HH:mm:ss
        String dateStr = cellData.getStringValue();

        if (StringUtils.isBlank(dateStr)) {
            // 单元格是自定义日期-数字
            if (contentProperty == null || contentProperty.getDateTimeFormatProperty() == null) {
                return org.apache.poi.ss.usermodel.DateUtil.getJavaDate(cellData.getNumberValue().doubleValue(),
                        globalConfiguration.getUse1904windowing(), null);
            } else {
                return org.apache.poi.ss.usermodel.DateUtil.getJavaDate(cellData.getNumberValue().doubleValue(),
                        contentProperty.getDateTimeFormatProperty().getUse1904windowing(), null);
            }
        }
        return DateUtil.convertDate(dateStr);
    }

    @Override
    public WriteCellData<?> convertToExcelData(Date value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        JsonFormat jsonFormatAnnotation = contentProperty.getField().getAnnotation(JsonFormat.class);
        String format = Objects.nonNull(jsonFormatAnnotation) ? jsonFormatAnnotation.pattern() : DateUtil.DATETIME_FORMAT;
        String valueStr = null;
        if (Objects.nonNull(value)) {
            valueStr = DateUtil.format(value, format);
        }
        return new WriteCellData<>(valueStr);
    }
}
