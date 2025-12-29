package com.yelink.dfscommon.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.parser.Feature;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author huangxiaocheng
 * @description: JSON转换公共类
 * @time 2021/7/15 11:44
 */
public class JsonUtil {
//    /**
//     * 转换成JSONObject
//     *
//     * @param object
//     * @return
//     */
//    public static JSONObject getJsonObject(Object object) {
//        return JSONObject.parseObject(JSON.toJSONString(object));
//    }
//
//    /**
//     * 转换成JSONArray
//     *
//     * @param object
//     * @return
//     */
//    public static JSONArray getJsonArray(Object object) {
//        return JSONArray.parseArray(JSON.toJSONString(object));
//    }
//
//    /**
//     * ResponseData转换成JSONObject
//     *
//     * @param responseData
//     * @return
//     */
//    public static JSONObject getJsonObjectResponse(ResponseData responseData) {
//        return JSONObject.parseObject(JSON.toJSONString(responseData.getData()));
//    }
//
//    /**
//     * responseData转换成JSONArray
//     *
//     * @param responseData
//     * @return
//     */
//    public static JSONArray getJsonArrayResponse(ResponseData responseData) {
//        return JSONArray.parseArray(JSON.toJSONString(responseData.getData()));
//    }

    /**
     * ResponseData转换成Object
     *
     * @param responseData
     * @return
     */
//    public static <T> T getResponseObject(ResponseData responseData, Class<T> clazz) {
//        if (responseData == null || responseData.getData() == null) {
//            return null;
//        }
//        return JSONObject.parseObject(JSON.toJSONString(responseData.getData()), clazz);
//    }

    /**
     * ResponseData转换成Map
     *
     * @param responseData
     * @return
     */
//    public static <T> Map getResponseMap(ResponseData responseData, TypeReference<T> type, Feature... features) {
//        if (responseData == null || responseData.getData() == null) {
//            return new HashMap<>();
//        }
//        return (Map)JSONObject.parseObject(JSON.toJSONString(responseData.getData()), type, features);
//    }

    /**
     * responseData转换成List
     *
     * @param responseData
     * @return
     */
//    public static <T> List<T> getResponseArray(ResponseData responseData, Class<T> clazz) {
//        if (responseData == null || responseData.getData() == null) {
//            return new ArrayList<>();
//        }
//        List<T> records = JSONObject.parseArray(JSON.toJSONString(responseData.getData()), clazz);
//        if (records == null) {
//            return new ArrayList<>();
//        }
//        return records;
//    }

    /**
     * ResponseData转换成Object
     *
     * @param responseData
     * @return
     */
//    public static <T> Page<T> getResponsePage(ResponseData responseData, Class<T> clazz) {
//        if (responseData == null || responseData.getData() == null) {
//            return new Page<>();
//        }
//        Page page = JSONObject.parseObject(JSON.toJSONString(responseData.getData()), Page.class);
//
//        List<T> records = JSONObject.parseArray(JSON.toJSONString(page.getRecords()), clazz);
//        if (records == null) {
//            records = new ArrayList<>();
//        }
//        page.setRecords(records);
//        return page;
//    }

    /**
     * 转换成实体
     *
     * @param object
     * @return
     */
//    public static <T> T convertEntity(Object object, Class<T> clazz) {
//        if (ObjectUtils.isEmpty(object)) {
//            return null;
//        }
//        return JSONObject.parseObject(JSON.toJSONString(object), clazz);
//    }

    /**
     * 转换成实体列表
     *
     * @param object
     * @return
     */
//    public static <T> List<T> convertArray(Collection object, Class<T> clazz) {
//        if (CollectionUtils.isEmpty(object)) {
//            return new ArrayList<>();
//        }
//        return JSONObject.parseArray(JSON.toJSONString(object), clazz);
//    }

    /**
     * 转换成实体分页对象
     *
     * @param page
     * @return
     */
//    public static <T> Page<T> convertPage(Page page, Class<T> clazz) {
//        if (page == null) {
//            return new Page<>();
//        }
//        Page<T> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
//        List<T> records = convertArray(page.getRecords(), clazz);
//        result.setRecords(records);
//        return result;
//    }

    /**
     * 判断字符串是否是json
     * @param s
     * @return
     */
    public static boolean isJSON(String s) {
        try {
            JSON.parse(s);
            return true;
        } catch (Exception e) {
            return false;
        }

    }

    /**
     * 判断字符串不是json
     * @param s
     * @return
     */
    public static boolean isNotJSON(String s) {
        return !isJSON(s);
    }

}
