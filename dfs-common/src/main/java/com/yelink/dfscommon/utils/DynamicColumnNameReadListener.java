package com.yelink.dfscommon.utils;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author sunwu
 * @Date 2024/12/6 16:32
 */
@Getter
@Slf4j
public class DynamicColumnNameReadListener<T> extends AnalysisEventListener<Map<String, Object>> {
    public List<T> dataList = new ArrayList<>();
    public Class<T> classType;
    private Map<List<String>, Field> dynamicColumnNameFieldMap = new HashMap<>();
    private Map<String, Integer> columnNameIndexMap;


    public DynamicColumnNameReadListener(Class<T> classType) {
        this.classType = classType;

        Field[] fields = classType.getDeclaredFields();
        for (Field field : fields) {
            ExcelProperty annotation = field.getAnnotation(ExcelProperty.class);
            if (annotation != null) {
                field.setAccessible(true);
                String[] dynamicColumList = annotation.value();
                this.dynamicColumnNameFieldMap.put(Arrays.stream(dynamicColumList).collect(Collectors.toList()), field);
            }
        }
    }

    /**
     * 通过反射修改实体类的@ExcelProperty注解中的value值，用于实现动态列名的匹配
     */
    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        columnNameIndexMap = new HashMap<>();
        for (Map.Entry<Integer, String> entry : headMap.entrySet()) {
            columnNameIndexMap.put(entry.getValue(), entry.getKey());
        }
    }

    @Override
    public void invoke(Map<String, Object> data, AnalysisContext context) {
        // 空行
        if (isLineNullValue(data)) {
            return;
        }
        // excel中读取到的列名
        Set<String> excelColumnNames = columnNameIndexMap.keySet();
        try {
            T instance = classType.getDeclaredConstructor().newInstance();
            for (Map.Entry<List<String>, Field> entry : dynamicColumnNameFieldMap.entrySet()) {
                // @ExcelProperty注解上配置的列名
                List<String> propertyColumnNames = entry.getKey();
                // 实体类中的字段
                Field field = entry.getValue();
                for (String excelColumnName : excelColumnNames) {
                    Object columnValue = data.get(columnNameIndexMap.get(excelColumnName));
                    if (propertyColumnNames.contains(excelColumnName) && columnValue != null) {
                        if (field.getType() == String.class) {
                            field.set(instance, columnValue);
                        } else if (field.getType() == Integer.class) {
                            try {
                                field.set(instance, Integer.valueOf((String) columnValue));
                            } catch (NumberFormatException e) {
                                throw new IllegalArgumentException("“" + excelColumnName + "”列“" + columnValue + "”值有误，不能转换为整数");
                            }
                        } else if (field.getType() == Double.class) {
                            try {
                                field.set(instance, Double.valueOf((String) columnValue));
                            } catch (NumberFormatException e) {
                                throw new IllegalArgumentException("“" + excelColumnName + "”列“" + columnValue + "”值有误，不能转换为数字");
                            }
                        } else if (field.getType() == BigDecimal.class) {
                            try {
                                field.set(instance, BigDecimal.valueOf(Double.parseDouble((String) columnValue)));
                            } catch (NumberFormatException e) {
                                throw new IllegalArgumentException("“" + excelColumnName + "”列“" + columnValue + "”值有误，不能转换为数字");
                            }
                        } else if (field.getType() == Date.class) {
                            try {
                                field.set(instance, DateUtil.convertDate((String) columnValue));
                            } catch (Exception e) {
                                throw new IllegalArgumentException("“" + excelColumnName + "”列“" + columnValue + "”值有误，不能转换为日期");
                            }
                        } else {
                            throw new IllegalArgumentException(field.getType().getSimpleName() + "类型不支持，实体类有误");
                        }
                    }
                }
            }
            dataList.add(instance);
        } catch (Exception e) {
            throw new ResponseException(e.getMessage());
        }
    }

    public static boolean isLineNullValue(Map<String, Object> map) {
        for (Object value : map.values()) {
            if (value != null) {
                return false;
            }
        }
        // 所有值都是 null
        return true;
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("excel数据读取完成");
    }


}
