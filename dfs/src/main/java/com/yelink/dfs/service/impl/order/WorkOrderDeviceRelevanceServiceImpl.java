package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.order.WorkOrderDeviceRelevanceEntity;
import com.yelink.dfs.mapper.order.WorkOrderDeviceRelevanceMapper;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderDeviceRelevanceService;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:14
 */
@Slf4j
@Service
public class WorkOrderDeviceRelevanceServiceImpl extends ServiceImpl<WorkOrderDeviceRelevanceMapper, WorkOrderDeviceRelevanceEntity> implements WorkOrderDeviceRelevanceService {

    @Resource
    protected RedisTemplate<String, Object> redisTemplate;
    @Resource
    protected WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;

    @Override
    public List<WorkOrderDeviceRelevanceEntity> getByWorkOrderIdFromRedis(Integer workOrderId) {
        String key = RedisKeyPrefix.getWorkOrderRelevanceDevice(workOrderId);
        String json = (String) redisTemplate.opsForValue().get(key);
        if (StringUtils.isNotBlank(json)) {
            return JacksonUtil.parseArray(json, WorkOrderDeviceRelevanceEntity.class);
        }
        //获取工单的关联资源
        List<WorkOrderDeviceRelevanceEntity> list = this.lambdaQuery()
                .eq(WorkOrderDeviceRelevanceEntity::getWorkOrderId, workOrderId)
                .list();
        redisTemplate.opsForValue().set(key, JacksonUtil.toJSONString(list));
        return list;
    }


}
