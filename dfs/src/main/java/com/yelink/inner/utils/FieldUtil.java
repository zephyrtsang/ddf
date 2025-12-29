package com.yelink.inner.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

import java.util.HashSet;
import java.util.Set;

/**
 * @description: 字段工具类
 * @author: zengfu
 * @create: 2020-08-26 17:38
 **/
public class FieldUtil {

    private static final char UNDERLINE = '_';

    /**
     * 找出为空的字段， BeanUtils.copyProperties时忽略
     *
     * @param source
     * @return
     */
    public static String[] getNullPropertyNames(Object source) {
        final BeanWrapper src = new BeanWrapperImpl(source);
        java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();

        Set<String> emptyNames = new HashSet<>();
        for (java.beans.PropertyDescriptor pd : pds) {
            Object srcValue = src.getPropertyValue(pd.getName());
            if (srcValue == null) {
                emptyNames.add(pd.getName());
            }
        }
        String[] result = new String[emptyNames.size()];
        return emptyNames.toArray(result);
    }

    /**
     * 下划线 转 驼峰
     *
     * @param param
     * @return
     */
    public static String underlineToCamel(String param) {
        if (param == null || "".equals(param.trim())) {
            return "";
        }
        int len = param.length();
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            char c = Character.toLowerCase(param.charAt(i));
            if (c == UNDERLINE) {
                if (++i < len) {
                    sb.append(Character.toUpperCase(param.charAt(i)));
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }


    public static JSONObject travelLiJSONObject(JSONObject originalJSONObject, String target) {
        // 最外层的key
        for (String key : originalJSONObject.keySet()) {
            StringBuilder path = new StringBuilder(key);
            Object value = originalJSONObject.get(key);
            // 空字符串也是字符串
            if (value instanceof String || value instanceof Number) {
                if (value.equals(target)) {
                    return originalJSONObject;
                }
            }
            if (value instanceof JSONObject) {
                JSONObject object = travelLiJSONObject((JSONObject) value, target);
                if (object != null) {
                    return object;
                }
            }
            if (value instanceof JSONArray) {
                JSONArray jsonArray = (JSONArray) value;
                if (!jsonArray.isEmpty()) {
                    for (int i = 0; i < jsonArray.size(); i++) {
                        JSONObject object = travelLiJSONObject(jsonArray.getJSONObject(i), target);
                        if (object != null) {
                            return object;
                        }
                    }
                }
            }
        }
        return null;
    }

}
