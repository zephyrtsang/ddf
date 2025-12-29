package com.yelink.dfscommon.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.asyncexcel.core.ExportRow;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.yelink.dfscommon.common.sort.BaseLimitCountPageDTO;
import com.yelink.dfscommon.common.sort.BasePageDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Description: java8 Lambda 获取字段名或者数据库字段名
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
@Slf4j
public class FieldUtil {
    private final static String SERIAL_VERSION_UID = "serialVersionUID";
    private static final Set<String> FIELD_NAME_SET = Stream.of(
            Arrays.asList(BasePageDTO.class.getDeclaredFields()),
            Arrays.asList(BaseLimitCountPageDTO.class.getDeclaredFields()),
            Arrays.asList(ExportRow.class.getDeclaredFields())
    ).flatMap(Collection::stream).map(Field::getName).collect(Collectors.toSet());

    /**
     * 判断对象及值是否完全为空
     *
     * @param object
     * @return
     */
    public static boolean objectIsNull(Object object) {
        return objectIsNull(object, FIELD_NAME_SET);
    }

    public static boolean objectIsNull(Object object, Set<String> ignoreFieldSet) {
        boolean flag = true;

        if (!Objects.isNull(object)) {
            // 得到类对象
            Class clazz = object.getClass();
            // 得到所有属性
            //Field[] fields = clazz.getDeclaredFields();
            // 得到所有属性, 包括父类属性
            List<Field> fieldList = new ArrayList<>();
            while (clazz != null) {
                fieldList.addAll(new ArrayList<>(Arrays.asList(clazz.getDeclaredFields())));
                clazz = clazz.getSuperclass();
            }
            Field[] fields = fieldList.toArray(new Field[]{});
            for (Field field : fields) {
                field.setAccessible(true);
                Object fieldValue = null;
                // 忽略 serialVersionUID 字段
                if (SERIAL_VERSION_UID.equals(field.getName())) {
                    continue;
                }
                if (!CollectionUtils.isEmpty(ignoreFieldSet) && ignoreFieldSet.contains(field.getName())) {
                    continue;
                }
                try {
                    fieldValue = field.get(object);
                } catch (IllegalArgumentException e) {
                    log.error(e.getMessage(), e);
                } catch (IllegalAccessException e) {
                    log.error(e.getMessage(), e);
                }

                //只要有一个属性值不为null 就返回false 表示对象不为null
                if (fieldValue instanceof String) {
                    if (StringUtils.isNotBlank((String) fieldValue)) {
                        flag = false;
                        break;
                    }
                    continue;
                }
                if (fieldValue instanceof Collection) {
                    if (!CollectionUtils.isEmpty((Collection) fieldValue)) {
                        flag = false;
                        break;
                    }
                    continue;
                }
                if (fieldValue instanceof Class) {
                    continue;
                }

                if (fieldValue != null) {
                    flag = false;
                    break;
                }
            }
        }

        return flag;
    }

    /**
     * 判断对象及值是否完全不为空
     *
     * @param object
     * @return
     */
    public static boolean objectIsNotNull(Object object) {
        return !objectIsNull(object);
    }


    /**
     * 判断该对象是否:  所有属性为null
     *
     * @param obj                目标对象
     * @param ignoreTableId      忽略表的id
     * @param ignoreNoTableField 忽略非表的字段
     * @return boolean
     */
    public static boolean isAllFieldNull(Object obj, boolean ignoreTableId, boolean ignoreNoTableField) {
        // 得到类对象
        Class<?> stuCla = obj.getClass();
        //得到属性集合
        Field[] fs = stuCla.getDeclaredFields();
        boolean flag = true;
        //遍历属性
        for (Field f : fs) {
            if (SERIAL_VERSION_UID.equals(f.getName()) || (ignoreTableId && f.getAnnotation(TableId.class) != null)) {
                continue;
            }
            if (ignoreNoTableField) {
                TableField tableField = f.getAnnotation(TableField.class);
                // 没有mp字段注解的 或者 tableField.exist 为false
                if (f.getAnnotation(TableId.class) == null && (tableField == null || !tableField.exist())) {
                    continue;
                }
            }

            // 设置属性是可以访问的(私有的也可以)
            f.setAccessible(true);
            // 得到此属性的值
            Object val = null;
            try {
                val = f.get(obj);
            } catch (IllegalAccessException e) {
                log.error(e.getMessage());
            }
            //只要有1个属性不为空,那么就不是所有的属性值都为空
            if (val != null) {
                flag = false;
                break;
            }
        }
        return flag;
    }

    /**
     * 驼峰命名转换为下划线命名
     *
     * @param camelCase
     * @return
     */
    public static String convertCamelToUnderscore(String camelCase) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < camelCase.length(); i++) {
            char currentChar = camelCase.charAt(i);
            if (Character.isUpperCase(currentChar)) {
                result.append("_").append(Character.toLowerCase(currentChar));
            } else {
                result.append(currentChar);
            }
        }
        return result.toString();
    }

    public static List<Field> getAllDeclaredField(Object object) {
        List<Field> result = new ArrayList<>();
        Class<?> clazz = object.getClass();
        for (; clazz != Object.class; clazz = clazz.getSuperclass()) {
            Field[] declaredFields = clazz.getDeclaredFields();
            result.addAll(Arrays.stream(declaredFields).collect(Collectors.toList()));
        }
        return result;
    }

    /**
     * from拷贝属性至to对象，to有值则不覆盖
     *
     * @param from
     * @param to
     */
    public static void copyValueTo(Object from, Object to) {
        final CopyOptions copyOptions = CopyOptions.create();
        copyOptions.setOverride(false);
        copyOptions.setIgnoreNullValue(true);
        BeanUtil.copyProperties(from, to, copyOptions);
    }
}

