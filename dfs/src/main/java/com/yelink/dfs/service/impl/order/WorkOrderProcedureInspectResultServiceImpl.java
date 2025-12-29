package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.CodeFactory;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureInspectResultEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.order.vo.WorkOrderProcedureInspectResultVO;
import com.yelink.dfs.entity.product.ProcedureInspectRecordBaseUnitRelationEntity;
import com.yelink.dfs.entity.product.ProcedureInspectRecordEntity;
import com.yelink.dfs.entity.product.ProcedureInspectRecordInspectionEntity;
import com.yelink.dfs.mapper.order.WorkOrderProcedureInspectResultMapper;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderProcedureInspectResultService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.ProcedureInspectRecordBaseUnitRelationService;
import com.yelink.dfs.service.product.ProcedureInspectRecordInspectionService;
import com.yelink.dfs.service.product.ProcedureInspectRecordService;
import com.yelink.dfs.service.product.ProcedureInspectionConfigService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author yijx
 * @Date 2021-09-26 15:28
 */
@Service
public class WorkOrderProcedureInspectResultServiceImpl extends ServiceImpl<WorkOrderProcedureInspectResultMapper, WorkOrderProcedureInspectResultEntity> implements WorkOrderProcedureInspectResultService {

    @Autowired
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;
    @Autowired
    private ProcedureInspectionConfigService procedureInspectionConfigService;
    @Autowired
    private CraftService craftService;
    @Autowired
    private ProcedureInspectRecordService inspectRecordService;
    @Resource
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;
    @Resource
    private ProcedureInspectRecordBaseUnitRelationService procedureInspectRecordBaseUnitRelationService;
    @Autowired
    private CodeFactory codeFactory;
    @Autowired
    private WorkOrderService workOrderService;
    @Resource
    private ProcedureInspectRecordInspectionService procedureInspectRecordInspectionService;

    private static final Set<String> FIELD_NAME_SET = Stream.of(
            "id", "workOrderNumber", "craftCode", "craftProcedureId", "inspectionCode", "inspectionName", "standardValue", "createTime", "updateTime", "createBy", "updateBy"
    ).collect(Collectors.toSet());

    /**
     * 定义样次与字段的映射关系表
     */
    private static final Map<Integer, String> fieldMap = new HashMap<>();

    static {
        fieldMap.put(1, "inspectionResultOne");
        fieldMap.put(2, "inspectionResultTwo");
        fieldMap.put(3, "inspectionResultThree");
        fieldMap.put(4, "inspectionResultFour");
        fieldMap.put(5, "inspectionResultFive");
        fieldMap.put(6, "inspectionResultSix");
        fieldMap.put(7, "inspectionResultSeven");
        fieldMap.put(8, "inspectionResultEight");
        fieldMap.put(9, "inspectionResultNine");
        fieldMap.put(10, "inspectionResultTen");
        fieldMap.put(11, "inspectionResultEleven");
        fieldMap.put(12, "inspectionResultTwelve");
        fieldMap.put(13, "inspectionResultThirteen");
        fieldMap.put(14, "inspectionResultFourteen");
        fieldMap.put(15, "inspectionResultFifteen");
        fieldMap.put(16, "inspectionResultSixteen");
        fieldMap.put(17, "inspectionResultSeventeen");
        fieldMap.put(18, "inspectionResultEighteen");
        fieldMap.put(19, "inspectionResultNineteen");
        fieldMap.put(20, "inspectionResultTwenty");
        fieldMap.put(21, "inspectionResultTwentyOne");
        fieldMap.put(22, "inspectionResultTwentyTwo");
        fieldMap.put(23, "inspectionResultTwentyThree");
        fieldMap.put(24, "inspectionResultTwentyFour");
        fieldMap.put(25, "inspectionResultTwentyFive");
        fieldMap.put(26, "inspectionResultTwentySix");
        fieldMap.put(27, "inspectionResultTwentySeven");
        fieldMap.put(28, "inspectionResultTwentyEight");
        fieldMap.put(29, "inspectionResultTwentyNine");
        fieldMap.put(30, "inspectionResultThirty");
    }

    @Override
    public WorkOrderProcedureInspectResultVO getProcedureInspectResultList(String workOrderNumber, String username) {
        // 查询工单关联的工序
        List<WorkOrderProcedureRelationEntity> procedureRelationEntities = workOrderProcedureRelationService.lambdaQuery()
                .eq(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderNumber).list();
        if (CollectionUtils.isEmpty(procedureRelationEntities)) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_NOT_RELATE_PROCEDURE);
        }
        // 查询是否关联工序检验项
        List<Integer> craftProcedureIds = procedureRelationEntities.stream().map(WorkOrderProcedureRelationEntity::getCraftProcedureId).collect(Collectors.toList());
        List<ProcedureInspectionConfigEntity> inspectionConfigEntities = procedureInspectionConfigService.lambdaQuery()
                .in(ProcedureInspectionConfigEntity::getCraftProcedureId, craftProcedureIds).list();
        if (CollectionUtils.isEmpty(inspectionConfigEntities)) {
            throw new ResponseException(RespCodeEnum.NOT_PROCEDURE_INSPECT);
        }
        // 查询工序检验结果是否存在，不存在则新增数据，存在则不做处理
        List<WorkOrderProcedureInspectResultEntity> resultEntities = this.lambdaQuery().eq(WorkOrderProcedureInspectResultEntity::getWorkOrderNumber, workOrderNumber).list();
        Map<String, WorkOrderProcedureInspectResultEntity> map = resultEntities.stream().collect(Collectors.toMap(o -> o.getCraftProcedureId() + Constant.UNDERLINE + o.getInspectionCode(), o -> o));
        List<ProcedureInspectionConfigEntity> insertInspectConfigs = inspectionConfigEntities.stream().filter(o -> !map.containsKey(o.getCraftProcedureId() + Constant.UNDERLINE + o.getInspectionCode())).collect(Collectors.toList());
        List<WorkOrderProcedureInspectResultEntity> insertDtos = insertInspectConfigs.stream().map(o ->
                WorkOrderProcedureInspectResultEntity.builder()
                        .workOrderNumber(workOrderNumber)
                        .craftCode(craftService.getById(o.getCraftId()).getCraftCode())
                        .craftProcedureId(o.getCraftProcedureId())
                        .inspectionCode(o.getInspectionCode())
                        .inspectionName(o.getInspectionName())
                        .standardValue(o.getStandardValue())
                        .createTime(new Date())
                        .createBy(username)
                        .build()
        ).collect(Collectors.toList());
        this.saveBatch(insertDtos);
        // 返回结果，检验样次如果为空，则默认为1
        List<WorkOrderProcedureInspectResultEntity> inspectResultEntities = this.lambdaQuery().eq(WorkOrderProcedureInspectResultEntity::getWorkOrderNumber, workOrderNumber).list();
        int sampleCount = countNonNullFields(inspectResultEntities, FIELD_NAME_SET) == 0 ? 1 : countNonNullFields(inspectResultEntities, FIELD_NAME_SET);
        return WorkOrderProcedureInspectResultVO.builder().sampleCount(sampleCount).inspectResultEntities(inspectResultEntities).build();
    }

    /**
     * 对数据不为空的字段进行统计
     *
     * @param ignoreFieldSet 忽略计算的字段
     */
    private static int countNonNullFields(List<WorkOrderProcedureInspectResultEntity> arr, Set<String> ignoreFieldSet) {
        int count = 0;
        // // 用于记录已经计算过的字段
        Set<String> fieldSet = new HashSet<>();
        for (WorkOrderProcedureInspectResultEntity obj : arr) {
            if (obj != null) {
                Field[] fields = obj.getClass().getDeclaredFields();
                for (Field field : fields) {
                    field.setAccessible(true);
                    try {
                        if (ignoreFieldSet.contains(field.getName())) {
                            continue;
                        }
                        // 判断字段不为空且未计算过
                        boolean isNotBlank = field.get(obj) != null && field.get(obj) != "";
                        if (!fieldSet.contains(field.getName()) && isNotBlank) {
                            // 累加非空字段的个数
                            count++;
                            // 将已计算过的字段添加到Set中
                            fieldSet.add(field.getName());
                        }
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        return count;
    }

    @Override
    public void updateProcedureInspectResultList(WorkOrderProcedureInspectResultVO dto, String username) {
        List<ProcedureInspectRecordEntity> recordEntities = new ArrayList<>();
        // 同一组数据为相同的记录号
        String recordCode = codeFactory.getOrderNumber("W");
        List<WorkOrderProcedureInspectResultEntity> inspectResultEntities = dto.getInspectResultEntities();
        // 获取工单
        WorkOrderProcedureInspectResultEntity procedureInspectResultEntity = this.getById(inspectResultEntities.getFirst().getId());
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(procedureInspectResultEntity.getWorkOrderNumber());
        ProcedureInspectRecordBaseUnitRelationEntity build = null;
        if (Objects.nonNull(workOrderEntity)) {
            // 找到工单关联的多个生产基本单元
            List<WorkOrderBasicUnitRelationEntity> relationEntities = workOrderBasicUnitRelationService.getByWorkOrderNumber(procedureInspectResultEntity.getWorkOrderNumber());
            for (WorkOrderBasicUnitRelationEntity relationEntity : relationEntities) {
                build = ProcedureInspectRecordBaseUnitRelationEntity.builder()
                        .workCenterType(relationEntity.getWorkCenterType())
                        .productionBasicUnitId(relationEntity.getProductionBasicUnitId())
                        .productionBasicUnitName(relationEntity.getProductionBasicUnitName())
                        .build();
            }
        }
        // 更新数据
        inspectResultEntities.forEach(o -> updateResult(username, o));
        List<Integer> ids = inspectResultEntities.stream().map(WorkOrderProcedureInspectResultEntity::getId).distinct().toList();
        Map<Integer, WorkOrderProcedureInspectResultEntity> resultEntityMap = this.listByIds(ids).stream().collect(Collectors.toMap(WorkOrderProcedureInspectResultEntity::getId, v -> v));
        // 获取检验项
        Map<Integer, List<ProcedureInspectionConfigEntity>> configEntityMap = new HashMap<>();
        List<Integer> craftProcedureIds = resultEntityMap.values().stream().map(WorkOrderProcedureInspectResultEntity::getCraftProcedureId)
                .filter(Objects::nonNull).distinct().toList();
        if (!CollectionUtils.isEmpty(craftProcedureIds)) {
            configEntityMap = procedureInspectionConfigService.lambdaQuery()
                    .in(ProcedureInspectionConfigEntity::getCraftProcedureId, craftProcedureIds)
                    .list()
                    .stream().collect(Collectors.groupingBy(ProcedureInspectionConfigEntity::getCraftProcedureId));
        }
        for (WorkOrderProcedureInspectResultEntity inspectResultEntity : inspectResultEntities) {
            // 获取检验样次次数，同个检验项采样次数多少，就生成多少条数据，如果采样结果为空，则不记录
            WorkOrderProcedureInspectResultEntity resultEntity = resultEntityMap.get(inspectResultEntity.getId());
            // 获取检验项
            Map<String, ProcedureInspectionConfigEntity> inspectionMap = configEntityMap.getOrDefault(resultEntity.getCraftProcedureId(), new ArrayList<>())
                    .stream().collect(Collectors.toMap(ProcedureInspectionConfigEntity::getInspectionCode, v -> v, (k1, k2) -> k1));
            for (int i = 1; i <= dto.getSampleCount(); i++) {
                ProcedureInspectRecordEntity recordEntity = ProcedureInspectRecordEntity.builder()
                        .recordCode(recordCode)
                        .flowCode(dto.getFlowCode())
                        .workOrderNumber(resultEntity.getWorkOrderNumber())
//                        .productionBaseUnitName(productionBasicUnitName)
                        .craftProcedureId(resultEntity.getCraftProcedureId())
                        .inspectCode(resultEntity.getInspectionCode())
                        .sampleNumber(i)
                        .flowCode(dto.getFlowCode())
                        .inspectValue(ColumnUtil.getFieldValue(inspectResultEntity, fieldMap.get(i)))
                        .materialCode(workOrderEntity.getMaterialCode())
                        .reporter(username)
                        .reportTime(new Date())
                        .build();
                if (StringUtils.isBlank(recordEntity.getInspectValue()) || recordEntity.getInspectValue().equals(Constant.NULL)) {
                    continue;
                }
                // 构建记录检验项
                ProcedureInspectRecordInspectionEntity inspectionEntity = JacksonUtil.convertObject(inspectionMap.get(recordEntity.getInspectCode()), ProcedureInspectRecordInspectionEntity.class);
                if (inspectionEntity == null) {
                    inspectionEntity = new ProcedureInspectRecordInspectionEntity();
                    inspectionEntity.setCreateTime(new Date());
                    inspectionEntity.setUpdateTime(new Date());
                }
                inspectionEntity.setId(null);
                inspectionEntity.setInspectionCode(resultEntity.getInspectionCode());
                inspectionEntity.setInspectionName(resultEntity.getInspectionName());
                recordEntity.setInspectionEntity(inspectionEntity);
                recordEntities.add(recordEntity);
            }
        }
        // 结果记录，如果记录已存在则刷新该条记录
        saveOrUpdateRecords(recordEntities, username, workOrderEntity.getWorkOrderNumber(), null, build);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveOrUpdateRecords(List<ProcedureInspectRecordEntity> recordEntities, String username, String workOrderNumber, String flowCode, ProcedureInspectRecordBaseUnitRelationEntity build) {
        // 过滤无用数据
        List<ProcedureInspectRecordEntity> filterRecords = recordEntities.stream().filter(o -> StringUtils.isNotBlank(o.getInspectValue()) || Objects.nonNull(o.getCraftProcedureId())).collect(Collectors.toList());
        // 分组进行新增或者更新
        List<ProcedureInspectRecordEntity> inspectRecordEntities = inspectRecordService.lambdaQuery()
                .eq(StringUtils.isNotBlank(flowCode), ProcedureInspectRecordEntity::getFlowCode, flowCode)
                .eq(ProcedureInspectRecordEntity::getWorkOrderNumber, workOrderNumber).list();
        Map<String, ProcedureInspectRecordEntity> recordMap = inspectRecordEntities.stream().collect(Collectors.toMap(
                o -> {
                    String flowCodeStr = "";
                    if (StringUtils.isNotBlank(o.getFlowCode())) {
                        flowCodeStr = o.getFlowCode() + Constant.UNDERLINE;
                    }
                    return o.getRecordCode() + Constant.UNDERLINE + flowCodeStr + o.getCraftProcedureId() + Constant.UNDERLINE + o.getInspectCode() + Constant.UNDERLINE + o.getSampleNumber();
                }, o -> o));
        List<ProcedureInspectRecordEntity> existRecords = filterRecords.stream()
                .filter(o -> {
                    String flowCodeStr = "";
                    if (StringUtils.isNotBlank(o.getFlowCode())) {
                        flowCodeStr = o.getFlowCode() + Constant.UNDERLINE;
                    }
                    return recordMap.containsKey(o.getRecordCode() + Constant.UNDERLINE + flowCodeStr + o.getCraftProcedureId() + Constant.UNDERLINE + o.getInspectCode() + Constant.UNDERLINE + o.getSampleNumber());
                })
                .collect(Collectors.toList());
        List<ProcedureInspectRecordEntity> notExistRecords = filterRecords.stream().filter(o -> !existRecords.contains(o)).collect(Collectors.toList());
        inspectRecordService.saveBatch(notExistRecords);
        // 保存记录检验项
        procedureInspectRecordInspectionService.add(notExistRecords);
        for (ProcedureInspectRecordEntity existRecord : existRecords) {
            inspectRecordService.lambdaUpdate()
                    .eq(ProcedureInspectRecordEntity::getWorkOrderNumber, workOrderNumber)
                    .eq(ProcedureInspectRecordEntity::getRecordCode, existRecord.getRecordCode())
                    .eq(StringUtils.isNotBlank(flowCode), ProcedureInspectRecordEntity::getFlowCode, flowCode)
                    .isNull(StringUtils.isBlank(flowCode), ProcedureInspectRecordEntity::getFlowCode)
                    .eq(ProcedureInspectRecordEntity::getCraftProcedureId, existRecord.getCraftProcedureId())
                    .eq(ProcedureInspectRecordEntity::getInspectCode, existRecord.getInspectCode())
                    .eq(ProcedureInspectRecordEntity::getSampleNumber, existRecord.getSampleNumber())
                    .set(ProcedureInspectRecordEntity::getInspectValue, existRecord.getInspectValue())
                    .set(ProcedureInspectRecordEntity::getReporter, username)
                    .set(ProcedureInspectRecordEntity::getReportTime, new Date())
                    .update();
        }
        // 刷新检验记录关联的基本单元
        if (Objects.nonNull(build)) {
            List<ProcedureInspectRecordBaseUnitRelationEntity> list = new ArrayList<>();
            List<Integer> existRecordIds = new ArrayList<>();
            for (ProcedureInspectRecordEntity existRecord : existRecords) {
                ProcedureInspectRecordEntity entity = inspectRecordService.lambdaQuery()
                        .select(ProcedureInspectRecordEntity::getId)
                        .eq(ProcedureInspectRecordEntity::getWorkOrderNumber, workOrderNumber)
                        .eq(ProcedureInspectRecordEntity::getRecordCode, existRecord.getRecordCode())
                        .eq(StringUtils.isNotBlank(flowCode), ProcedureInspectRecordEntity::getFlowCode, flowCode)
                        .isNull(StringUtils.isBlank(flowCode), ProcedureInspectRecordEntity::getFlowCode)
                        .eq(ProcedureInspectRecordEntity::getCraftProcedureId, existRecord.getCraftProcedureId())
                        .eq(ProcedureInspectRecordEntity::getInspectCode, existRecord.getInspectCode())
                        .eq(ProcedureInspectRecordEntity::getSampleNumber, existRecord.getSampleNumber())
                        .one();
                existRecordIds.add(entity.getId());
                ProcedureInspectRecordBaseUnitRelationEntity temp = JacksonUtil.convertObject(build, ProcedureInspectRecordBaseUnitRelationEntity.class);
                temp.setProcedureInspectRecordId(entity.getId());
                list.add(temp);
            }
            List<Integer> recordIds = notExistRecords.stream().map(ProcedureInspectRecordEntity::getId).collect(Collectors.toList());
            for (ProcedureInspectRecordEntity entity : notExistRecords) {
                ProcedureInspectRecordBaseUnitRelationEntity temp = JacksonUtil.convertObject(build, ProcedureInspectRecordBaseUnitRelationEntity.class);
                temp.setProcedureInspectRecordId(entity.getId());
                list.add(temp);
            }
            recordIds.addAll(existRecordIds);
            procedureInspectRecordBaseUnitRelationService.lambdaUpdate().in(ProcedureInspectRecordBaseUnitRelationEntity::getProcedureInspectRecordId, recordIds).remove();
            procedureInspectRecordBaseUnitRelationService.saveBatch(list);
        }
    }

    /**
     * 更新数据
     */
    private void updateResult(String username, WorkOrderProcedureInspectResultEntity inspectResultEntity) {
        this.lambdaUpdate()
                .eq(WorkOrderProcedureInspectResultEntity::getId, inspectResultEntity.getId())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultOne, inspectResultEntity.getInspectionResultOne())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultTwo, inspectResultEntity.getInspectionResultTwo())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultThree, inspectResultEntity.getInspectionResultThree())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultFour, inspectResultEntity.getInspectionResultFour())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultFive, inspectResultEntity.getInspectionResultFive())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultSix, inspectResultEntity.getInspectionResultSix())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultSeven, inspectResultEntity.getInspectionResultSeven())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultEight, inspectResultEntity.getInspectionResultEight())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultNine, inspectResultEntity.getInspectionResultNine())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultTen, inspectResultEntity.getInspectionResultTen())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultEleven, inspectResultEntity.getInspectionResultEleven())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultTwelve, inspectResultEntity.getInspectionResultTwelve())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultThirteen, inspectResultEntity.getInspectionResultThirteen())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultFourteen, inspectResultEntity.getInspectionResultFourteen())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultFifteen, inspectResultEntity.getInspectionResultFifteen())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultSixteen, inspectResultEntity.getInspectionResultSixteen())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultSeventeen, inspectResultEntity.getInspectionResultSeventeen())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultEighteen, inspectResultEntity.getInspectionResultEighteen())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultNineteen, inspectResultEntity.getInspectionResultNineteen())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultTwenty, inspectResultEntity.getInspectionResultTwenty())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultTwentyOne, inspectResultEntity.getInspectionResultTwentyOne())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultTwentyTwo, inspectResultEntity.getInspectionResultTwentyTwo())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultTwentyThree, inspectResultEntity.getInspectionResultTwentyThree())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultTwentyFour, inspectResultEntity.getInspectionResultTwentyFour())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultTwentyFive, inspectResultEntity.getInspectionResultTwentyFive())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultTwentySix, inspectResultEntity.getInspectionResultTwentySix())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultTwentySeven, inspectResultEntity.getInspectionResultTwentySeven())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultTwentyEight, inspectResultEntity.getInspectionResultTwentyEight())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultTwentyNine, inspectResultEntity.getInspectionResultTwentyNine())
                .set(WorkOrderProcedureInspectResultEntity::getInspectionResultThirty, inspectResultEntity.getInspectionResultThirty())
                .set(WorkOrderProcedureInspectResultEntity::getUpdateBy, username)
                .set(WorkOrderProcedureInspectResultEntity::getUpdateTime, new Date())
                .update();
    }


}
