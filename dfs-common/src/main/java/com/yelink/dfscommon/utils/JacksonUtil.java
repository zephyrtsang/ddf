package com.yelink.dfscommon.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.ParameterizedTypeImpl;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.parser.Feature;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.yelink.dfscommon.constant.JsonParseException;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.filter.domain.WebPageResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author idea
 */
@Slf4j
public class JacksonUtil {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final String STANDARD_FORMAT = "yyyy-MM-dd HH:mm:ss";

    //以静态代码块初始化
    static {
        //对象的所有字段全部列入序列化
        OBJECT_MAPPER.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        //取消默认转换timestamps形式
        OBJECT_MAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        //忽略空Bean转json的错误
        OBJECT_MAPPER.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        //所有的日期格式都统一为以下的格式，即yyyy-MM-dd HH:mm:ss
        OBJECT_MAPPER.setDateFormat(new SimpleDateFormat(STANDARD_FORMAT));
        //忽略 在json字符串中存在，但在java对象中不存在对应属性的情况。防止错误
        OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        //支持引入的新的时间日期API（如LocalDate、LocalTime、Instant等），默认情况下ObjectMapper可能无法直接序列化和反序列化这些类型
        OBJECT_MAPPER.registerModule(new JavaTimeModule());
    }


    //===========================以下是从JSON中获取对象====================================

    public static <T> T parseObject(String jsonString, Class<T> object) {
        if(StringUtils.isEmpty(jsonString)) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(jsonString, object);
        } catch (Exception e) {
            throw new JsonParseException("JsonString can not cast to Object.", e);
        }
    }

    public static <T> T parseObject(String jsonString, TypeReference<T> reference) {
        if(StringUtils.isEmpty(jsonString)) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(jsonString, reference);
        } catch (Exception e) {
            throw new JsonParseException(String.format("JsonString can not cast to %s.", reference.getType()), e);
        }
    }

    public static <T> List<T> parseArray(String jsonString, Class<T> clazz) {

        if(StringUtils.isEmpty(jsonString)) {
            return null;
        }
        JavaType javaType = OBJECT_MAPPER.getTypeFactory().constructParametricType(List.class, clazz);

        try {
            return OBJECT_MAPPER.readValue(jsonString, javaType);
        } catch (Exception e) {
            throw new JsonParseException(String.format("JsonString can not cast to %s.", clazz.getName()), e);
        }
    }

    //=================================以下是将对象转为JSON=====================================

    public static String toJSONString(Object object) {
        try {
            return OBJECT_MAPPER.writeValueAsString(object);
        } catch (Exception e) {
            throw new JsonParseException("Object can not cast to JsonString.", e);
        }
    }
    public static String toJSONStringIfNull(Object object) {
        if(object == null) {
            return null;
        }
        if (object instanceof String) {
            return (String) object;
        }
        if (object instanceof Date) {
            return DateUtil.dateTimeStr((Date) object);
        }
        return toJSONString(object);
    }

    public static byte[] toByteArray(Object object) {
        try {
            return OBJECT_MAPPER.writeValueAsBytes(object);
        } catch (Exception e) {
            throw new JsonParseException("Object can not cast to ByteArray.", e);
        }
    }



    //=============================以下是与JsonNode相关的=======================================

    /**
     * JsonNode和JSONObject一样，都是JSON树形模型，只不过在jackson中，存在的是JsonNode
     */
    public static JsonNode stringToNode(String jsonString) {
        try {
            return OBJECT_MAPPER.readTree(jsonString);
        } catch (Exception e) {
            throw new JsonParseException("JsonString can not cast to JsonNode.", e);
        }
    }

    public static JsonNode valueToNode(Object object) {
        return OBJECT_MAPPER.valueToTree(object);
    }

    public static String nodeToString(JsonNode jsonNode) {
        try {
            return OBJECT_MAPPER.writeValueAsString(jsonNode);
        } catch (Exception e) {
            throw new JsonParseException("jsonNode can not cast to JsonString.", e);
        }
    }
    public static <T> T nodeToValue(JsonNode jsonNode, Class<T> tClass) {
        try {
            return OBJECT_MAPPER.treeToValue(jsonNode, tClass);
        } catch (JsonProcessingException e) {
            throw new JsonParseException("treeToValue failed.", e);
        }
    }
    public static <T> T getFieldByNode(Object o, String fieldName, Class<T> tClass) {
        // 这里一定不为空
        JsonNode node = valueToNode(o);
        JsonNode fieldNode = node.get(fieldName);
        return nodeToValue(fieldNode, tClass);
    }
    public static Object getFieldByNode(Object o, String fieldName) {
        return getFieldByNode(o, fieldName, Object.class);
    }


    /**
     * sonNode是一个抽象类，不能实例化，创建JSON树形模型，得用JsonNode的子类ObjectNode，用法和JSONObject大同小异
     */
    public static ObjectNode newObjectNode() {
        return OBJECT_MAPPER.createObjectNode();
    }


    /**
     *
     * 创建JSON数组对象，就像JSONArray一样用
     */
    public static ArrayNode newArrayNode() {
        return OBJECT_MAPPER.createArrayNode();
    }





    //===========DFS通用的转换方法=============

    public static <T> T getResponseObject(ResponseData responseData, Class<T> clazz) {
        if (responseData == null) {
            return null;
        }
        return convertObject(responseData.getData(), clazz);
    }
    public static <T> T getResponseObject(ResponseData responseData, TypeReference<T> reference) {
        if (responseData == null) {
            return null;
        }
        return convertObject(responseData.getData(), reference);
    }

    public static <T> List<T> getResponseArray(ResponseData responseData, Class<T> clazz) {
        if (responseData == null || responseData.getData() == null) {
            return new ArrayList<>();
        }
        Object data = responseData.getData();
        if(!(data instanceof Collection)) {
            throw new ResponseException("data's type is not collection");
        }
        Collection<?> collection = (Collection<?>)data;
        return convertArray(collection, clazz);
    }

    public static <T> Page<T> getResponsePage(ResponseData responseData, Class<T> clazz) {
        if (responseData == null || responseData.getData() == null) {
            return new Page<>();
        }
        try {
            return convertObject(responseData.getData(), new TypeReference<Page<T>>() {
                @Override
                public Type getType() {
                    return new ParameterizedTypeImpl(new Type[]{clazz}, null, Page.class);
                }
            });
        }catch (Exception e) {
            throw new ResponseException("data's page covert error");
        }
    }

    public static <T> T convertObject(Object object, Class<T> clazz) {
        if (object == null) {
            return null;
        }
        return parseObject(toJSONString(object), clazz);
    }
    public static <T> T convertObject(Object object, TypeReference<T> reference) {
        if (object == null) {
            return null;
        }
        return parseObject(toJSONString(object), reference);
    }

    public static <T> List<T> convertArray(Collection<?> origins, Class<T> clazz) {
        if(CollUtil.isEmpty(origins)) {
            return new ArrayList<>();
        }
        return parseObject(toJSONString(origins), new TypeReference<List<T>>() {
            @Override
            public Type getType() {
                return new ParameterizedTypeImpl(new Type[]{clazz}, null, List.class);
            }
        });
    }

    public static <T> List<T> convertArray(Object origins, Class<T> clazz) {
        return parseObject(toJSONString(origins), new TypeReference<List<T>>() {
            @Override
            public Type getType() {
                return new ParameterizedTypeImpl(new Type[]{clazz}, null, List.class);
            }
        });
    }


    public static <T> Page<T> convertPage(Page<?> page, Class<T> clazz) {
        if (page == null) {
            return new Page<>();
        }
        List<T> records = convertArray(page.getRecords(), clazz);
        Page<T> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(records);
        return result;
    }

    public static <T> WebPageResult<T> convertMyPage(Page<?> page, Class<T> clazz) {
        if (page == null) {
            return new WebPageResult<>();
        }
        List<T> records = convertArray(page.getRecords(), clazz);
        WebPageResult<T> result = new WebPageResult<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(records);
        return result;
    }

    public static <T> WebPageResult<T> convertMyPage(WebPageResult<?> page, Class<T> clazz) {
        if (page == null) {
            return new WebPageResult<>();
        }
        List<T> records = convertArray(page.getRecords(), clazz);
        WebPageResult<T> result = new WebPageResult<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(records);
        result.setSum(page.getSum());
        return result;
    }

    public static boolean isJSON(String jsonStr){
        if(jsonStr == null) {
            return true;
        }
        try {
            stringToNode(jsonStr);
            return true;
        }catch (Exception e) {
            return false;
        }
    }

    /**
     * ResponseData转换成Map
     *
     * @param responseData
     * @return
     */
    public static <T> Map getResponseMap(ResponseData responseData, com.alibaba.fastjson.TypeReference<T> type, Feature... features) {
        if (responseData == null || responseData.getData() == null) {
            return new HashMap<>();
        }
        if (Objects.isNull(features)) {
            features = Feature.values();
        }
        return (Map) JSON.parseObject(JSON.toJSONString(responseData.getData()), type, features);
    }
    public static boolean isNotJSON(String jsonStr) {
        return !isJSON(jsonStr);
    }

    /**
     * 从json对象中获取实际值
     * @param jsonNode
     * @param propertyPath
     * @return
     */
    public static String getStringValue(JsonNode jsonNode, String propertyPath) {
        JsonNode currentValue = getValue(jsonNode, propertyPath);
        return JacksonUtil.nodeToValue(currentValue, String.class);
    }

    /**
     * 从json对象中获取实际值
     * @param jsonNode
     * @param propertyPath
     * @return
     */
    public static JsonNode getValue(JsonNode jsonNode, String propertyPath) {
        if (StringUtils.isBlank(propertyPath)) {
            return null;
        }
        String[] properties = propertyPath.split("\\.");
        JsonNode currentValue = jsonNode;

        for (String property : properties) {
            if (currentValue != null) {
                // 从json对象里取值
                currentValue = currentValue.get(property);
            } else {
                return null;
            }
        }
        return currentValue;
    }

}
