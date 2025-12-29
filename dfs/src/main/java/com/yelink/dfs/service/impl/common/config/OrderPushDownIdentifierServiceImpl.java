package com.yelink.dfs.service.impl.common.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.common.config.dto.PushDownIdentifierConfDTO;
import com.yelink.dfs.mapper.common.config.OrderPushDownIdentifierMapper;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfs.service.common.config.OrderPushDownConfigService;
import com.yelink.dfs.service.common.config.OrderPushDownIdentifierService;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownIdentifierStateEnum;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.dto.common.config.PushDownFullPathCodeDTO;
import com.yelink.dfscommon.dto.dfs.PushDownIdentifierInfoDTO;
import com.yelink.dfscommon.dto.dfs.PushDownIdentifierTreeDTO;
import com.yelink.dfscommon.dto.query.PushDownQueryDTO;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownIdentifierEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 单据下推标识服务实现类
 *
 * @author makejava
 */
@Slf4j
@Service
public class OrderPushDownIdentifierServiceImpl extends ServiceImpl<OrderPushDownIdentifierMapper, OrderPushDownIdentifierEntity> implements OrderPushDownIdentifierService {

    @Resource
    private OrderPushDownConfigService orderPushDownConfigService;
    @Resource
    private BusinessConfigService businessConfigService;

    @Override
    public List<OrderPushDownIdentifierEntity> getByOrderTypeAndMaterialId(String orderType, String orderMaterialId) {
        if (StringUtils.isBlank(orderType) || StringUtils.isBlank(orderMaterialId)) {
            return null;
        }
        
        LambdaQueryWrapper<OrderPushDownIdentifierEntity> wrapper = Wrappers.lambdaQuery(OrderPushDownIdentifierEntity.class)
                .eq(OrderPushDownIdentifierEntity::getOrderType, orderType)
                .eq(OrderPushDownIdentifierEntity::getOrderMaterialId, orderMaterialId);
        
        return this.list(wrapper);
    }

    @Override
    public OrderPushDownIdentifierEntity getByOrderTypeAndMaterialIdAndBatch(String orderType, String orderMaterialId, String targetOrderType, String batchNumber) {
        if (StringUtils.isBlank(orderType) || StringUtils.isBlank(orderMaterialId)) {
            return null;
        }

        LambdaQueryWrapper<OrderPushDownIdentifierEntity> wrapper = Wrappers.lambdaQuery(OrderPushDownIdentifierEntity.class)
                .eq(OrderPushDownIdentifierEntity::getOrderType, orderType)
                .eq(OrderPushDownIdentifierEntity::getTargetOrderType, targetOrderType)
                .eq(OrderPushDownIdentifierEntity::getOrderMaterialId, orderMaterialId);

        if (StringUtils.isNotBlank(batchNumber)) {
            wrapper.eq(OrderPushDownIdentifierEntity::getBatchNumber, batchNumber);
        }

        return this.getOne(wrapper);
    }

    @Override
    public List<OrderPushDownIdentifierEntity> getByState(String state) {
        if (StringUtils.isBlank(state)) {
            return null;
        }

        LambdaQueryWrapper<OrderPushDownIdentifierEntity> wrapper = Wrappers.lambdaQuery(OrderPushDownIdentifierEntity.class)
                .eq(OrderPushDownIdentifierEntity::getState, state);

        return this.list(wrapper);
    }

    @Override
    public List<OrderPushDownIdentifierEntity> getByStateEnum(PushDownIdentifierStateEnum stateEnum) {
        if (stateEnum == null) {
            return null;
        }

        return this.getByState(stateEnum.getCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAddIdentifier(List<OrderPushDownIdentifierEntity> entities) {
        if (CollectionUtils.isEmpty(entities)) {
            return;
        }
        
        this.saveBatch(entities);
        log.info("批量新增下推标识成功，数量：{}", entities.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateIdentifier(List<OrderPushDownIdentifierEntity> entities) {
        if (CollectionUtils.isEmpty(entities)) {
            return;
        }
        
        this.updateBatchById(entities);
        log.info("批量更新下推标识成功，数量：{}", entities.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByOrderTypeAndMaterialId(String orderType, String orderMaterialId) {
        if (StringUtils.isBlank(orderType) || StringUtils.isBlank(orderMaterialId)) {
            return;
        }
        
        LambdaQueryWrapper<OrderPushDownIdentifierEntity> wrapper = Wrappers.lambdaQuery(OrderPushDownIdentifierEntity.class)
                .eq(OrderPushDownIdentifierEntity::getOrderType, orderType)
                .eq(OrderPushDownIdentifierEntity::getOrderMaterialId, orderMaterialId);
        
        this.remove(wrapper);
        log.info("删除下推标识成功，源单据类型：{}，物料行id：{}", orderType, orderMaterialId);
    }

    @Override
    public List<PushDownIdentifierInfoDTO> getPushDownIdentifierInfos(String orderType, String orderMaterialId) {
        if (StringUtils.isBlank(orderType) || StringUtils.isBlank(orderMaterialId)) {
            return new ArrayList<>();
        }

        List<OrderPushDownIdentifierEntity> identifiers = this.getByOrderTypeAndMaterialId(orderType, orderMaterialId);
        if (CollectionUtils.isEmpty(identifiers)) {
            return new ArrayList<>();
        }
        // 获取软件参数配置，告诉前端下推标识对应的颜色
        FullPathCodeDTO dto = FullPathCodeDTO.builder()
                .fullPathCode(ConfigConstant.PUSH_DOWN_IDENTIFIER_CONF).build();
        PushDownIdentifierConfDTO config = businessConfigService.getValueDto(dto, PushDownIdentifierConfDTO.class);

        return identifiers.stream().map(identifier -> {
            // 根据下推状态获取对应的中文名称
            String identifierName = getStateDisplayName(identifier.getState(), identifier.getTargetOrderType());

            // 根据下推状态获取对应的颜色
            String color = getColorByState(identifier.getState(), config);

            return PushDownIdentifierInfoDTO.builder()
                    .identifierName(identifierName)
                    .targetOrderType(identifier.getTargetOrderType())
                    .state(identifier.getState())
                    .color(color)
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, List<PushDownIdentifierInfoDTO>> batchGetPushDownIdentifierInfos(String orderType, List<String> orderMaterialIds, String pushDownFullPathCode) {
        if (StringUtils.isBlank(orderType) || CollectionUtils.isEmpty(orderMaterialIds)) {
            return new HashMap<>();
        }

        // 批量查询下推标识实体
        LambdaQueryWrapper<OrderPushDownIdentifierEntity> wrapper = Wrappers.lambdaQuery(OrderPushDownIdentifierEntity.class)
                .eq(OrderPushDownIdentifierEntity::getOrderType, orderType)
                .in(OrderPushDownIdentifierEntity::getOrderMaterialId, orderMaterialIds);

        List<OrderPushDownIdentifierEntity> identifiers = this.list(wrapper);
        if (CollectionUtils.isEmpty(identifiers)) {
            // 返回空的map，每个物料ID对应空列表
            Map<String, List<PushDownIdentifierInfoDTO>> result = new HashMap<>();
            for (String materialId : orderMaterialIds) {
                result.put(materialId, new ArrayList<>());
            }
            return result;
        }

        // 获取软件参数配置，告诉前端下推标识对应的颜色
        FullPathCodeDTO dto = FullPathCodeDTO.builder()
                .fullPathCode(ConfigConstant.PUSH_DOWN_IDENTIFIER_CONF).build();
        PushDownIdentifierConfDTO config = businessConfigService.getValueDto(dto, PushDownIdentifierConfDTO.class);

        // 获取配置树,拿到能够下推的目标单据类型，如果没返回则代表不需要展示对应的下推标识
        List<OrderPushDownConfigEntity> configs = orderPushDownConfigService.getTreeByFullPathCode(PushDownFullPathCodeDTO.builder()
                        .fullPathCode(pushDownFullPathCode)
                        .isHideClosePushDownOrder(true)
                .build());

        // 如果配置树为空，说明没有可下推的目标单据类型，返回空的结果
        if (CollectionUtils.isEmpty(configs)) {
            Map<String, List<PushDownIdentifierInfoDTO>> result = new HashMap<>();
            for (String materialId : orderMaterialIds) {
                result.put(materialId, new ArrayList<>());
            }
            return result;
        }

        // 从配置树中提取所有可下推的目标单据类型编码
        List<String> availableTargetOrderTypes = new ArrayList<>();
        for (OrderPushDownConfigEntity pushDownConfigEntity : configs) {
            if (CollectionUtils.isNotEmpty(pushDownConfigEntity.getChildren())) {
                for (OrderPushDownConfigEntity child : pushDownConfigEntity.getChildren()) {
                    if (StringUtils.isNotBlank(child.getCode())) {
                        availableTargetOrderTypes.add(child.getCode());
                    }
                }
            }
        }

        // 如果没有可用的目标单据类型，返回空结果
        if (CollectionUtils.isEmpty(availableTargetOrderTypes)) {
            Map<String, List<PushDownIdentifierInfoDTO>> result = new HashMap<>();
            for (String materialId : orderMaterialIds) {
                result.put(materialId, new ArrayList<>());
            }
            return result;
        }

        // 按物料ID分组
        Map<String, List<OrderPushDownIdentifierEntity>> groupedIdentifiers = identifiers.stream()
                .collect(Collectors.groupingBy(OrderPushDownIdentifierEntity::getOrderMaterialId));

        // 转换为DTO并构建结果map
        Map<String, List<PushDownIdentifierInfoDTO>> result = new HashMap<>();
        for (String materialId : orderMaterialIds) {
            List<OrderPushDownIdentifierEntity> materialIdentifiers = groupedIdentifiers.getOrDefault(materialId, new ArrayList<>());

            // 过滤出只有在配置树中存在的目标单据类型的下推标识
            List<PushDownIdentifierInfoDTO> identifierInfos = materialIdentifiers.stream()
                    .filter(identifier -> availableTargetOrderTypes.contains(identifier.getTargetOrderType()))
                    .map(identifier -> {
                        // 根据下推状态获取对应的中文名称
                        String identifierName = getStateDisplayName(identifier.getState(), identifier.getTargetOrderType());

                        // 根据下推状态获取对应的颜色
                        String color = getColorByState(identifier.getState(), config);

                        return PushDownIdentifierInfoDTO.builder()
                                .identifierName(identifierName)
                                .targetOrderType(identifier.getTargetOrderType())
                                .state(identifier.getState())
                                .color(color)
                                .build();
                    }).collect(Collectors.toList());

            result.put(materialId, identifierInfos);
        }

        return result;
    }

    /**
     * 获取下推状态的显示名称
     */
    private String getStateDisplayName(String state, String targetOrderType) {
        String stateName = PushDownIdentifierStateEnum.getNameByCode(state);

        // 可以根据目标单据类型添加更具体的描述
        String targetTypeName = getTargetOrderTypeName(targetOrderType);
        return targetTypeName + "-" + stateName;
    }

    /**
     * 获取目标单据类型的中文名称
     */
    private String getTargetOrderTypeName(String targetOrderType) {
        String typeName = OrderNumTypeEnum.getNameByCode(targetOrderType);
        return StringUtils.isNotBlank(typeName) ? typeName : targetOrderType;
    }

    /**
     * 根据下推状态获取对应的颜色
     *
     * @param state  下推状态
     * @param config 下推标识配置
     * @return 颜色值
     */
    private String getColorByState(String state, PushDownIdentifierConfDTO config) {
        if (config == null || StringUtils.isBlank(state)) {
            return null;
        }

        // 使用枚举常量进行比较，提高代码质量
        if (PushDownIdentifierStateEnum.NO_PUSH_DOWN.getCode().equals(state)) {
            return config.getNoPushDown();
        } else if (PushDownIdentifierStateEnum.PART_PUSH_DOWN.getCode().equals(state)) {
            return config.getPartPushDown();
        } else if (PushDownIdentifierStateEnum.ALL_PUSH_DOWN.getCode().equals(state)) {
            return config.getAllPushDown();
        } else {
            return null;
        }
    }

    @Override
    public List<PushDownIdentifierTreeDTO> getPushDownIdentifierTree(PushDownFullPathCodeDTO dto) {
        if (dto == null || StringUtils.isBlank(dto.getFullPathCode())) {
            return new ArrayList<>();
        }

        // 获取配置树
        List<OrderPushDownConfigEntity> configs = orderPushDownConfigService.getTreeByFullPathCode(dto);
        if (CollectionUtils.isEmpty(configs)) {
            return new ArrayList<>();
        }
        return configs.get(0).getChildren().stream().map(config -> {
            // 为每个配置创建下推标识状态列表
            List<PushDownIdentifierTreeDTO.PushDownIdentifierStateDTO> children = new ArrayList<>();

            // 添加三种下推状态
            PushDownIdentifierStateEnum[] states = PushDownIdentifierStateEnum.values();
            for (PushDownIdentifierStateEnum state : states) {
                PushDownIdentifierTreeDTO.PushDownIdentifierStateDTO stateDTO =
                    PushDownIdentifierTreeDTO.PushDownIdentifierStateDTO.builder()
                        .code(state.getCode())
                        .name(state.getName())
                        .fullCode(config.getCode() + "_" + state.getCode())
                        .fullName(config.getName() + "-" + state.getName())
                        .build();
                children.add(stateDTO);
            }

            return PushDownIdentifierTreeDTO.builder()
                    .name(config.getName())
                    .code(config.getCode())
                    .children(children)
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 检查是否某个目标单据类型包含了所有三种下推状态的查询
     * 如果某个目标单据类型包含了未下推、部分下推、已下推三种状态的查询，
     * 则相当于查询该目标单据类型的所有数据，可以简化查询逻辑
     *
     * @param pushDownQueries 下推查询条件列表
     * @return true-某个目标单据类型包含了所有下推状态查询，false-否
     */
    public boolean hasCompleteStateQueryForAnyTargetType(List<PushDownQueryDTO> pushDownQueries) {
        if (CollectionUtils.isEmpty(pushDownQueries)) {
            return false;
        }

        // 按目标单据类型分组，统计每个目标单据类型包含的下推状态
        Map<String, Set<String>> targetTypeStateMap = new HashMap<>();

        for (PushDownQueryDTO query : pushDownQueries) {
            if (query != null && query.hasPushDownQuery()) {
                String targetOrderType = query.getTargetOrderType();
                String pushDownState = query.getPushDownState();

                // 如果目标单据类型为空，跳过（这种情况下无法按目标类型分组）
                if (StringUtils.isBlank(targetOrderType)) {
                    continue;
                }

                targetTypeStateMap.computeIfAbsent(targetOrderType, k -> new HashSet<>())
                        .add(pushDownState);
            }
        }

        // 检查是否有任何目标单据类型包含了所有三种下推状态
        List<String> allStates = Arrays.asList(PushDownIdentifierStateEnum.NO_PUSH_DOWN.getCode(), PushDownIdentifierStateEnum.PART_PUSH_DOWN.getCode(), PushDownIdentifierStateEnum.ALL_PUSH_DOWN.getCode());
        for (Set<String> states : targetTypeStateMap.values()) {
            if (states.containsAll(allStates)) {
                return true;
            }
        }

        return false;
    }

}
