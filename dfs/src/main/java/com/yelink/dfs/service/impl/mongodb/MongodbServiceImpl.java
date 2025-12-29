package com.yelink.dfs.service.impl.mongodb;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.mongodb.OperatorEnum;
import com.yelink.dfs.constant.mongodb.SortEnum;
import com.yelink.dfs.entity.device.dto.DeviceMetricsDocument;
import com.yelink.dfs.open.v1.mongodb.dto.ConditionDTO;
import com.yelink.dfs.open.v1.mongodb.dto.SortDTO;
import com.yelink.dfs.service.mongodb.MongodbService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.ColumnUtil;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.bson.BsonDocument;
import org.bson.BsonInt32;
import org.bson.BsonString;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-02 12:09
 */
@Service
//@AllArgsConstructor
public class MongodbServiceImpl implements MongodbService {

    public static final String ID = "_id";
    @Resource
    private MongoTemplate mongoTemplate;

    /**
     * 函数式接口
     */
    private Map<String, BiFunction<ConditionDTO, Criteria, Criteria>> criteriaMap = new HashMap<>();

    @PostConstruct
    public void criteriaMap() {
        criteriaMap.put(OperatorEnum.is.name(), this::is);
        criteriaMap.put(OperatorEnum.in.name(), this::in);
        criteriaMap.put(OperatorEnum.gt.name(), this::gt);
        criteriaMap.put(OperatorEnum.gte.name(), this::gte);
        criteriaMap.put(OperatorEnum.lt.name(), this::lt);
        criteriaMap.put(OperatorEnum.lte.name(), this::lte);
        criteriaMap.put(OperatorEnum.alike.name(), this::alike);
    }

    /**
     * 函数式接口
     */
    private Map<String, Function<SortDTO, Sort>> sortMap = new HashMap<>();

    @PostConstruct
    public void sortMap() {
        sortMap.put(SortEnum.asc.name(), this::asc);
        sortMap.put(SortEnum.desc.name(), this::desc);
    }

    @Override
    public Page<Map> page(List<ConditionDTO> conditions, SortDTO sort, String collectionName, Integer current, Integer size) {
        //条件查询
        Query query = getQueryByCondition(conditions);

        //排序
        setSort(sort, query);

        //分页前查出条数
        //count非常消耗性能，限制count最多100w
        Query countQuery = getQueryByCondition(conditions).limit(1000000);
        long total = mongoTemplate.count(countQuery, collectionName);

        //分页
        if (current == null && size == null) {
            current = 1;
            size = Integer.MAX_VALUE;
        }
        query.with(PageRequest.of(current - 1, size));

        //查出结果
        List<Map> results = mongoTemplate.find(query, Map.class, collectionName);
        for (Map result : results) {
            result.put(ID, result.get(ID).toString());
        }

        Page<Map> page = Page.of(current, size, total);
        page.setRecords(results);

        return page;
    }

    @Override
    public <T> Page<T> page(List<ConditionDTO> conditions, SortDTO sort, Class<T> tClass, Integer current, Integer size) {
        if (current == null) {
            current = 1;
        }
        if (size == null) {
            size = Integer.MAX_VALUE;
        }
        //条件查询
        Query query = getQueryByCondition(conditions);
        //排序
        setSort(sort, query);
        //count非常消耗性能，限制count最多100w
        Query countQuery = getQueryByCondition(conditions).limit(1000000);
        long total = mongoTemplate.count(countQuery, tClass);
        //分页
        query.with(PageRequest.of(current - 1, size));
        List<T> result = mongoTemplate.find(query, tClass);
        // 出参
        Page<T> page = Page.of(current, size, total);
        page.setRecords(result);
        return page;
    }

    private void setSort(SortDTO sort, Query query) {
        if (sort != null && StringUtils.isNotBlank(sort.getField())) {
            if (StringUtils.isBlank(sort.getMethod())) {
                sort.setMethod(SortEnum.asc.name());
            }
            query.with(sortMap.get(sort.getMethod()).apply(sort));
        }
    }

    @Override
    public Map findOne(List<ConditionDTO> conditions, SortDTO sort, String collectionName) {
        //条件查询
        Query query = getQueryByCondition(conditions);
        query.limit(1);
        //排序
        if (sort != null) {
            setSort(sort, query);
        }
        Map result = mongoTemplate.findOne(query, Map.class, collectionName);
        if (result != null) {
            result.put(ID, result.get(ID).toString());
        }
        return result;
    }

    @Override
    public <T> T findOne(List<ConditionDTO> conditions, SortDTO sort, Class<T> tClass) {
        //条件查询
        Query query = getQueryByCondition(conditions);
        query.limit(1);
        //排序
        if (sort != null) {
            setSort(sort, query);
        }
        T result = mongoTemplate.findOne(query, tClass);
        return result;
    }

    @Override
    public Map findById(String id, String collectionName) {
        Map result = mongoTemplate.findById(id, Map.class, collectionName);
        if (result != null) {
            result.put(ID, result.get(ID).toString());
        }
        return result;
    }

    @Override
    public Object add(Object object, String collectionName) {
        Object insert = mongoTemplate.insert(object, collectionName);
        if (object instanceof Map) {
            Map result = (Map) insert;
            ObjectId objectId = (ObjectId) result.get(ID);
            result.put(ID, objectId.toString());
            return result;
        }
        return insert;
    }


    @Override
    public void updateAllById(Object object, String collectionName) {
        updateById(object, collectionName, true);
    }

    @Override
    public void updateAllByConditions(Object object, String collectionName, List<ConditionDTO> conditions) {
        updateByConditions(object, collectionName, conditions, true);
    }

    @Override
    public void updateSectionalById(Object object, String collectionName) {
        updateById(object, collectionName, false);
    }

    @Override
    public void updateSectionalByConditions(Object object, String collectionName, List<ConditionDTO> conditions) {
        updateByConditions(object, collectionName, conditions, false);
    }

    public void updateById(Object object, String collectionName, boolean all) {
        //校验id必填
        JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(object));
        String id = jsonObject.getString(ID);
        if (StringUtils.isBlank(id)) {
            throw new ResponseException(RespCodeEnum.MONGODB_UPDATE_ID_NOT_FOUND);
        }
        Query query = new Query();
        query.addCriteria(Criteria.where(ID).is(id));
        if (all) {
            updateAll(object, collectionName, query);
        } else {
            update(object, collectionName, query);
        }
    }

    public void updateByConditions(Object object, String collectionName, List<ConditionDTO> conditions, boolean all) {
        //条件查询
        Query query = getQueryByCondition(conditions);
        if (all) {
            updateAll(object, collectionName, query);
        } else {
            update(object, collectionName, query);
        }
    }


    @Override
    public void deleteById(String id, String collectionName) {
        Query query = new Query();
        query.addCriteria(Criteria.where(ID).is(id));
        mongoTemplate.remove(query, collectionName);
    }

    @Override
    public void deleteByConditions(String collectionName, List<ConditionDTO> conditions) {
        //条件查询
        Query query = getQueryByCondition(conditions);
        mongoTemplate.remove(query, collectionName);
    }

    @Override
    public void addIndices(String fields, String collectionName) {
        if (StringUtils.isBlank(fields)) {
            return;
        }
        String[] fieldsArr = fields.split(Constant.SEP);
        for (String field : fieldsArr) {
            Index index = new Index().on(field, Sort.Direction.ASC);
            mongoTemplate.indexOps(collectionName).ensureIndex(index);
        }
    }

    @Override
    public void createTimeSeriesDataBase(String timeFiled, String metaField, String collectionStr) {
        boolean exist = mongoTemplate.collectionExists(collectionStr);
        if (!exist) {
            //时序数据库
            BsonDocument command = new BsonDocument();
            command.put("create", new BsonString(collectionStr));
            BsonDocument timeseries = new BsonDocument();
            timeseries.put("timeField", new BsonString(timeFiled));
            if (StringUtils.isNotBlank(metaField)) {
                timeseries.put("metaField", new BsonString(metaField));
            }
            timeseries.put("granularity", new BsonString("seconds"));
            command.put("timeseries", timeseries);
            //设置半年过期时间
            command.put("expireAfterSeconds", new BsonInt32(15811200));
            mongoTemplate.getDb().runCommand(command);
            if (StringUtils.isNotBlank(timeFiled)) {
                addIndex(timeFiled, collectionStr);
            }
            if (StringUtils.isNotBlank(metaField)) {
                addIndex(metaField, collectionStr);
            }
        }
    }

    @Override
    public void createDeviceTimeSeriesDataBase(String timeFiled, String metaField, String collectionStr) {
        createTimeSeriesDataBase(timeFiled, metaField, collectionStr);

        //倒序取数据时，需要根据时间字段和key字段建立索引
        Index compoundIndex = new Index()
                .on(ColumnUtil.getField(DeviceMetricsDocument::getKey), Sort.Direction.ASC)
                .on(ColumnUtil.getField(DeviceMetricsDocument::getTime), Sort.Direction.DESC)
                .on(ColumnUtil.getField(DeviceMetricsDocument::getWorkOrderNumber), Sort.Direction.ASC);
        mongoTemplate.indexOps(collectionStr).createIndex(compoundIndex);

        Index compoundIndex2 = new Index()
                .on(ColumnUtil.getField(DeviceMetricsDocument::getWorkOrderNumber), Sort.Direction.ASC)
                .on(ColumnUtil.getField(DeviceMetricsDocument::getKey), Sort.Direction.ASC)
                .on(ColumnUtil.getField(DeviceMetricsDocument::getTime), Sort.Direction.DESC);
        mongoTemplate.indexOps(collectionStr).createIndex(compoundIndex2);
    }

    @Override
    public void addIndex(String field, String collectionName) {
        Index index = new Index().on(field, Sort.Direction.ASC);
        mongoTemplate.indexOps(collectionName).ensureIndex(index);
    }

    private void updateAll(Object object, String collectionName, Query query) {
        Document document = (Document) mongoTemplate.getConverter().convertToMongoType(object);
        Update update = Update.fromDocument(document);
        mongoTemplate.updateMulti(query, update, collectionName);
    }

    private void update(Object object, String collectionName, Query query) {
        Update update = new Update();
        Map<String, Object> map = BeanUtil.beanToMap(object);
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (entry.getValue() instanceof Map) {
                Map<String, Object> mapTwo = BeanUtil.beanToMap(entry.getValue());
                for (Map.Entry<String, Object> entryTwo : mapTwo.entrySet()) {
                    update.set(entry.getKey() + "." + entryTwo.getKey(), entryTwo.getValue());
                }
            } else {
                update.set(entry.getKey(), entry.getValue());
            }
        }
        mongoTemplate.upsert(query, update, collectionName);
    }

    private Query getQueryByCondition(List<ConditionDTO> conditions) {
        Query query = new Query();
        if (CollectionUtils.isEmpty(conditions)) {
            return query;
        }
        Map<String, List<ConditionDTO>> group = conditions.stream().collect(Collectors.groupingBy(ConditionDTO::getField));
        for (Map.Entry<String, List<ConditionDTO>> entry : group.entrySet()) {
            List<ConditionDTO> fieldConditions = entry.getValue();
            Criteria criteria = null;
            for (ConditionDTO condition : fieldConditions) {
                if (criteria == null) {
                    criteria = Criteria.where(condition.getField());
                }
                BiFunction<ConditionDTO, Criteria, Criteria> biFunction = criteriaMap.get(condition.getOperator());
                criteria = biFunction.apply(condition, criteria);
            }
            Optional.ofNullable(criteria).ifPresent(query::addCriteria);
        }
        return query;
    }


    private Criteria is(ConditionDTO condition, Criteria downCriteria) {
        if (downCriteria == null) {
            downCriteria = Criteria.where(condition.getField());
        }
        return downCriteria.is(condition.getValue());
    }

    private Criteria in(ConditionDTO condition, Criteria downCriteria) {
        if (downCriteria == null) {
            downCriteria = Criteria.where(condition.getField());
        }
        Object value = condition.getValue();
        if (value instanceof Collection) {
            return downCriteria.in(((Collection<?>) value));
        } else {
            return downCriteria.in(value);
        }

    }

    private Criteria gt(ConditionDTO condition, Criteria downCriteria) {
        if (downCriteria == null) {
            downCriteria = Criteria.where(condition.getField());
        }
        return downCriteria.gt(condition.getValue());
    }

    private Criteria gte(ConditionDTO condition, Criteria downCriteria) {
        if (downCriteria == null) {
            downCriteria = Criteria.where(condition.getField());
        }
        return downCriteria.gte(condition.getValue());
    }

    private Criteria lt(ConditionDTO condition, Criteria downCriteria) {
        if (downCriteria == null) {
            downCriteria = Criteria.where(condition.getField());
        }
        return downCriteria.lt(condition.getValue());
    }

    private Criteria lte(ConditionDTO condition, Criteria downCriteria) {
        if (downCriteria == null) {
            downCriteria = Criteria.where(condition.getField());
        }
        return downCriteria.lte(condition.getValue());
    }

    private Criteria alike(ConditionDTO condition, Criteria downCriteria) {
        if (downCriteria == null) {
            downCriteria = Criteria.where(condition.getField());
        }
        Pattern pattern = Pattern.compile("^.*" + condition.getValue() + ".*$", Pattern.CASE_INSENSITIVE);
        return downCriteria.regex(pattern);
    }

    private Sort asc(SortDTO sort) {
        return Sort.by(Sort.Order.asc(sort.getField()));
    }

    private Sort desc(SortDTO sort) {
        return Sort.by(Sort.Order.desc(sort.getField()));
    }
}
