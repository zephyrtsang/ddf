package com.yelink.dfs.service.impl.common.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.mapper.common.config.BusinessConfigMapper;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.utils.NacosUtil;
import com.yelink.dfscommon.cache.RedisCache;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.entity.dfs.BusinessConfigEntity;
import com.yelink.dfscommon.entity.dfs.BusinessConfigValueEntity;
import com.yelink.dfscommon.utils.CommonUtils;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhenghengqiu
 * @since 2023-04-19 10:48:30
 */
@Slf4j
@Service
public class BusinessConfigServiceImpl extends ServiceImpl<BusinessConfigMapper, BusinessConfigEntity> implements BusinessConfigService {

    @Autowired
    private BusinessConfigValueService businessConfigValueService;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;

    @Override
    public List<BusinessConfigEntity> getTreeByFullPathCode(String fullPathCode, Boolean isSetValue) {
        // 查询nacos中已注册的服务，展示对应服务的菜单
        List<String> serviceNames = NacosUtil.getServiceNames();
        List<BusinessConfigEntity> list = this.lambdaQuery()
                .likeRight(StringUtils.isNotBlank(fullPathCode), BusinessConfigEntity::getFullPathCode, fullPathCode)
                .in(!CollectionUtils.isEmpty(serviceNames), BusinessConfigEntity::getServiceName, serviceNames)
                .list();
        // 设置节点的配置值列表
        if (isSetValue != null && isSetValue) {
            List<BusinessConfigValueEntity> valueEntities = businessConfigValueService.lambdaQuery()
                    .likeRight(StringUtils.isNotBlank(fullPathCode), BusinessConfigValueEntity::getValueFullPathCode, fullPathCode).list();
            Map<String, List<BusinessConfigValueEntity>> valueMap = valueEntities.stream().collect(Collectors.groupingBy(BusinessConfigValueEntity::getConfigFullPathCode));
            list.forEach(o -> o.setValueList(valueMap.get(o.getFullPathCode())));
        }
        // 根据父级配置的全路径编码进行分组
        Map<String, List<BusinessConfigEntity>> childrenMap = list.stream().collect(Collectors.groupingBy(BusinessConfigEntity::getParentFullPathCode));
        List<BusinessConfigEntity> resultList;
        if (StringUtils.isBlank(fullPathCode)) {
            fullPathCode = "";
            // 从最顶层开始查，将该节点的子节点作为根节点添加到 resultList 中
            resultList = childrenMap.get(fullPathCode);
        } else {
            // 从中间某一节点往下查，将该节点作为根节点添加到 resultList 中
            String finalFullPathCode = fullPathCode;
            resultList = list.stream().filter(o -> finalFullPathCode.equals(o.getFullPathCode())).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(resultList)) {
            return resultList;
        }
        for (BusinessConfigEntity configEntity : resultList) {
            // 递归查找该节点的子节点并添加到当前节点的 children 中
            setChildren(configEntity, childrenMap);
        }
        return resultList;
    }

    private void setChildren(BusinessConfigEntity configEntity, Map<String, List<BusinessConfigEntity>> childrenMap) {
        if (configEntity == null) {
            return;
        }
        List<BusinessConfigEntity> children = childrenMap.get(configEntity.getFullPathCode());
        configEntity.setChildren(children);
        if (CollectionUtils.isEmpty(children)) {
            return;
        }
        for (BusinessConfigEntity childrenConfig : children) {
            setChildren(childrenConfig, childrenMap);
        }
    }

    @Override
    public BusinessConfigEntity getEntityById(Integer id) {
        BusinessConfigEntity configEntity = this.getById(id);
        if (configEntity == null) {
            return null;
        }
        List<BusinessConfigValueEntity> valueList = businessConfigValueService.getValueList(configEntity.getFullPathCode());
        configEntity.setValueList(valueList);
        return configEntity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BusinessConfigEntity updateEntityById(BusinessConfigEntity configEntity) {
        List<BusinessConfigValueEntity> valueList = configEntity.getValueList();
        // 校验数据必须为json格式
        verifyData(valueList);
        this.updateById(configEntity);
        businessConfigValueService.updateBatchById(valueList);
        //清除缓存
        for (BusinessConfigValueEntity entity : valueList) {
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
    public void verifyData(List<BusinessConfigValueEntity> valueList) {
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
    public void verifyCode(BusinessConfigEntity configEntity) {
        Long count = this.lambdaQuery().eq(BusinessConfigEntity::getFullPathCode, configEntity.getFullPathCode()).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.CONFIG_CODE_DUPLICATE);
        }
        List<BusinessConfigValueEntity> valueList = configEntity.getValueList();
        if (CollectionUtils.isEmpty(valueList)) {
            return;
        }
        valueList.forEach(v -> {
            Long count2 = businessConfigValueService.lambdaQuery()
                    .eq(BusinessConfigValueEntity::getValueFullPathCode, v.getValueFullPathCode()).count();
            if (count2 > 0) {
                throw new ResponseException(RespCodeEnum.CONFIG_VALUE_CODE_DUPLICATE.fmtDes(v.getValueFullPathCode()));
            }
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BusinessConfigEntity saveEntity(BusinessConfigEntity configEntity) {
        // 校验编码
        verifyCode(configEntity);
        List<BusinessConfigValueEntity> valueList = configEntity.getValueList();
        // 校验数据必须为json格式
        verifyData(valueList);
        configEntity.setId(null);
        this.save(configEntity);
        if (CollectionUtils.isEmpty(valueList)) {
            return configEntity;
        }
        valueList.forEach(v -> v.setId(null));
        businessConfigValueService.saveBatch(valueList);
        return configEntity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Integer id) {
        BusinessConfigEntity configEntity = this.getById(id);
        this.removeById(id);
        businessConfigValueService.lambdaUpdate().eq(BusinessConfigValueEntity::getConfigFullPathCode, configEntity.getFullPathCode()).remove();
    }

    @Override
    public Map<String, String> getValueMap(FullPathCodeDTO dto) {
        return businessConfigValueService.getAllValueList(dto.getFullPathCode())
                .stream().collect(Collectors.groupingBy(BusinessConfigValueEntity::getValueCode,
                        Collectors.collectingAndThen(Collectors.toList(), value -> value.get(0).getValue())));
    }

    @Override
    @RedisCache
    public <T> T getValueDto(FullPathCodeDTO dto, Class<T> clazz) {
        Map<String, String> valueMap = this.getValueMap(dto);
        // 属性值赋值给对象
        return CommonUtils.parseObject(valueMap, clazz);
    }

    @Override
    public <T extends FullPathCodeDTO> List<T> getValueDtoList(FullPathCodeDTO dto, Class<T> clazz) {
        Map<String, List<BusinessConfigValueEntity>> keyConfigsMap = businessConfigValueService.getAllValueList(dto.getFullPathCode())
                .stream().collect(Collectors.groupingBy(BusinessConfigValueEntity::getConfigFullPathCode));
        // 封装返回
        List<T> resultList = new ArrayList<>();
        for (Map.Entry<String, List<BusinessConfigValueEntity>> entry : keyConfigsMap.entrySet()) {
            List<BusinessConfigValueEntity> values = entry.getValue();
            Map<String, String> attributeValueMap = values.stream().collect(Collectors.groupingBy(BusinessConfigValueEntity::getValueCode,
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
    public void batchAdd(List<BusinessConfigEntity> list) {
        Date date = new Date();
        for (BusinessConfigEntity configEntity : list) {
            if (configEntity.getCreateTime() == null) {
                configEntity.setCreateTime(date);
            }
            saveEntity(configEntity);
        }
    }


}

