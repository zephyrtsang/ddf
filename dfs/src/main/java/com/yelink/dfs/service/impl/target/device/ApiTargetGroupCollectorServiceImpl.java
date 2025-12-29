package com.yelink.dfs.service.impl.target.device;

import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetModelTableRelatedEntity;
import com.yelink.dfs.service.sys.TableService;
import com.yelink.dfs.service.target.ApiTransformService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfs.service.target.TargetModelTableRelatedService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;

/**
 * @author shiqidi
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.API_TARGET_GROUP_COLLECTOR)
public class ApiTargetGroupCollectorServiceImpl  implements MethodService {

    private ApiTransformService apiTransformService;
    private TargetModelTableRelatedService targetModelTableRelatedService;
    private TableService tableService;

    @Async
    @Override
    @SuppressWarnings("unchecked")
    public void deal(TargetModelEntity targetModel) {
        log.info("API指标组:{} - 开始", targetModel.getTargetCnname());
        Object o = apiTransformService.trigger(targetModel.getApiTransformId());
        Collection<Map<String, Object>> collection;
        try {
            collection = (Collection<Map<String, Object>>) o;
        }catch (Exception e) {
            log.warn("API指标组:{} - 异常：{}", targetModel.getTargetCnname(), "api转换后的类型非数组对象");
            return;
        }
        TargetModelTableRelatedEntity tableRelated = targetModelTableRelatedService.lambdaQuery()
                .eq(TargetModelTableRelatedEntity::getTargetName, targetModel.getTargetName())
                .eq(TargetModelTableRelatedEntity::getModelId, targetModel.getModelId())
                .one();
        tableService.insertOrUpdateData(tableRelated.getTableSchema(), tableRelated.getTableName(), collection);
        log.info("API指标组:{} - 结束", targetModel.getTargetCnname());
    }
}
