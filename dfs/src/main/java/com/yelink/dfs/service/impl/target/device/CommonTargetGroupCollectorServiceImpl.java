package com.yelink.dfs.service.impl.target.device;

import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.constant.target.TargetModelDataSourceTypeEnum;
import com.yelink.dfs.entity.sys.dto.SelectSqlDTO;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetModelTableRelatedEntity;
import com.yelink.dfs.service.sys.TableService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfs.service.target.TargetAlarmService;
import com.yelink.dfs.service.target.TargetModelTableRelatedService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author xiong
 * @Date 2021/9/23 11:54
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.COMMON_TARGET_GROUP_COLLECTOR)
public class CommonTargetGroupCollectorServiceImpl implements MethodService {

    private TableService tableService;
    private TargetAlarmService targetAlarmService;
    private TargetModelTableRelatedService targetModelTableRelatedService;

    @Override
    public void deal(TargetModelEntity targetModel) {
        log.info("自定义指标组:{}开始执行脚本", targetModel.getTargetCnname());
        if (StringUtils.isBlank(targetModel.getScript())) {
            return;
        }
        if (targetModel.getDataSourceType().equals(TargetModelDataSourceTypeEnum.VIEW.getCode())) {
            return;
        }
        TargetModelTableRelatedEntity tableRelatedEntity = targetModelTableRelatedService.lambdaQuery()
                .eq(TargetModelTableRelatedEntity::getTargetName, targetModel.getTargetName())
                .eq(TargetModelTableRelatedEntity::getModelId, targetModel.getModelId())
                .one();
        // sql合法性校验
        SelectSqlDTO dto = SelectSqlDTO.builder()
                .tableSchema(tableRelatedEntity.getTableSchema())
                .tableName(tableRelatedEntity.getTableName())
                .sql(targetModel.getScript()).build();
        if (!tableService.sqlIsValid(dto).getIsValid()) {
            return;
        }
        // 执行sql，将查询的数据插入到对应表中
        String sql = tableService.formatTriggerTime(targetModel.getScript(), targetModel.getLastTime());
        tableService.insertOrUpdateData(tableRelatedEntity.getTableSchema(), tableRelatedEntity.getTableName(), sql);
        log.info("自定义指标组:{}执行脚本结束", targetModel.getTargetCnname());
        targetAlarmService.triggerDiyAlarm(targetModel, tableService.executeQuerySql(sql));

    }
}
