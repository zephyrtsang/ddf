package com.yelink.dfs.service.impl.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.yelink.dfs.constant.task.TaskRouteApiTypeEnum;
import com.yelink.dfs.entity.task.TaskEntity;
import com.yelink.dfs.entity.task.TaskRouteConfigEntity;
import com.yelink.dfs.entity.task.dto.TaskRouteQueryDTO;
import com.yelink.dfs.entity.task.dto.TaskRouteRegisterDTO;
import com.yelink.dfs.entity.task.vo.TaskRouteResultVO;
import com.yelink.dfs.mapper.task.TaskRouteConfigMapper;
import com.yelink.dfs.service.task.TaskRouteConfigService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.FieldUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 任务路由配置服务实现
 *
 * @author dfs-system
 * @date 2025-01-08
 */
@Slf4j
@Service
@AllArgsConstructor
public class TaskRouteConfigServiceImpl extends ServiceImpl<TaskRouteConfigMapper, TaskRouteConfigEntity>
        implements TaskRouteConfigService {

    /**
     * 获取默认任务路由配置
     * 1. 优先查找标记为默认的路由配置
     * 2. 如果没有默认配置，按优先级获取第一条启用的配置
     * 3. 如果都没有，返回null
     */
    @Override
    public TaskRouteResultVO getDefaultTaskRoute(TaskRouteQueryDTO dto) {
        LambdaQueryWrapper<TaskRouteConfigEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskRouteConfigEntity::getOrderCategory, dto.getOrderCategory())
                .eq(TaskRouteConfigEntity::getStatus, 1)
                .eq(TaskRouteConfigEntity::getIsDefault, 1)
                .orderByAsc(TaskRouteConfigEntity::getPriority)
                .last("LIMIT 1");
        TaskRouteConfigEntity entity = this.getOne(wrapper);

        // 如果没有找到默认路由，按优先级获取第一条
        if (entity == null) {
            wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TaskRouteConfigEntity::getOrderCategory, dto.getOrderCategory())
                    .eq(TaskRouteConfigEntity::getStatus, 1)
                    .orderByAsc(TaskRouteConfigEntity::getPriority)
                    .last("LIMIT 1");
            entity = this.getOne(wrapper);
        }
        if (entity == null) {
            return null;
        }
        return buildRouteResult(entity, dto);
    }

    @Override
    public TaskRouteResultVO getDefaultTaskRouteByEntity(TaskEntity taskEntity) {
        if (taskEntity == null) {
            return null;
        }

        TaskRouteQueryDTO queryDTO = TaskRouteQueryDTO.builder()
                .orderCategory(taskEntity.getOrderCategory())
                .orderNumber(taskEntity.getOrderNumber())
                .orderId(taskEntity.getOrderId())
                .onlyDefault(true)
                .build();

        return getDefaultTaskRoute(queryDTO);
    }

    @Transactional(rollbackFor = Exception.class)
    public void registerTaskRoute(TaskRouteRegisterDTO dto) {
        // 校验接口URL格式
        if (!validateApiUrl(dto.getApiUrl(), dto.getApiType(), dto.getPathParamName())) {
            throw new ResponseException("接口URL格式不符合规范");
        }
        // 检查是否已存在相同配置
        LambdaQueryWrapper<TaskRouteConfigEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskRouteConfigEntity::getOrderCategory, dto.getOrderCategory())
                .eq(TaskRouteConfigEntity::getApplicationId, dto.getApplicationId())
                .eq(TaskRouteConfigEntity::getRoutePath, dto.getRoutePath())
                .eq(TaskRouteConfigEntity::getApiUrl, dto.getApiUrl());
        TaskRouteConfigEntity existEntity = this.getOne(wrapper);
        if (existEntity != null) {
            // 更新现有配置
            TaskRouteConfigEntity entity = JacksonUtil.convertObject(dto, TaskRouteConfigEntity.class);
            existEntity.setUpdateTime(new Date());
            FieldUtil.copyValueTo(existEntity, entity);
            this.updateById(entity);
            log.info("覆盖更新任务路由配置: id={}, orderCategory={}, applicationId={}", existEntity.getId(), dto.getOrderCategory(), dto.getApplicationId());
        } else {
            // 新增配置
            TaskRouteConfigEntity newEntity = createEntityFromRegisterDTO(dto);
            // 如果设置为默认路由，需要取消同单据类型同应用的其他默认路由
            if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
                resetOtherDefaultRoutes(dto.getOrderCategory(), dto.getApplicationId());
            }
            this.save(newEntity);
            log.info("新增任务路由配置: orderCategory={}, applicationId={}", dto.getOrderCategory(), dto.getApplicationId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchRegisterTaskRoute(List<TaskRouteRegisterDTO> dtoList) {
        if (CollectionUtils.isEmpty(dtoList)) {
            return;
        }
        for (TaskRouteRegisterDTO dto : dtoList) {
            try {
                registerTaskRoute(dto);
            } catch (Exception e) {
                log.error("批量注册任务路由配置失败: orderCategory={}, applicationId={}, error={}", dto.getOrderCategory(), dto.getApplicationId(), e.getMessage(), e);
                throw new ResponseException("批量注册任务路由配置失败: " + e.getMessage());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteByOrderCategories(List<String> orderCategories) {
        if (CollectionUtils.isEmpty(orderCategories)) {
            return;
        }
        this.lambdaUpdate().in(TaskRouteConfigEntity::getOrderCategory, orderCategories).remove();
        log.info("批量删除任务路由配置: orderCategories={}", orderCategories);
    }

    /**
     * 校验接口URL格式
     */
    private boolean validateApiUrl(String apiUrl, String apiType, String pathParamName) {
        if (!StringUtils.hasText(apiUrl) || !StringUtils.hasText(apiType)) {
            return false;
        }

        TaskRouteApiTypeEnum typeEnum = TaskRouteApiTypeEnum.getByCode(apiType);
        if (typeEnum == null) {
            return false;
        }

        switch (typeEnum) {
            case PATH:
                // 路径参数必须包含指定的参数名称
                if (!StringUtils.hasText(pathParamName)) {
                    return false;
                }
                return apiUrl.contains("{" + pathParamName + "}");
            case QUERY:
            case BODY:
                // 查询参数和请求体参数形式，URL不能包含路径参数
                return !apiUrl.contains("{") && !apiUrl.contains("}");
            default:
                return false;
        }
    }

    /**
     * 重置其他默认路由
     */
    @Transactional(rollbackFor = Exception.class)
    public void resetOtherDefaultRoutes(String orderCategory, String applicationId) {
        LambdaQueryWrapper<TaskRouteConfigEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskRouteConfigEntity::getOrderCategory, orderCategory)
                .eq(TaskRouteConfigEntity::getApplicationId, applicationId)
                .eq(TaskRouteConfigEntity::getIsDefault, 1);
        List<TaskRouteConfigEntity> entities = this.list(wrapper);
        if (!CollectionUtils.isEmpty(entities)) {
            entities.forEach(entity -> entity.setIsDefault(0));
            this.updateBatchById(entities);
        }
    }

    /**
     * 构建路由结果
     */
    private TaskRouteResultVO buildRouteResult(TaskRouteConfigEntity entity, TaskRouteQueryDTO dto) {
        TaskRouteResultVO result = TaskRouteResultVO.builder()
                .configId(entity.getId())
                .orderCategory(entity.getOrderCategory())
                .applicationId(entity.getApplicationId())
                .routePath(entity.getRoutePath())
                .apiType(entity.getApiType())
                .isDefault(entity.getIsDefault())
                .priority(entity.getPriority())
                .build();

        // 根据接口类型构建完整URL和参数
        TaskRouteApiTypeEnum typeEnum = TaskRouteApiTypeEnum.getByCode(entity.getApiType());
        if (typeEnum != null) {
            switch (typeEnum) {
                case PATH:
                    result.setFullApiUrl(buildPathUrl(entity, dto));
                    break;
                case QUERY:
                    result.setFullApiUrl(entity.getApiUrl());
                    result.setQueryParamsMap(parseQueryParams(entity.getQueryParams(), dto));
                    break;
                case BODY:
                    result.setFullApiUrl(entity.getApiUrl());
                    result.setBodyParamsMap(parseBodyParams(entity.getBodyParams(), dto));
                    break;
            }
        }

        return result;
    }

    /**
     * 构建路径URL
     */
    private String buildPathUrl(TaskRouteConfigEntity entity, TaskRouteQueryDTO dto) {
        String url = entity.getApiUrl();
        String paramName = entity.getPathParamName();

        if (StringUtils.hasText(paramName)) {
            String paramValue = null;
            // 根据参数名称获取对应的值
            switch (paramName) {
                case "orderId":
                    paramValue = dto.getOrderId();
                    break;
                case "orderNumber":
                    paramValue = dto.getOrderNumber();
                    break;
                default:
                    // 其他参数名称，默认使用orderId
                    paramValue = dto.getOrderId();
                    break;
            }

            if (StringUtils.hasText(paramValue)) {
                url = url.replace("{" + paramName + "}", paramValue);
            }
        }

        return url;
    }

    /**
     * 解析查询参数
     */
    private Map<String, Object> parseQueryParams(String queryParams, TaskRouteQueryDTO dto) {
        if (!StringUtils.hasText(queryParams)) {
            return new HashMap<>();
        }

        try {
            Map<String, Object> params = JacksonUtil.parseObject(queryParams, new TypeReference<Map<String, Object>>() {
            });
            return replaceParamValues(params, dto);
        } catch (Exception e) {
            log.warn("解析查询参数失败: {}", queryParams, e);
            return new HashMap<>();
        }
    }

    /**
     * 解析请求体参数
     */
    private Map<String, Object> parseBodyParams(String bodyParams, TaskRouteQueryDTO dto) {
        if (!StringUtils.hasText(bodyParams)) {
            return new HashMap<>();
        }

        try {
            Map<String, Object> params = JacksonUtil.parseObject(bodyParams, new TypeReference<Map<String, Object>>() {
            });
            return replaceParamValues(params, dto);
        } catch (Exception e) {
            log.warn("解析请求体参数失败: {}", bodyParams, e);
            return new HashMap<>();
        }
    }

    /**
     * 替换参数值
     */
    private Map<String, Object> replaceParamValues(Map<String, Object> params, TaskRouteQueryDTO dto) {
        Map<String, Object> result = new HashMap<>();

        // 检查参数是否为null
        if (params == null || dto == null) {
            return result;
        }

        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            if (value instanceof String) {
                String strValue = (String) value;
                // 替换占位符
                strValue = strValue.replace("${orderNumber}", dto.getOrderNumber() != null ? dto.getOrderNumber() : "")
                        .replace("${orderId}", dto.getOrderId() != null ? dto.getOrderId() : "");
                result.put(key, strValue);
            } else {
                result.put(key, value);
            }
        }

        return result;
    }

    /**
     * 从注册DTO创建实体
     */
    private TaskRouteConfigEntity createEntityFromRegisterDTO(TaskRouteRegisterDTO dto) {
        TaskRouteConfigEntity entity = JacksonUtil.convertObject(dto, TaskRouteConfigEntity.class);
        entity.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : 0);
        entity.setPriority(dto.getPriority() != null ? dto.getPriority() : 100);
        entity.setStatus(1); // 默认启用
        entity.setCreateTime(new Date());
        entity.setUpdateTime(new Date());
        return entity;
    }

}
