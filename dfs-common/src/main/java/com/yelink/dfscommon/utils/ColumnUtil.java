package com.yelink.dfscommon.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.FieldMappingEntity;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ReflectionUtils;

import java.lang.invoke.SerializedLambda;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description: java8 Lambda 获取字段名或者数据库字段名
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
@Slf4j
public class ColumnUtil {

    public static final String SEP = ",";

    public static <T> String getField(SFunction<T, ?> fn) {
        return getTableFieldOrField(fn, 0);
    }

    public static <T> String getTableField(SFunction<T, ?> fn) {
        return getTableFieldOrField(fn, 1);
    }

    /**
     * 获取字段名或者TableField（数据库字段名）
     *
     * @param fn
     * @param type 0-字段名 1-数据库字段名
     * @param <T>
     * @return
     */
    public static <T> String getTableFieldOrField(SFunction<T, ?> fn, Integer type) {
        // 从function取出序列化方法
        Method writeReplaceMethod;
        try {
            writeReplaceMethod = fn.getClass().getDeclaredMethod("writeReplace");
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }

        // 从序列化方法取出序列化的lambda信息
        boolean isAccessible = writeReplaceMethod.isAccessible();
        writeReplaceMethod.setAccessible(true);
        SerializedLambda serializedLambda;
        try {
            serializedLambda = (SerializedLambda) writeReplaceMethod.invoke(fn);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
        writeReplaceMethod.setAccessible(isAccessible);

        // 从lambda信息取出method、field、class等
        String fieldName = serializedLambda.getImplMethodName().substring("get".length());
        fieldName = fieldName.replaceFirst(fieldName.charAt(0) + "", (fieldName.charAt(0) + "").toLowerCase());
        Field field;
        try {
            field = Class.forName(serializedLambda.getImplClass().replace("/", ".")).getDeclaredField(fieldName);
        } catch (ClassNotFoundException | NoSuchFieldException e) {
            throw new RuntimeException(e);
        }

        // 从field取出字段名，可以根据实际情况调整
        TableField tableField = field.getAnnotation(TableField.class);
        if (type == 1) {
            return tableField != null ? tableField.value() : field.getAnnotation(TableId.class).value();
        } else {
            return fieldName;
        }
    }

    public static String getTableName(Object object) {
        TableName annotation = object.getClass().getAnnotation(TableName.class);
        if (annotation != null) {
            return annotation.value();
        }
        return null;
    }

    public static String getTableId(Object object) {
        Field[] fields = object.getClass().getDeclaredFields();
        for (Field field : fields) {
            TableId tableId = field.getAnnotation(TableId.class);
            if (tableId != null) {
                String name = field.getName();
                JSONObject jsonObject = JSONObject.parseObject(JSON.toJSONString(object));
                return jsonObject.getString(name);
            }
        }
        return null;
    }

    /**
     * 通过字段名获取TableField（数据库字段名）
     *
     * @param targetParams
     * @return
     */
    public static <T> String getTableFieldByField(String targetParams, Class clazz) throws NoSuchFieldException {
        String[] split = targetParams.split(SEP);
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < split.length; i++) {
            String s = split[i];
            Field field = clazz.getDeclaredField(s);
            ReflectionUtils.makeAccessible(field);
            TableField tableField = field.getAnnotation(TableField.class);
            sb.append(tableField.value()).append(SEP);
        }
        //去除最后一位的“,”
        return sb.substring(0, sb.length() - 1);
    }

    /**
     * 获取materialCode和skuId拼接后的key
     * @param materialCode
     * @param skuId
     * @return
     */
    public static String getMaterialSku(String materialCode, Integer skuId) {
        if (skuId == null) {
            skuId = Constants.SKU_ID_DEFAULT_VAL;
        }
        return materialCode.concat(Constants.SKU).concat(skuId.toString());
    }

    /**
     * 获取materialCode和skuId拼接后的key
     * @param materialEntity
     * @return
     */
    public static String getMaterialSku(MaterialEntity materialEntity) {
        return getMaterialSku(materialEntity.getCode(), materialEntity.getSkuEntity());
    }

    public static String getMaterialSku(String materialCode, SkuEntity skuEntity) {
        Integer skuId = Constants.SKU_ID_DEFAULT_VAL;
        if (skuEntity != null && skuEntity.getSkuId() != null) {
            skuId = skuEntity.getSkuId();
        }
        return materialCode.concat(Constants.SKU).concat(skuId.toString());
    }


    /**
     * 获取指定引用方法对应   表名称.字段名
     * @param function
     * @param <T>
     * @return
     */
    public static <T> String getTableNameJoinFieldName(SFunction<T, ?> function) {
        try {
            // 从 SFunction 对象中获取 SerializedLambda 对象
            Method writeReplaceMethod = function.getClass().getDeclaredMethod("writeReplace");
            boolean isAccessible = writeReplaceMethod.isAccessible();
            writeReplaceMethod.setAccessible(true);
            SerializedLambda serializedLambda = (SerializedLambda) writeReplaceMethod.invoke(function);
            writeReplaceMethod.setAccessible(isAccessible);

            // 从 SerializedLambda 对象中获取 ImplClass 和 ImplMethodName
            String implClassName = serializedLambda.getImplClass().replace("/", ".");
            String implMethodName = serializedLambda.getImplMethodName();

            // 获取属性名称
            String fieldName = getFieldName(implMethodName);

            // 获取实体类对应的表名
            Class<?> clazz = Class.forName(implClassName);
            TableName tableNameAnnotation = clazz.getAnnotation(TableName.class);
            if (tableNameAnnotation == null) {
                throw new ResponseException("No @TableName annotation found on class: " + implClassName);
            }
            String tableName = tableNameAnnotation.value();

            // 获取属性上的注解信息
            Field field = clazz.getDeclaredField(fieldName);
            TableId tableIdAnnotation = field.getAnnotation(TableId.class);
            TableField tableFieldAnnotation = field.getAnnotation(TableField.class);
            if (tableIdAnnotation != null) {
                return tableName + "." + tableIdAnnotation.value();
            }
            if (tableFieldAnnotation != null) {
                return tableName + "." + tableFieldAnnotation.value();
            }
            throw new ResponseException("No @TableId or @TableField annotation found on field: " + fieldName);

        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException | ClassNotFoundException | NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 从 getMethodName 中获取属性名称
     */
    private static String getFieldName(String getMethodName) {
        String prefix = "get";
        if (getMethodName.startsWith(prefix)) {
            String fieldName = getMethodName.substring(prefix.length());
            return StringUtils.uncapitalize(fieldName);
        }
        throw new ResponseException("Invalid method name for SFunction: " + getMethodName);
    }

    /**
     * 通过字段名获取对应的数值
     */
    public static String getFieldValue(Object obj, String fieldName) {
        try {
            Class<?> clazz = obj.getClass();
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            if (Objects.isNull(field.get(obj))) {
                return "";
            }
            return String.valueOf(field.get(obj));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            log.info("字段解析值失败");
            return null;
        }
    }

    /**
     * 获取字段映射值
     * @param fieldMappingEntities 映射关系列表
     * @param needMappingFieldCode 需要映射的字段编码
     * @param upstreamObject 上游对象实例
     * @param clazz 上游类
     */
    public static <T> String getFieldMappingValue(List<FieldMappingEntity> fieldMappingEntities, String needMappingFieldCode, T upstreamObject, Class<T> clazz) throws NoSuchFieldException, IllegalAccessException {
        if (CollectionUtils.isEmpty(fieldMappingEntities)) {
            return null;
        }
        Map<String, String> fieldMappingMap = fieldMappingEntities.stream()
                .collect(Collectors.toMap(
                        FieldMappingEntity::getDownstreamFieldCode,
                        FieldMappingEntity::getUpstreamFieldCode,
                        (existing, replacement) -> existing
                ));
        String upstreamField = fieldMappingMap.get(needMappingFieldCode);
        if (StringUtils.isBlank(upstreamField)) {
            return null;
        }
        Field field = clazz.getDeclaredField(upstreamField);
        field.setAccessible(true);
        return String.valueOf(field.get(upstreamObject));
    }

}

