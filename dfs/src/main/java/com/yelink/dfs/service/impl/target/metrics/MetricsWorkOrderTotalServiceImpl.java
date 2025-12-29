package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.attendance.dto.AttendanceRecordDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.statement.dto.WorkOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByCenterMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByUnitMaterialVO;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderTotalEntity;
import com.yelink.dfs.mapper.manufacture.ProductionLineMapper;
import com.yelink.dfs.mapper.model.ModelMapper;
import com.yelink.dfs.mapper.model.WorkCenterMapper;
import com.yelink.dfs.mapper.order.WorkOrderMapper;
import com.yelink.dfs.mapper.product.MaterialMapper;
import com.yelink.dfs.mapper.target.metrics.MetricsWorkOrderTotalMapper;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderTotalService;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
public class MetricsWorkOrderTotalServiceImpl extends ServiceImpl<MetricsWorkOrderTotalMapper, MetricsWorkOrderTotalEntity> implements MetricsWorkOrderTotalService {

    @Resource
    private WorkCenterMapper workCenterMapper;

    @Resource
    private MaterialMapper materialMapper;

    @Resource
    private ProductionLineMapper productionLineMapper;

    @Resource
    private AttendanceRecordService attendanceRecordService;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private WorkOrderMapper workOrderMapper;

    @Resource
    private MetricsWorkOrderTotalMapper metricsWorkOrderTotalMapper;

    @Lazy
    @Resource
    private MetricsWorkOrderTotalServiceImpl metricsWorkOrderTotalService;

    private ThreadPoolExecutor threadPool = (ThreadPoolExecutor) Executors.newFixedThreadPool(2);


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void batchSaveTransactional(List<MetricsWorkOrderTotalEntity> recordWorkOrderStateEntities) {
        // this.saveOrUpdateBatch(recordWorkOrderStateEntities);
        for (MetricsWorkOrderTotalEntity item : recordWorkOrderStateEntities) {
            MetricsWorkOrderTotalEntity workOrderEntity = metricsWorkOrderTotalMapper.selectOne(new LambdaQueryWrapper<MetricsWorkOrderTotalEntity>().eq(MetricsWorkOrderTotalEntity::getWorkOrderNumber, item.getWorkOrderNumber()).last("for update"));
            if (!ObjectUtils.isEmpty(workOrderEntity)) {
                item.setId(workOrderEntity.getId());
                metricsWorkOrderTotalMapper.updateById(item);
                continue;
            }
            metricsWorkOrderTotalMapper.insert(item);
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void removeTransactional(String workOrderNumber) {
        this.lambdaUpdate().eq(MetricsWorkOrderTotalEntity::getWorkOrderNumber, workOrderNumber).remove();
    }

    @Override
    public void setInitWorkOrder() {
        List<WorkOrderEntity> allWorkOderList = workOrderMapper.selectList(null);
        if (allWorkOderList.isEmpty()) {
            return;
        }
        List<String> workOrderNumberList = allWorkOderList.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        Map<String, WorkOrderEntity> allWorkOderMap = allWorkOderList.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity(), (k1, k2) -> k1));
       /*List<MetricsWorkOrderTotalEntity> allOrderList = metricsWorkOrderTotalMapper.selectList(null);
        allOrderList.stream().forEach(item -> {
            if (allWorkOderMap.containsKey(item.getWorkOrderNumber())) {
                allWorkOderMap.remove(item.getWorkOrderNumber());
            }
        });
       if (allWorkOderMap.isEmpty()) {
           return;
       }*/

        threadPool.execute(() -> {
            insertWorkData(allWorkOderMap, workOrderNumberList);
        });
    }

    public void insertWorkData(Map<String, WorkOrderEntity> allWorkOderMap, List<String> workOrderNumbers) {
        Iterator<Map.Entry<String, WorkOrderEntity>> iterator = allWorkOderMap.entrySet().iterator();
        List<MetricsWorkOrderTotalEntity> resultList = new ArrayList<>();
        Map<String, String> materialMap = new HashMap<>();
        Map<Integer, String> workCenterMap = new HashMap<>();
        Map<Integer, String> productionLineMap = new HashMap<>();
        Map<Integer, Integer> modelIdMap = new HashMap<>();
        Map<Integer, String> modelNameMap = new HashMap<>();

        // 投入工时统计
        Page<AttendanceRecordVO> page = attendanceRecordService.recordList(
                AttendanceRecordDTO.builder()
                        .workOrderNumbers(workOrderNumbers)
                        .simple(true)
                        .smartCal(true)
                        .build()
        );
        Map<String, List<AttendanceRecordVO>> attendanceRecordsMap = page.getRecords().stream().collect(Collectors.groupingBy(AttendanceRecordVO::getWorkOrderNumber));


        while (iterator.hasNext()) {
            Map.Entry<String, WorkOrderEntity> entry = iterator.next();
            WorkOrderEntity workOrderItem = entry.getValue();
            MetricsWorkOrderTotalEntity resultItem = new MetricsWorkOrderTotalEntity();

            // 投入工时统计
            List<AttendanceRecordVO> attendanceRecords = attendanceRecordsMap.getOrDefault(workOrderItem.getWorkOrderNumber(), new ArrayList<>());
            double actualWorkingHour = attendanceRecords.stream().map(AttendanceRecordVO::getDurationH).filter(Objects::nonNull)
                    .reduce(BigDecimal::add).map(e -> Double.valueOf(e.toString())).orElse(0d);

            if (!StringUtils.isEmpty(workOrderItem.getMaterialCode()) && !materialMap.containsKey(workOrderItem.getMaterialCode())) {
                MaterialEntity materialEntity = materialMapper.selectOne(new LambdaQueryWrapper<MaterialEntity>().eq(MaterialEntity::getCode, workOrderItem.getMaterialCode()));
                if (!ObjectUtils.isEmpty(materialEntity)) {
                    materialMap.put(materialEntity.getCode(), materialEntity.getName());
                }
            }

            if (!StringUtils.isEmpty(workOrderItem.getWorkCenterId()) && !workCenterMap.containsKey(workOrderItem.getMaterialCode())) {
                WorkCenterEntity workCenterEntity = workCenterMapper.selectById(workOrderItem.getWorkCenterId());
                if (!ObjectUtils.isEmpty(workCenterEntity)) {
                    workCenterMap.put(workCenterEntity.getId(), workCenterEntity.getName());
                }
            }

            if (!StringUtils.isEmpty(workOrderItem.getProductionBasicUnitId()) && !workCenterMap.containsKey(workOrderItem.getMaterialCode())) {
                ProductionLineEntity productionLineEntity = productionLineMapper.selectById(workOrderItem.getProductionBasicUnitId());
                if (!ObjectUtils.isEmpty(productionLineEntity)) {
                    productionLineMap.put(productionLineEntity.getProductionLineId(), productionLineEntity.getName());
                    ModelEntity modelEntity = modelMapper.selectById(productionLineEntity.getModelId());
                    modelIdMap.put(productionLineEntity.getProductionLineId(), productionLineEntity.getModelId());
                    modelNameMap.put(productionLineEntity.getProductionLineId(), modelEntity != null ? modelEntity.getName() : "");
                }
            }

            resultItem = resultItem.builder().workOrderNumber(workOrderItem.getWorkOrderNumber())
                    .planQuantity(workOrderItem.getPlanQuantity())
                    .produceQuantity(workOrderItem.getFinishCount())
                    .unqualifiedQuantity(workOrderItem.getUnqualified())
                    .actualWorkingHour(workOrderItem.getActualWorkingHours())
                    .materialCode(workOrderItem.getMaterialCode())
                    .materialName(materialMap.get(workOrderItem.getMaterialCode()))
                    .productionBasicUnitTypeId(modelIdMap.get(workOrderItem.getProductionBasicUnitId()))
                    .productionBasicUnitTypeName(modelNameMap.get(workOrderItem.getProductionBasicUnitId()))
                    .productionBasicUnitId(workOrderItem.getProductionBasicUnitId())
                    .productionBasicUnitName(productionLineMap.get(workOrderItem.getProductionBasicUnitId()))
                    .workCenterId(workOrderItem.getWorkCenterId())
                    .workCenterName(workCenterMap.get(workOrderItem.getWorkCenterId()))
                    .state(workOrderItem.getState())
                    .time(new Date())
                    .build();
            resultList.add(resultItem);
        }
        threadPool.execute(() -> {
            metricsWorkOrderTotalService.batchSaveTransactional(resultList);
        });
    }

    @Override
    public Page<WorkOrderTotalStatisticsByUnitMaterialVO> listGroupUnitMaterial(WorkOrderTotalStatisticsSelectDTO params) {
        Page<WorkOrderTotalStatisticsByUnitMaterialVO> page = new Page<>();
        page.setCurrent(params.getCurrent());
        page.setSize(params.getSize());
        Page<WorkOrderTotalStatisticsByUnitMaterialVO> result = this.baseMapper.listGroupUnitMaterial(page, params);
        if (result.getTotal() <= 0) {
            return result;
        }
        return result;
    }

    @Override
    public Page<WorkOrderTotalStatisticsByMaterialVO> listGroupMaterial(WorkOrderTotalStatisticsSelectDTO params) {
        Page<WorkOrderTotalStatisticsByMaterialVO> page = new Page<>();
        page.setCurrent(params.getCurrent());
        page.setSize(params.getSize());
        Page<WorkOrderTotalStatisticsByMaterialVO> result = this.baseMapper.listGroupMaterial(page, params);
        return result;
    }

    @Override
    public Page<WorkOrderTotalStatisticsByCenterMaterialVO> listGroupCenterMaterial(WorkOrderTotalStatisticsSelectDTO params) {
        Page<WorkOrderTotalStatisticsByCenterMaterialVO> page = new Page<>();
        page.setCurrent(params.getCurrent());
        page.setSize(params.getSize());
        Page<WorkOrderTotalStatisticsByCenterMaterialVO> result = this.baseMapper.listGroupCenterMaterial(page, params);
        return result;
    }
}
