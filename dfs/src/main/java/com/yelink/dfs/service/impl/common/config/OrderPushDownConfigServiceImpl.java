package com.yelink.dfs.service.impl.common.config;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.task.OrderRelationEntity;
import com.yelink.dfs.mapper.common.config.OrderPushDownConfigMapper;
import com.yelink.dfs.service.common.config.OrderPushDownConfigOrderTypeService;
import com.yelink.dfs.service.common.config.OrderPushDownConfigService;
import com.yelink.dfs.service.common.config.OrderPushDownConfigValueService;
import com.yelink.dfs.service.common.config.OrderPushDownItemService;
import com.yelink.dfs.service.common.config.OrderTypeItemService;
import com.yelink.dfs.service.task.OrderCategoryService;
import com.yelink.dfs.service.task.OrderRelationService;
import com.yelink.dfs.entity.task.OrderCategoryEntity;
import com.yelink.dfs.utils.NacosUtil;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.MaterialSortEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownItemTypeEnum;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.dto.common.config.PushDownFullPathCodeDTO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownItemSelectDTO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownNodeLocationUpdateDTO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownTreeInsertDTO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownTreeUpdateDTO;
import com.yelink.dfscommon.entity.dfs.ActualPushDownConfigDTO;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigOrderTypeEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigValueEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownItemEntity;
import com.yelink.dfscommon.entity.dfs.OrderTypeItemEntity;
import com.yelink.dfscommon.utils.CommonUtils;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.vo.pushdown.AbstractOrderPushDownItemVO;
import com.yelink.dfscommon.vo.pushdown.NodePushDownItemsVO;
import com.yelink.dfscommon.vo.pushdown.OrderPushDownRuleItemVO;
import com.yelink.dfscommon.vo.pushdown.PushDownFlowChartVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author zhenghengqiu
 * @since 2023-04-19 10:48:30
 */
@Slf4j
@Service
public class OrderPushDownConfigServiceImpl extends ServiceImpl<OrderPushDownConfigMapper, OrderPushDownConfigEntity> implements OrderPushDownConfigService {

    @Autowired
    private OrderPushDownConfigValueService orderPushDownConfigValueService;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private OrderPushDownItemService orderPushDownItemService;
    @Resource
    private OrderPushDownConfigOrderTypeService orderPushDownConfigOrderTypeService;
    @Resource
    private OrderTypeItemService orderTypeItemService;
    @Resource
    private OrderRelationService orderRelationService;
    @Resource
    private OrderCategoryService orderCategoryService;

    @Override
    public List<OrderPushDownConfigEntity> getTreeByFullPathCode(PushDownFullPathCodeDTO dto) {
        String parentFullPathCode = dto.getFullPathCode();
        // 查询nacos中已注册的服务，展示对应服务的下推菜单
        List<String> serviceNames = NacosUtil.getServiceNames();
        List<OrderPushDownConfigEntity> list = this.lambdaQuery()
                .eq(StringUtils.isNotBlank(parentFullPathCode), OrderPushDownConfigEntity::getParentFullPathCode, parentFullPathCode)
                .in(!CollectionUtils.isEmpty(serviceNames), OrderPushDownConfigEntity::getServiceName, serviceNames)
                .list();

        // 当 parentFullPathCode 为空时
        if (StringUtils.isBlank(parentFullPathCode)) {
            // 1. 找到所有根节点（parentFullPathCode 为 null 或空字符串）
            List<OrderPushDownConfigEntity> rootNodes = list.stream()
                    .filter(entity -> StringUtils.isBlank(entity.getParentFullPathCode()))
                    .collect(Collectors.toList());

            // 2. 为每个根节点构建完整的子树
            Map<String, List<OrderPushDownConfigEntity>> childrenMap = list.stream()
                    .filter(entity -> StringUtils.isNotBlank(entity.getParentFullPathCode()))
                    .collect(Collectors.groupingBy(OrderPushDownConfigEntity::getParentFullPathCode));

            // 3. 构建树结构
            int level = 1;
            for (OrderPushDownConfigEntity rootNode : rootNodes) {
                rootNode.setLevel(level);
                setChildren(rootNode, childrenMap, level + 1);
            }

            return rootNodes;
        }

        if (StringUtils.isNotBlank(parentFullPathCode)) {
            // 获取最终结果的下推数据，并进行封装
            getFinalPushDownOrder(dto, list);
            OrderPushDownConfigEntity pushDownConfigEntity = this.lambdaQuery().eq(OrderPushDownConfigEntity::getFullPathCode, parentFullPathCode).one();
            if (Objects.isNull(pushDownConfigEntity)) {
                return new ArrayList<>();
            }
            pushDownConfigEntity.setChildren(list);
            return Stream.of(pushDownConfigEntity).collect(Collectors.toList());
        }

        Map<String, List<OrderPushDownConfigEntity>> childrenMap = list.stream().collect(Collectors.groupingBy(OrderPushDownConfigEntity::getParentFullPathCode));
        // 查询根节点
        List<OrderPushDownConfigEntity> resultList = childrenMap.get(parentFullPathCode);

        // 添加空值检查
        if (CollectionUtils.isEmpty(resultList)) {
            return new ArrayList<>();
        }

        int level = 1;
        for (OrderPushDownConfigEntity configEntity : resultList) {
            configEntity.setLevel(level);
            // 查找该节点的子节点
            int childLevel = level + 1;
            setChildren(configEntity, childrenMap, childLevel);
        }
        return resultList;
    }

    /**
     * 当下推规则全关闭的情况下，判断是否隐藏下推单据类型
     */
    private void getFinalPushDownOrder(PushDownFullPathCodeDTO dto, List<OrderPushDownConfigEntity> list) {
        // 当下推规则全关闭的情况下，判断是否隐藏下推单据类型
        if (!dto.getIsHideClosePushDownOrder()) {
            return;
        }
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<String> fullPathCodes = list.stream().map(OrderPushDownConfigEntity::getFullPathCode).collect(Collectors.toList());
        Map<String, List<OrderPushDownItemEntity>> map = orderPushDownItemService.lambdaQuery()
                .in(OrderPushDownItemEntity::getConfigPath, fullPathCodes)
                .eq(OrderPushDownItemEntity::getType, PushDownItemTypeEnum.RULE)
                .list().stream()
                .collect(Collectors.groupingBy(OrderPushDownItemEntity::getConfigPath));
        Iterator<OrderPushDownConfigEntity> iterator = list.iterator();
        while (iterator.hasNext()) {
            OrderPushDownConfigEntity next = iterator.next();
            List<OrderPushDownItemEntity> pushDownItemEntities = map.getOrDefault(next.getFullPathCode(), new ArrayList<>());
            long count = pushDownItemEntities.stream().filter(OrderPushDownItemEntity::getEnable).count();
            if (count == 0) {
                iterator.remove();
            }
        }
    }

    /**
     * 查找该节点的子节点
     */
    private void setChildren(OrderPushDownConfigEntity configEntity, Map<String, List<OrderPushDownConfigEntity>> childrenMap, Integer level) {
        if (configEntity == null) {
            return;
        }
        List<OrderPushDownConfigEntity> children = childrenMap.get(configEntity.getFullPathCode());
        configEntity.setChildren(children);
        if (CollectionUtils.isEmpty(children)) {
            return;
        }
        for (OrderPushDownConfigEntity childrenConfig : children) {
            childrenConfig.setLevel(level);
            int childLevel = level + 1;
            setChildren(childrenConfig, childrenMap, childLevel);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderPushDownConfigEntity updateEntityById(OrderPushDownConfigEntity configEntity) {
        List<OrderPushDownConfigValueEntity> valueList = configEntity.getValueList();
        // 校验数据必须为json格式
        verifyData(valueList);
        this.updateById(configEntity);
        orderPushDownConfigValueService.updateBatchById(valueList);
        //清除缓存
        for (OrderPushDownConfigValueEntity entity : valueList) {
            redisTemplate.delete(RedisKeyPrefix.getBusinessConfigKey(entity.getValueFullPathCode()));
        }
        return configEntity;
    }

    /**
     * 校验数据必须为json格式
     *
     * @param valueList
     */
    @Override
    public void verifyData(List<OrderPushDownConfigValueEntity> valueList) {
        if (CollectionUtils.isEmpty(valueList)) {
            return;
        }
        valueList.forEach(v -> {
            String valueCode = v.getValueCode();
            String valueName = v.getValueName();
            if (JacksonUtil.isNotJSON(v.getParams())) {
                throw new ResponseException(RespCodeEnum.CONFIG_PARAMS_IS_NOT_JSON.fmtDes(valueName, valueCode));
            }
            if (JacksonUtil.isNotJSON(v.getOptionValues())) {
                throw new ResponseException(RespCodeEnum.CONFIG_OPTION_VALUES_IS_NOT_JSON.fmtDes(valueName, valueCode));
            }
            if (JacksonUtil.isNotJSON(v.getValue())) {
                throw new ResponseException(RespCodeEnum.CONFIG_VALUE_IS_NOT_JSON.fmtDes(valueName, valueCode));
            }
        });
    }

    @Override
    public void verifyCode(OrderPushDownConfigEntity configEntity) {
        Long count = this.lambdaQuery().eq(OrderPushDownConfigEntity::getFullPathCode, configEntity.getFullPathCode()).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.CONFIG_CODE_DUPLICATE);
        }
        // 同个父级下不能有相同单据类型编码
        if (StringUtils.isNotBlank(configEntity.getParentFullPathCode())) {
            Long count2 = this.lambdaQuery().eq(OrderPushDownConfigEntity::getParentFullPathCode, configEntity.getParentFullPathCode())
                    .eq(OrderPushDownConfigEntity::getTypeCode, configEntity.getTypeCode()).count();
            if (count2 > 0) {
                throw new ResponseException("同个父级下不能有相同单据类型编码");
            }
        }

        List<OrderPushDownConfigValueEntity> valueList = configEntity.getValueList();
        if (CollectionUtils.isEmpty(valueList)) {
            return;
        }
        valueList.forEach(v -> {
            Long count2 = orderPushDownConfigValueService.lambdaQuery()
                    .eq(OrderPushDownConfigValueEntity::getValueFullPathCode, v.getValueFullPathCode()).count();
            if (count2 > 0) {
                throw new ResponseException(RespCodeEnum.CONFIG_VALUE_CODE_DUPLICATE.fmtDes(v.getValueFullPathCode()));
            }
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderPushDownConfigEntity saveEntity(OrderPushDownConfigEntity configEntity) {
        // 校验编码
        verifyCode(configEntity);
        List<OrderPushDownConfigValueEntity> valueList = configEntity.getValueList();
        // 校验数据必须为json格式
        verifyData(valueList);
        configEntity.setId(null);
        this.save(configEntity);
        if (CollectionUtils.isEmpty(valueList)) {
            return configEntity;
        }
        valueList.forEach(v -> v.setId(null));
        orderPushDownConfigValueService.saveBatch(valueList);
        return configEntity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Integer id) {
        OrderPushDownConfigEntity configEntity = this.getById(id);
        this.removeById(id);
        orderPushDownConfigValueService.lambdaUpdate().eq(OrderPushDownConfigValueEntity::getConfigFullPathCode, configEntity.getFullPathCode()).remove();
    }

    @Override
    public Map<String, String> getValueMap(List<OrderPushDownConfigValueEntity> valueList) {
        return valueList.stream().collect(Collectors.groupingBy(OrderPushDownConfigValueEntity::getValueCode,
                Collectors.collectingAndThen(Collectors.toList(), value -> value.get(0).getValue())));
    }

    @Override
    public <T> T getValueDto(List<OrderPushDownConfigValueEntity> valueList, Class<T> clazz) {
        Map<String, String> valueMap = this.getValueMap(valueList);
        // 属性值赋值给对象
        return CommonUtils.parseObject(valueMap, clazz);
    }

    @Override
    public <T extends FullPathCodeDTO> List<T> getValueDtoList(FullPathCodeDTO dto, Class<T> clazz) {
        Map<String, List<OrderPushDownConfigValueEntity>> keyConfigsMap = orderPushDownConfigValueService.getAllValueList(dto.getFullPathCode())
                .stream().collect(Collectors.groupingBy(OrderPushDownConfigValueEntity::getConfigFullPathCode));
        // 封装返回
        List<T> resultList = new ArrayList<>();
        for (Map.Entry<String, List<OrderPushDownConfigValueEntity>> entry : keyConfigsMap.entrySet()) {
            List<OrderPushDownConfigValueEntity> values = entry.getValue();
            Map<String, String> attributeValueMap = values.stream().collect(Collectors.groupingBy(OrderPushDownConfigValueEntity::getValueCode,
                    Collectors.collectingAndThen(Collectors.toList(), value -> value.get(0).getValue())));
            // 属性值赋值给对象
            T t = CommonUtils.parseObject(attributeValueMap, clazz);
            t.setFullPathCode(entry.getKey());
            resultList.add(t);
        }
        return resultList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTreeNode(PushDownTreeInsertDTO insertDTO) {
        this.saveEntity(
                OrderPushDownConfigEntity.builder()
                        .code(insertDTO.getCode())
                        .name(insertDTO.getName())
                        .fullPathCode(StringUtils.isNotBlank(insertDTO.getParentFullPathCode()) ? insertDTO.getParentFullPathCode() + "." + insertDTO.getCode() : insertDTO.getCode())
                        .parentFullPathCode(insertDTO.getParentFullPathCode())
                        .typeCode(insertDTO.getTypeCode())
                        .appId(insertDTO.getAppId())
                        .url(insertDTO.getUrl())
                        .description(insertDTO.getDescription())
                        .build()
        );
    }

    @Override
    public void updateTreeNode(PushDownTreeUpdateDTO updateDTO) {
        if (StringUtils.isAnyBlank(updateDTO.getTypeCode(), updateDTO.getCode(), updateDTO.getName())) {
            throw new ResponseException("单据类型编码、单据编码、单据名称需要必填");
        }
        this.lambdaUpdate().eq(OrderPushDownConfigEntity::getId, updateDTO.getId())
                .set(OrderPushDownConfigEntity::getTypeCode, updateDTO.getTypeCode())
                .set(OrderPushDownConfigEntity::getCode, updateDTO.getCode())
                .set(OrderPushDownConfigEntity::getName, updateDTO.getName())
                .set(OrderPushDownConfigEntity::getAppId, updateDTO.getAppId())
                .set(OrderPushDownConfigEntity::getUrl, updateDTO.getUrl())
                .update();
    }

    @Override
    public void deleteTreeNode(Integer id) {
        OrderPushDownConfigEntity configEntity = this.getById(id);
        // 删除树结构
        this.removeById(id);
        // 删除item数据及关联的表数据
        List<Integer> itemIds = orderPushDownItemService.lambdaQuery().eq(OrderPushDownItemEntity::getConfigPath, configEntity.getFullPathCode())
                .list().stream()
                .map(OrderPushDownItemEntity::getId)
                .collect(Collectors.toList());
        for (Integer itemId : itemIds) {
            orderPushDownItemService.delete(itemId);
        }
    }

    @Override
    public ActualPushDownConfigDTO getActualPushDownConfigDTO(OrderPushDownRuleItemVO itemVO) {
        ActualPushDownConfigDTO configDTO = getValueDto(itemVO.getValueList(), ActualPushDownConfigDTO.class);
        configDTO.setEnable(itemVO.getEnable());
        return configDTO;
    }

    /**
     * 获取下推规则配置
     */
    @Override
    public OrderPushDownRuleItemVO getPushDownInfo(Integer itemId) {
        // 获取下推规则详情
        OrderPushDownRuleItemVO itemVO = JacksonUtil.convertObject(orderPushDownItemService.getDetail(itemId), OrderPushDownRuleItemVO.class);
        if (Objects.isNull(itemVO)) {
            throw new ResponseException("下推规则不存在，请确认");
        }
        return itemVO;
    }

    /**
     * 获取下推规则配置项
     */
    @Override
    public ActualPushDownConfigDTO getPushDownConfig(Integer itemId) {
        // 获取下推规则详情
        OrderPushDownRuleItemVO itemVO = JacksonUtil.convertObject(orderPushDownItemService.getDetail(itemId), OrderPushDownRuleItemVO.class);
        if (Objects.isNull(itemVO)) {
            throw new ResponseException("下推规则不存在，请确认");
        }
        return this.getActualPushDownConfigDTO(itemVO);
    }

    @Override
    public boolean isNeedFilter(ActualPushDownConfigDTO pushDownConfig, MaterialEntity materialEntity) {
        if (Objects.isNull(materialEntity)) {
            return true;
        }
        // 是否过滤委外品
        Boolean enableFilterOutsourcing = pushDownConfig.getEnableFilterOutsourcing();
        // 是否过滤采购品
        Boolean enableFilterPurchase = pushDownConfig.getEnableFilterPurchase();
        // 是否过滤生产品
        Boolean enableFilterProduct = pushDownConfig.getEnableFilterProduct();
        // 物料类型过滤
        List<Integer> filterMaterialTypes = pushDownConfig.getFilterMaterialTypes();
        // 需要过滤的物料分类
        List<String> filterMaterialSorts = pushDownConfig.getFilterMaterialSorts();
        if (!CollectionUtils.isEmpty(filterMaterialSorts)) {
            if (filterMaterialSorts.contains(MaterialSortEnum.OUTSOURCING.getCode())) {
                // 过滤委外品
                enableFilterOutsourcing = true;
            }
            if (filterMaterialSorts.contains(MaterialSortEnum.PURCHASE.getCode())) {
                // 过滤采购品
                enableFilterPurchase = true;
            }
            if (filterMaterialSorts.contains(MaterialSortEnum.PRODUCT.getCode())) {
                // 过滤生产品
                enableFilterProduct = true;
            }
        }

        // 是否过滤委外品
        boolean isFilterOutsourcing = Objects.nonNull(enableFilterOutsourcing) && enableFilterOutsourcing && MaterialSortEnum.OUTSOURCING.getCode().equals(materialEntity.getSort());
        // 是否过滤采购品
        boolean isFilterPurchase = Objects.nonNull(enableFilterPurchase) && enableFilterPurchase && MaterialSortEnum.PURCHASE.getCode().equals(materialEntity.getSort());
        // 是否过滤生产品
        boolean isFilterProduct = Objects.nonNull(enableFilterProduct) && enableFilterProduct && MaterialSortEnum.PRODUCT.getCode().equals(materialEntity.getSort());
        // 物料类型过滤
        boolean isFilterMaterialType = !CollectionUtils.isEmpty(filterMaterialTypes) && filterMaterialTypes.contains(materialEntity.getType());

        return isFilterOutsourcing || isFilterProduct || isFilterMaterialType || isFilterPurchase;
    }

    @Override
    public PushDownFlowChartVO getFlowChart() {
        // 1. 查询所有单据关系（上下游链路）
        List<OrderRelationEntity> allRelations = orderRelationService.list();
        if (CollectionUtils.isEmpty(allRelations)) {
            return PushDownFlowChartVO.builder().nodes(Collections.emptyList()).lines(Collections.emptyList()).build();
        }

        // 2. 收集所有涉及的单据类型编码（upstream和downstream）
        Set<String> allOrderCategories = new HashSet<>();
        for (OrderRelationEntity relation : allRelations) {
            allOrderCategories.add(relation.getUpstreamOrderCategory());
            allOrderCategories.add(relation.getDownstreamOrderCategory());
        }

        // 3. 查询所有配置节点，通过type_code关联
        List<OrderPushDownConfigEntity> allConfigs = this.lambdaQuery()
                .in(OrderPushDownConfigEntity::getTypeCode, allOrderCategories)
                .list();
        // 构建typeCode到配置的映射（一个typeCode可能对应多个配置，取第一个作为主节点信息）
        Map<String, OrderPushDownConfigEntity> configByTypeCode = allConfigs.stream()
                .collect(Collectors.toMap(
                        OrderPushDownConfigEntity::getTypeCode,
                        config -> config,
                        (v1, v2) -> v1
                ));

        // 4. 查询关联的单据类型
        List<OrderPushDownConfigOrderTypeEntity> orderTypeRelations = orderPushDownConfigOrderTypeService
                .getByConfigFullPathCodes(allConfigs.stream().map(OrderPushDownConfigEntity::getFullPathCode).toList());
        Map<String, List<OrderPushDownConfigOrderTypeEntity>> orderTypeMapByTypeCode = new HashMap<>();
        for (OrderPushDownConfigEntity config : allConfigs) {
            String typeCode = config.getTypeCode();
            if (StringUtils.isNotBlank(typeCode)) {
                List<OrderPushDownConfigOrderTypeEntity> filtered = orderTypeRelations.stream()
                        .filter(r -> r.getConfigFullPathCode().equals(config.getFullPathCode()))
                        .toList();
                orderTypeMapByTypeCode.computeIfAbsent(typeCode, k -> new ArrayList<>()).addAll(filtered);
            }
        }

        // 5. 查询单据类型名称
        Set<String> orderTypeCodes = orderTypeRelations.stream()
                .map(OrderPushDownConfigOrderTypeEntity::getOrderTypeCode)
                .collect(Collectors.toSet());
        Map<String, OrderTypeItemEntity> orderTypeItemMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(orderTypeCodes)) {
            List<OrderTypeItemEntity> orderTypeItems = orderTypeItemService.lambdaQuery()
                    .in(OrderTypeItemEntity::getCode, orderTypeCodes)
                    .list();
            orderTypeItemMap = orderTypeItems.stream()
                    .collect(Collectors.toMap(
                            item -> item.getBusinessTypeCode() + "_" + item.getCode(),
                            item -> item,
                            (v1, v2) -> v1
                    ));
        }

        // 6. 查询OrderCategoryEntity，获取isShow和下推流程图位置信息
        Map<String, OrderCategoryEntity> orderCategoryMap = new HashMap<>();
        if (CollUtil.isNotEmpty(allOrderCategories)) {
            List<OrderCategoryEntity> orderCategories = orderCategoryService.lambdaQuery()
                    .in(OrderCategoryEntity::getOrderCategory, allOrderCategories)
                    .list();
            for (OrderCategoryEntity category : orderCategories) {
                orderCategoryMap.put(category.getOrderCategory(), category);
            }
        }

        // 7. 构建节点数据（基于单据类型编码去重）
        List<PushDownFlowChartVO.NodeData> nodes = new ArrayList<>();
        Map<String, OrderTypeItemEntity> finalOrderTypeItemMap = orderTypeItemMap;
        for (String orderCategory : allOrderCategories) {
            OrderCategoryEntity categoryEntity = orderCategoryMap.get(orderCategory);
//            if (Objects.isNull(categoryEntity)) {
//                continue;
//            }
            // 从OrderRelation获取名称
            String nodeName = allRelations.stream()
                    .filter(r -> orderCategory.equals(r.getUpstreamOrderCategory()))
                    .map(OrderRelationEntity::getUpstreamOrderName)
                    .findFirst()
                    .orElseGet(() -> allRelations.stream()
                            .filter(r -> orderCategory.equals(r.getDownstreamOrderCategory()))
                            .map(OrderRelationEntity::getDownstreamOrderName)
                            .findFirst()
                            .orElse(orderCategory));

            // 构建单据类型列表
            List<PushDownFlowChartVO.OrderTypeItem> orderTypeList = new ArrayList<>();
            List<OrderPushDownConfigOrderTypeEntity> relations = orderTypeMapByTypeCode.getOrDefault(orderCategory, Collections.emptyList());
            for (OrderPushDownConfigOrderTypeEntity relation : relations) {
                String key = relation.getBusinessTypeCode() + "_" + relation.getOrderTypeCode();
                OrderTypeItemEntity orderTypeItem = finalOrderTypeItemMap.get(key);
                String orderTypeName = orderTypeItem != null ? orderTypeItem.getName() : relation.getOrderTypeCode();
                orderTypeList.add(PushDownFlowChartVO.OrderTypeItem.builder()
                        .name(orderTypeName)
                        .code(relation.getOrderTypeCode())
                        .businessTypeCode(relation.getBusinessTypeCode())
                        .build());
            }

            // 判断hasConfig：使用OrderCategoryEntity的isShow字段
            boolean hasConfig = categoryEntity != null && Boolean.TRUE.equals(categoryEntity.getIsShow());

            // 获取下推流程图坐标（从OrderCategoryEntity获取）
            Double locationX = categoryEntity != null ? categoryEntity.getPushDownLocationX() : null;
            Double locationY = categoryEntity != null ? categoryEntity.getPushDownLocationY() : null;

            PushDownFlowChartVO.NodeData nodeData = PushDownFlowChartVO.NodeData.builder()
                    .id(orderCategory)
                    .data(PushDownFlowChartVO.NodeDataDetail.builder()
                            .title(nodeName)
                            .list(orderTypeList)
                            .build())
                    .hasConfig(hasConfig)
                    .x(locationX)
                    .y(locationY)
                    .build();
            nodes.add(nodeData);
        }

        // 8. 构建连线数据（基于OrderRelation的上下游关系）
        List<PushDownFlowChartVO.NodeLine> lines = new ArrayList<>();
        for (OrderRelationEntity relation : allRelations) {
            PushDownFlowChartVO.NodeLine line = PushDownFlowChartVO.NodeLine.builder()
                    .source(PushDownFlowChartVO.NodeCell.builder()
                            .cell(relation.getUpstreamOrderCategory())
                            .build())
                    .target(PushDownFlowChartVO.NodeCell.builder()
                            .cell(relation.getDownstreamOrderCategory())
                            .build())
                    .build();
            lines.add(line);
        }

        return PushDownFlowChartVO.builder()
                .nodes(nodes)
                .lines(lines)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateNodeLocations(PushDownNodeLocationUpdateDTO updateDTO) {
        if (updateDTO == null || CollectionUtils.isEmpty(updateDTO.getNodes())) {
            return;
        }

        for (PushDownNodeLocationUpdateDTO.NodeLocation nodeLocation : updateDTO.getNodes()) {
            if (StringUtils.isBlank(nodeLocation.getId())) {
                continue;
            }
            // 更新OrderCategoryEntity的下推流程图位置信息
            orderCategoryService.lambdaUpdate()
                    .eq(OrderCategoryEntity::getOrderCategory, nodeLocation.getId())
                    .set(OrderCategoryEntity::getPushDownLocationX, nodeLocation.getX())
                    .set(OrderCategoryEntity::getPushDownLocationY, nodeLocation.getY())
                    .update();
        }
    }

    @Override
    public List<NodePushDownItemsVO> getNodePushDownItems(String orderCategory) {
        if (StringUtils.isBlank(orderCategory)) {
            return Collections.emptyList();
        }

        // 1. 根据orderCategory查询下游节点
        List<OrderRelationEntity> downstreamRelations = orderRelationService.lambdaQuery()
                .eq(OrderRelationEntity::getUpstreamOrderCategory, orderCategory)
                .list();

        if (CollectionUtils.isEmpty(downstreamRelations)) {
            return Collections.emptyList();
        }

        // 2. 获取上游单据类型对应的fullPathCode列表（作为下游配置的parentFullPathCode）
        List<OrderPushDownConfigEntity> upstreamConfigs = this.lambdaQuery()
                .eq(OrderPushDownConfigEntity::getTypeCode, orderCategory)
                .list();
        List<String> upstreamFullPathCodes = upstreamConfigs.stream()
                .map(OrderPushDownConfigEntity::getFullPathCode)
                .distinct()
                .toList();

        // 3. 获取下游节点的orderCategory列表
        List<String> downstreamCategories = downstreamRelations.stream()
                .map(OrderRelationEntity::getDownstreamOrderCategory)
                .distinct()
                .toList();

        // 4. 通过typeCode和parentFullPathCode找到对应的下推配置
        List<OrderPushDownConfigEntity> configs = Collections.emptyList();
        if (CollUtil.isNotEmpty(upstreamFullPathCodes)) {
            configs = this.lambdaQuery()
                    .in(OrderPushDownConfigEntity::getTypeCode, downstreamCategories)
                    .in(OrderPushDownConfigEntity::getParentFullPathCode, upstreamFullPathCodes)
                    .list();
        }

        // 构建typeCode到fullPathCode列表的映射
        Map<String, List<String>> typeCodeToFullPathCodes = configs.stream()
                .collect(Collectors.groupingBy(
                        OrderPushDownConfigEntity::getTypeCode,
                        Collectors.mapping(OrderPushDownConfigEntity::getFullPathCode, Collectors.toList())
                ));

        // 5. 获取上游单据名称
        String upstreamOrderName = downstreamRelations.stream()
                .map(OrderRelationEntity::getUpstreamOrderName)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);

        // 6. 组装返回数据，使用getPage获取带showName的详细数据
        List<NodePushDownItemsVO> result = new ArrayList<>();
        for (OrderRelationEntity relation : downstreamRelations) {
            String downstreamCategory = relation.getDownstreamOrderCategory();
            List<String> fullPathCodes = typeCodeToFullPathCodes.getOrDefault(downstreamCategory, Collections.emptyList());

            // 遍历所有fullPathCode，找到存在下推规则的那个
            String matchedFullPathCode = null;
            List<AbstractOrderPushDownItemVO> ruleItems = new ArrayList<>();
            List<AbstractOrderPushDownItemVO> writeBackItems = new ArrayList<>();
            List<AbstractOrderPushDownItemVO> verifyItems = new ArrayList<>();
            for (String fullPathCode : fullPathCodes) {
                List<AbstractOrderPushDownItemVO> rules = getItemsByType(fullPathCode, PushDownItemTypeEnum.RULE);
                List<AbstractOrderPushDownItemVO> writeBacks = getItemsByType(fullPathCode, PushDownItemTypeEnum.WRITE_BACK);
                List<AbstractOrderPushDownItemVO> verifies = getItemsByType(fullPathCode, PushDownItemTypeEnum.VERIFY);
                // 如果该fullPathCode存在任意类型的下推规则，则使用该fullPathCode
                if (CollUtil.isNotEmpty(rules) || CollUtil.isNotEmpty(writeBacks) || CollUtil.isNotEmpty(verifies)) {
                    matchedFullPathCode = fullPathCode;
                    ruleItems = rules;
                    writeBackItems = writeBacks;
                    verifyItems = verifies;
                    break;
                }
            }

            NodePushDownItemsVO vo = NodePushDownItemsVO.builder()
                    .upstreamOrderCategory(orderCategory)
                    .upstreamOrderName(upstreamOrderName)
                    .downstreamOrderCategory(downstreamCategory)
                    .downstreamOrderName(relation.getDownstreamOrderName())
                    .fullPathCode(matchedFullPathCode)
                    .ruleItems(ruleItems)
                    .writeBackItems(writeBackItems)
                    .verifyItems(verifyItems)
                    .build();
            result.add(vo);
        }

        return result;
    }

    /**
     * 通过fullPathCode和类型获取下推配置项（带showName）
     *
     * @param fullPathCode 配置路径
     * @param type         类型
     * @return 下推配置项列表
     */
    private List<AbstractOrderPushDownItemVO> getItemsByType(String fullPathCode, PushDownItemTypeEnum type) {
        if (StringUtils.isBlank(fullPathCode)) {
            return Collections.emptyList();
        }
        PushDownItemSelectDTO selectDTO = PushDownItemSelectDTO.builder()
                .configPath(fullPathCode)
                .type(type)
                .build();
        Page<AbstractOrderPushDownItemVO> page = orderPushDownItemService.getPage(selectDTO);
        return page.getRecords();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void togglePushDownRules(String orderCategory, Boolean enable) {
        if (StringUtils.isBlank(orderCategory) || enable == null) {
            return;
        }

        if (enable) {
            // 开启时：只将isShow设为false，下推规则不变
            orderCategoryService.lambdaUpdate()
                    .eq(OrderCategoryEntity::getOrderCategory, orderCategory)
                    .set(OrderCategoryEntity::getIsShow, true)
                    .update();
        } else {
            // 关闭时：关闭所有相关下推规则，isShow设为true
            disablePushDownRulesInternal(orderCategory);
        }
    }

    /**
     * 内部方法：关闭单据大类的所有相关下推规则
     *
     * @param orderCategory 单据类型编码
     */
    private void disablePushDownRulesInternal(String orderCategory) {
        // 收集所有需要关闭的fullPathCode
        List<String> allFullPathCodesToDisable = new ArrayList<>();

        // ========== 第一部分：关闭该单据大类推给别人的下推规则 ==========
        // 1. 根据orderCategory查询下游节点
        List<OrderRelationEntity> downstreamRelations = orderRelationService.lambdaQuery()
                .eq(OrderRelationEntity::getUpstreamOrderCategory, orderCategory)
                .list();

        if (CollUtil.isNotEmpty(downstreamRelations)) {
            // 2. 获取该单据类型对应的fullPathCode列表（作为下游配置的parentFullPathCode）
            List<OrderPushDownConfigEntity> currentConfigs = this.lambdaQuery()
                    .eq(OrderPushDownConfigEntity::getTypeCode, orderCategory)
                    .list();
            List<String> currentFullPathCodes = currentConfigs.stream()
                    .map(OrderPushDownConfigEntity::getFullPathCode)
                    .distinct()
                    .toList();

            if (CollUtil.isNotEmpty(currentFullPathCodes)) {
                // 3. 获取下游节点的orderCategory列表
                List<String> downstreamCategories = downstreamRelations.stream()
                        .map(OrderRelationEntity::getDownstreamOrderCategory)
                        .distinct()
                        .toList();

                // 4. 通过typeCode和parentFullPathCode找到下游的下推配置
                List<OrderPushDownConfigEntity> downstreamConfigs = this.lambdaQuery()
                        .in(OrderPushDownConfigEntity::getTypeCode, downstreamCategories)
                        .in(OrderPushDownConfigEntity::getParentFullPathCode, currentFullPathCodes)
                        .list();

                // 5. 收集下游的fullPathCode
                List<String> downstreamFullPathCodes = downstreamConfigs.stream()
                        .map(OrderPushDownConfigEntity::getFullPathCode)
                        .distinct()
                        .toList();
                allFullPathCodesToDisable.addAll(downstreamFullPathCodes);
            }
        }

        // ========== 第二部分：关闭别人推给该单据大类的下推规则 ==========
        // 6. 根据orderCategory查询上游节点
        List<OrderRelationEntity> upstreamRelations = orderRelationService.lambdaQuery()
                .eq(OrderRelationEntity::getDownstreamOrderCategory, orderCategory)
                .list();

        if (CollUtil.isNotEmpty(upstreamRelations)) {
            // 7. 获取上游节点的orderCategory列表
            List<String> upstreamCategories = upstreamRelations.stream()
                    .map(OrderRelationEntity::getUpstreamOrderCategory)
                    .distinct()
                    .toList();

            // 8. 获取上游单据类型对应的fullPathCode列表
            List<OrderPushDownConfigEntity> upstreamConfigs = this.lambdaQuery()
                    .in(OrderPushDownConfigEntity::getTypeCode, upstreamCategories)
                    .list();
            List<String> upstreamFullPathCodes = upstreamConfigs.stream()
                    .map(OrderPushDownConfigEntity::getFullPathCode)
                    .distinct()
                    .toList();

            if (CollUtil.isNotEmpty(upstreamFullPathCodes)) {
                // 9. 找到该单据类型作为下游的配置（parentFullPathCode为上游的fullPathCode）
                List<OrderPushDownConfigEntity> currentAsDownstreamConfigs = this.lambdaQuery()
                        .eq(OrderPushDownConfigEntity::getTypeCode, orderCategory)
                        .in(OrderPushDownConfigEntity::getParentFullPathCode, upstreamFullPathCodes)
                        .list();

                // 10. 收集该单据类型作为下游时的fullPathCode
                List<String> currentAsDownstreamFullPathCodes = currentAsDownstreamConfigs.stream()
                        .map(OrderPushDownConfigEntity::getFullPathCode)
                        .distinct()
                        .toList();
                allFullPathCodesToDisable.addAll(currentAsDownstreamFullPathCodes);
            }
        }

        // ========== 第三部分：批量关闭下推规则并更新isShow ==========
        // 11. 批量关闭所有涉及的下推规则
        if (CollUtil.isNotEmpty(allFullPathCodesToDisable)) {
            List<String> distinctFullPathCodes = allFullPathCodesToDisable.stream().distinct().toList();
            orderPushDownItemService.lambdaUpdate()
                    .in(OrderPushDownItemEntity::getConfigPath, distinctFullPathCodes)
                    .set(OrderPushDownItemEntity::getEnable, false)
                    .update();
        }

        // 12. 将原单据类型的isShow字段改为false（上游单据类型的isShow不变）
        orderCategoryService.lambdaUpdate()
                .eq(OrderCategoryEntity::getOrderCategory, orderCategory)
                .set(OrderCategoryEntity::getIsShow, false)
                .update();
    }

    @Override
    public NodePushDownItemsVO getPushDownRulesByOrderTypes(String upstreamOrderCategory, String downstreamOrderCategory) {
        if (StringUtils.isBlank(upstreamOrderCategory) || StringUtils.isBlank(downstreamOrderCategory)) {
            return null;
        }

        // 1. 获取上游单据类型对应的fullPathCode列表（作为下游配置的parentFullPathCode）
        List<OrderPushDownConfigEntity> upstreamConfigs = this.lambdaQuery()
                .eq(OrderPushDownConfigEntity::getTypeCode, upstreamOrderCategory)
                .list();
        List<String> upstreamFullPathCodes = upstreamConfigs.stream()
                .map(OrderPushDownConfigEntity::getFullPathCode)
                .distinct()
                .toList();

        if (CollUtil.isEmpty(upstreamFullPathCodes)) {
            return null;
        }

        // 2. 通过typeCode和parentFullPathCode找到对应的下推配置
        List<OrderPushDownConfigEntity> configs = this.lambdaQuery()
                .eq(OrderPushDownConfigEntity::getTypeCode, downstreamOrderCategory)
                .in(OrderPushDownConfigEntity::getParentFullPathCode, upstreamFullPathCodes)
                .list();

        if (CollUtil.isEmpty(configs)) {
            return null;
        }

        // 3. 获取fullPathCode列表
        List<String> fullPathCodes = configs.stream()
                .map(OrderPushDownConfigEntity::getFullPathCode)
                .distinct()
                .toList();

        // 4. 遍历所有fullPathCode，找到存在下推规则的那个
        String matchedFullPathCode = null;
        List<AbstractOrderPushDownItemVO> ruleItems = new ArrayList<>();
        List<AbstractOrderPushDownItemVO> writeBackItems = new ArrayList<>();
        List<AbstractOrderPushDownItemVO> verifyItems = new ArrayList<>();
        for (String fullPathCode : fullPathCodes) {
            List<AbstractOrderPushDownItemVO> rules = getItemsByType(fullPathCode, PushDownItemTypeEnum.RULE);
            List<AbstractOrderPushDownItemVO> writeBacks = getItemsByType(fullPathCode, PushDownItemTypeEnum.WRITE_BACK);
            List<AbstractOrderPushDownItemVO> verifies = getItemsByType(fullPathCode, PushDownItemTypeEnum.VERIFY);
            // 如果该fullPathCode存在任意类型的下推规则，则使用该fullPathCode
            if (CollUtil.isNotEmpty(rules) || CollUtil.isNotEmpty(writeBacks) || CollUtil.isNotEmpty(verifies)) {
                matchedFullPathCode = fullPathCode;
                ruleItems = rules;
                writeBackItems = writeBacks;
                verifyItems = verifies;
                break;
            }
        }

        // 5. 获取上下游单据名称
        OrderRelationEntity relation = orderRelationService.lambdaQuery()
                .eq(OrderRelationEntity::getUpstreamOrderCategory, upstreamOrderCategory)
                .eq(OrderRelationEntity::getDownstreamOrderCategory, downstreamOrderCategory)
                .one();

        String upstreamOrderName = relation != null ? relation.getUpstreamOrderName() : null;
        String downstreamOrderName = relation != null ? relation.getDownstreamOrderName() : null;

        // 6. 组装返回数据
        return NodePushDownItemsVO.builder()
                .upstreamOrderCategory(upstreamOrderCategory)
                .upstreamOrderName(upstreamOrderName)
                .downstreamOrderCategory(downstreamOrderCategory)
                .downstreamOrderName(downstreamOrderName)
                .fullPathCode(matchedFullPathCode)
                .ruleItems(ruleItems)
                .writeBackItems(writeBackItems)
                .verifyItems(verifyItems)
                .build();
    }
}

