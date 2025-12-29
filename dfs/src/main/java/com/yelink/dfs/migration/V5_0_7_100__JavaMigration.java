package com.yelink.dfs.migration;

import cn.hutool.extra.spring.SpringUtil;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedSumEntity;
import com.yelink.dfs.mapper.order.RecordWorkOrderUnqualifiedMapper;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedSumService;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 不良汇总数据迁移
 *
 * @author System
 */
@Slf4j
public class V5_0_7_100__JavaMigration extends BaseJavaMigration {

    @Override
    public void migrate(Context context) {
        // 根据记录号查询最新数据
        RecordWorkOrderUnqualifiedMapper recordWorkOrderUnqualifiedMapper = SpringUtil.getBean(RecordWorkOrderUnqualifiedMapper.class);
        List<RecordWorkOrderUnqualifiedEntity> list = recordWorkOrderUnqualifiedMapper.getLatestList();
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        // 查询所有工位
        FacilitiesService facilitiesService = SpringUtil.getBean(FacilitiesService.class);
        Map<Integer, FacilitiesEntity> facilitiesEntityMap = facilitiesService.lambdaQuery()
                .select(FacilitiesEntity::getFid,
                        FacilitiesEntity::getFcode,
                        FacilitiesEntity::getProductionLineId)
                .list().stream().collect(Collectors.toMap(FacilitiesEntity::getFid, v -> v));
        // 查询所有产线
        ProductionLineService productionLineService = SpringUtil.getBean(ProductionLineService.class);
        Map<Integer, ProductionLineEntity> productionLineEntityMap = productionLineService.lambdaQuery()
                .select(ProductionLineEntity::getProductionLineId,
                        ProductionLineEntity::getProductionLineCode,
                        ProductionLineEntity::getName,
                        ProductionLineEntity::getWorkCenterId)
                .list().stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, v -> v));
        List<RecordWorkOrderUnqualifiedSumEntity> saveList = new ArrayList<>();
        for (RecordWorkOrderUnqualifiedEntity entity : list) {
            RecordWorkOrderUnqualifiedSumEntity build = RecordWorkOrderUnqualifiedSumEntity.builder()
                    .serialNumber(entity.getSerialNumber())
                    .sequenceId(entity.getSequenceId())
                    .workOrderNumber(entity.getWorkOrderNumber())
                    .workOrderName(entity.getWorkOrderName())
                    .materialCode(entity.getMaterialCode())
                    .unqualified(1.0)
                    .createBy(entity.getCreateBy())
                    .createDate(entity.getCreateDate())
                    .recordDate(entity.getRecordDate())
                    .codeRecordId(entity.getCodeRecordId())
                    .build();
            FacilitiesEntity facilitiesEntity = facilitiesEntityMap.get(entity.getFid());
            if (facilitiesEntity != null) {
                build.setFcode(facilitiesEntity.getFcode());
                build.setProductionBasicUnitId(facilitiesEntity.getProductionLineId());
                ProductionLineEntity productionLineEntity = productionLineEntityMap.get(facilitiesEntity.getProductionLineId());
                if (productionLineEntity != null) {
                    build.setProductionBasicUnitCode(productionLineEntity.getProductionLineCode());
                    build.setProductionBasicUnitName(productionLineEntity.getName());
                    build.setWorkCenterId(productionLineEntity.getWorkCenterId());
                    build.setWorkCenterType(WorkCenterTypeEnum.LINE.getCode());
                }
            }
            saveList.add(build);
        }
        RecordWorkOrderUnqualifiedSumService recordWorkOrderUnqualifiedSumService = SpringUtil.getBean(RecordWorkOrderUnqualifiedSumService.class);
        recordWorkOrderUnqualifiedSumService.saveBatch(saveList);
    }

}

