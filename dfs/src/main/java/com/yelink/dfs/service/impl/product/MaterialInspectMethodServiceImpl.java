package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ReportType;
import com.yelink.dfs.constant.product.InspectTriggerConditionEnum;
import com.yelink.dfs.constant.product.MaterialInspectMethodEnum;
import com.yelink.dfs.entity.order.OrderWorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderInspectSheetCheckRecordEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.product.CraftProcedureInspectControllerEntity;
import com.yelink.dfscommon.entity.dfs.material.MaterialInspectMethodEntity;
import com.yelink.dfscommon.entity.dfs.material.MaterialInspectTriggerConditionEntity;
import com.yelink.dfs.entity.product.dto.CheckInspectSchemeDTO;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.mapper.order.WorkOrderMapper;
import com.yelink.dfs.mapper.product.MaterialInspectMethodMapper;
import com.yelink.dfs.open.v1.aksk.qms.ExtInspectionSheetInterface;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfs.service.order.WorkOrderInspectSheetCheckRecordService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.product.CraftProcedureInspectControllerService;
import com.yelink.dfs.service.product.MaterialInspectMethodService;
import com.yelink.dfs.service.product.MaterialInspectTriggerConditionService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.qms.InspectionSheetConclusionEnum;
import com.yelink.dfscommon.dto.qms.InspectionSheetSelectDTO;
import com.yelink.dfscommon.entity.qms.InspectionSheetEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.utils.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
@Service
public class MaterialInspectMethodServiceImpl extends ServiceImpl<MaterialInspectMethodMapper, MaterialInspectMethodEntity> implements MaterialInspectMethodService {

    @Resource
    private OrderWorkOrderService orderWorkOrderService;
    @Resource
    private ExtInspectionSheetInterface extInspectionSheetInterface;
    @Resource
    private WorkOrderMapper workOrderMapper;
    @Resource
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;
    @Resource
    private CraftProcedureInspectControllerService craftProcedureInspectControllerService;
    @Resource
    private MaterialInspectTriggerConditionService inspectTriggerConditionService;
    @Resource
    @Lazy
    private ReportLineService reportLineService;
    @Resource
    private DictService dictService;
    @Resource
    private WorkOrderInspectSheetCheckRecordService checkRecordService;


    /**
     * 读取产品检验控制配置，工艺工序的检验方案控制配置（检验对应检验类型的送检单，合格才能通过）
     * 场景：工单投产/报工/完工
     * 逻辑：
     * 1、首次报工校验，只要存在一个合格的检验单就算通过
     * 2、每次报工校验：与检验单做绑定操作，只要存在一个合格的检验单就算通过，已经绑定过的检验单不能用作下一次检验
     * 3、跨天时校验： 与创建时间大于等于当天0点的检验单做校验，只要存在一个合格的检验单就算通过，已经绑定过的检验单不能用作下一次检验，合格后当天内无需再次校验
     * 4、首班时间校验：与创建时间大于等于首班时间点的 检验单做校验，只要存在一个合格的检验单就算通过，已经绑定过的检验单不能用作下一次检验，合格后再跨首班时间前都无需再次校验
     * 5、投产和报工当前仅支持一次校验，只要存在一个合格的检验单就算通过
     *
     * @param dto entity                          简单的工单信息
     *            materialInspectMethodCode       物料检验方案控制方式
     *            craftProcedureInspectMethodCode 工艺工序检验方案控制方式
     *            abnormalBehavior                异常行为（投产/报工/完工）
     * @return
     */
    @Override
    public void checkInspectSchemeController(CheckInspectSchemeDTO dto) {
        WorkOrderEntity workOrderEntity = dto.getWorkOrderEntity();
        // 物料检验
        materialInspect(dto, workOrderEntity);
        // 获取工艺工序方案控制配置
        List<WorkOrderProcedureRelationEntity> procedureRelationEntities = workOrderProcedureRelationService.lambdaQuery().eq(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber()).list();
        if (!CollectionUtils.isEmpty(procedureRelationEntities)) {
            List<Integer> craftProcedureIds = procedureRelationEntities.stream().map(WorkOrderProcedureRelationEntity::getCraftProcedureId).collect(Collectors.toList());
            List<CraftProcedureInspectControllerEntity> inspectControllerEntities = craftProcedureInspectControllerService.lambdaQuery()
                    .in(CraftProcedureInspectControllerEntity::getCraftProcedureId, craftProcedureIds)
                    .like(CraftProcedureInspectControllerEntity::getInspectMethodCode, dto.getCraftProcedureInspectMethodCode())
                    .isNotNull(CraftProcedureInspectControllerEntity::getInspectTriggerConditionCode)
                    .isNotNull(CraftProcedureInspectControllerEntity::getInspectSchemeName)
                    .list();
            for (CraftProcedureInspectControllerEntity inspectControllerEntity : inspectControllerEntities) {
                // 是否允许校验
                List<String> inspectTriggerConditionCodes = Arrays.asList(inspectControllerEntity.getInspectTriggerConditionCode().split(Constant.SEP));
                PageResult<InspectionSheetEntity> page = extInspectionSheetInterface.getList(InspectionSheetSelectDTO.builder().workOrderNumber(workOrderEntity.getWorkOrderNumber()).sheetType(inspectControllerEntity.getInspectTypeName()).build());
                // 检验工单关联的送检单是否为合格
                List<String> inspectMethodCodes = Arrays.asList(inspectControllerEntity.getInspectMethodCode().split(Constant.SEP));
                String inspectMethodName = MaterialInspectMethodEnum.getNameByCode(inspectMethodCodes.get(0));
                checkInspectIsQualified(inspectMethodName, inspectControllerEntity.getInspectTypeName(), page.getRecords(), dto.getAbnormalBehavior(), workOrderEntity, inspectTriggerConditionCodes);
            }
        }
    }

    /**
     * 物料检验
     */
    private void materialInspect(CheckInspectSchemeDTO dto, WorkOrderEntity workOrderEntity) {
        // 获取触发条件，如果返回无则不检验
        List<MaterialInspectTriggerConditionEntity> triggerConditionEntities = inspectTriggerConditionService.lambdaQuery()
                .eq(MaterialInspectTriggerConditionEntity::getMaterialCode, workOrderEntity.getMaterialCode())
                .in(MaterialInspectTriggerConditionEntity::getInspectTriggerConditionCode, dto.getInspectTriggerCodes())
                .list();
        if (CollectionUtils.isEmpty(triggerConditionEntities)) {
            return;
        }
        // 获取物料方案控制配置(MaterialInspectMethodEnum的其中一部分编码共用CraftProcedureInspectMethodEnum)
        List<MaterialInspectMethodEntity> inspectMethodEntities = this.lambdaQuery()
                .eq(MaterialInspectMethodEntity::getMaterialCode, workOrderEntity.getMaterialCode())
                .in(MaterialInspectMethodEntity::getInspectMethodCode, dto.getMaterialInspectMethodCode(), dto.getCraftProcedureInspectMethodCode())
                .list();
        for (MaterialInspectMethodEntity inspectMethodEntity : inspectMethodEntities) {
            // 过滤获取同检验类型下的触发条件
            List<String> inspectTriggerConditionCodes = triggerConditionEntities.stream()
                    .filter(o -> o.getInspectTypeName().equals(inspectMethodEntity.getInspectTypeName()))
                    .map(MaterialInspectTriggerConditionEntity::getInspectTriggerConditionCode)
                    .collect(Collectors.toList());
            // 查询对应检验类型的送检单，如果不符合合格条件，则限制
            String inspectMethodCode = inspectMethodEntity.getInspectMethodCode();
            String inspectMethodName = MaterialInspectMethodEnum.getNameByCode(inspectMethodCode);
            String inspectTypeName = inspectMethodEntity.getInspectTypeName();
            // 生产订单下其中一个生产工单需要校验，则走该逻辑
            if (inspectMethodCode.equals(dto.getMaterialInspectMethodCode())) {
                // 查询对应的生产订单
                OrderWorkOrderEntity orderWorkOrderEntity = orderWorkOrderService.lambdaQuery().eq(OrderWorkOrderEntity::getWorkOrderId, workOrderEntity.getWorkOrderId())
                        .eq(OrderWorkOrderEntity::getOrderType, OrderNumTypeEnum.PRODUCT_ORDER.getTypeCode())
                        .one();
                if (Objects.isNull(orderWorkOrderEntity)) {
                    // 如果为空，则校验本身工单是否校验通过即可
                    PageResult<InspectionSheetEntity> pageResult = extInspectionSheetInterface.getList(InspectionSheetSelectDTO.builder().workOrderNumber(workOrderEntity.getWorkOrderNumber()).sheetType(inspectMethodEntity.getInspectTypeName()).build());
                    // 检验工单关联的送检单是否为合格
                    checkInspectIsQualified(inspectMethodName, inspectTypeName, pageResult.getRecords(), dto.getAbnormalBehavior(), workOrderEntity, inspectTriggerConditionCodes);
                } else {
                    List<Integer> workOrderIds = orderWorkOrderService.lambdaQuery().eq(OrderWorkOrderEntity::getOrderId, orderWorkOrderEntity.getOrderId())
                            .list().stream()
                            .map(OrderWorkOrderEntity::getWorkOrderId).collect(Collectors.toList());
                    Set<String> workOrderNumbers = workOrderMapper.selectBatchIds(workOrderIds).stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toSet());
                    PageResult<InspectionSheetEntity> pageResult = extInspectionSheetInterface.getList(InspectionSheetSelectDTO.builder().workOrderNumbers(workOrderNumbers).sheetType(inspectMethodEntity.getInspectTypeName()).build());
                    // 检验工单关联的送检单是否为合格
                    checkInspectIsQualified(inspectMethodName, inspectTypeName, pageResult.getRecords(), dto.getAbnormalBehavior(), workOrderEntity, inspectTriggerConditionCodes);
                }
            }
            // 如选择检验方式为仅生产工单校验，则该工单投产、报工、完工统一走该逻辑
            else {
                PageResult<InspectionSheetEntity> pageResult = extInspectionSheetInterface.getList(InspectionSheetSelectDTO.builder().workOrderNumber(workOrderEntity.getWorkOrderNumber()).sheetType(inspectMethodEntity.getInspectTypeName()).build());
                // 检验工单关联的送检单是否为合格
                checkInspectIsQualified(inspectMethodName, inspectTypeName, pageResult.getRecords(), dto.getAbnormalBehavior(), workOrderEntity, inspectTriggerConditionCodes);
            }
        }
    }

    /**
     * 检验工单关联的送检单是否为合格
     *
     * @param
     * @return
     */
    private void checkInspectIsQualified(String inspectMethodName, String inspectTypeName, List<InspectionSheetEntity> sheetEntities, String abnormalBehavior,
                                         WorkOrderEntity workOrderEntity, List<String> triggerConditionCodes) {
        if (CollectionUtils.isEmpty(triggerConditionCodes)) {
            return;
        }
        // 检验是否首次报工，首次才检验
        long firstReportCount = triggerConditionCodes.stream().filter(o -> o.equals(InspectTriggerConditionEnum.CHECK_BY_FIRST_REPORT.getCode())).count();
        if (firstReportCount > 0) {
            Long reportCount = reportLineService.lambdaQuery()
                    .eq(ReportLineEntity::getWorkOrder, workOrderEntity.getWorkOrderNumber())
                    .eq(ReportLineEntity::getType, ReportType.REPORT.getType())
                    .count();
            if (reportCount > 0) {
                return;
            }
            checkInspectSheetIsQualified(inspectMethodName, inspectTypeName, sheetEntities, abnormalBehavior);
            return;
        }
        // 每次报工校验：与检验单做绑定操作，只要存在一个合格的检验单就算通过，已经绑定过的检验单不能用作下一次检验
        long everyReportCount = triggerConditionCodes.stream().filter(o -> o.equals(InspectTriggerConditionEnum.CHECK_BY_EVERY_REPORT.getCode())).count();
        if (everyReportCount > 0) {
            // 查询是否存在初检 || 复检为合格的送检单
            List<InspectionSheetEntity> qualifiedSheetEntities = judgeIsExistQualifiedSheets(inspectMethodName, inspectTypeName, sheetEntities, abnormalBehavior);
            // 判断是否还有未使用的送检单
            List<String> inspectionSheetCodes = qualifiedSheetEntities.stream().map(InspectionSheetEntity::getInspectionSheetCode).collect(Collectors.toList());
            List<WorkOrderInspectSheetCheckRecordEntity> checkRecordEntities = checkRecordService.lambdaQuery()
                    .eq(WorkOrderInspectSheetCheckRecordEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber())
                    .eq(WorkOrderInspectSheetCheckRecordEntity::getInspectTriggerConditionCode, InspectTriggerConditionEnum.CHECK_BY_EVERY_REPORT.getCode())
                    .isNull(WorkOrderInspectSheetCheckRecordEntity::getTime)
                    .in(WorkOrderInspectSheetCheckRecordEntity::getInspectSheetCode, inspectionSheetCodes)
                    .list();
            List<String> checkSheetCodes = checkRecordEntities.stream().map(WorkOrderInspectSheetCheckRecordEntity::getInspectSheetCode).collect(Collectors.toList());
            String inspectSheerCode = inspectionSheetCodes.stream().filter(o -> !checkSheetCodes.contains(o)).findFirst().orElse(null);
            if (StringUtils.isBlank(inspectSheerCode)) {
                throw new ResponseException(RespCodeEnum.WORK_ORDER_INSPECT_FAIL.fmtDes(inspectMethodName, inspectTypeName, abnormalBehavior));
            }
            // 保存记录
            WorkOrderInspectSheetCheckRecordEntity build = WorkOrderInspectSheetCheckRecordEntity.builder()
                    .inspectSheetCode(inspectSheerCode)
                    .workOrderNumber(workOrderEntity.getWorkOrderNumber())
                    .inspectTriggerConditionCode(InspectTriggerConditionEnum.CHECK_BY_EVERY_REPORT.getCode())
                    .build();
            checkRecordService.save(build);
            return;
        }

        // 投产/完工操作 走该逻辑直接校验检验单是否有一个合格
        long finishOrInvestCount = triggerConditionCodes.stream().filter(o -> o.equals(InspectTriggerConditionEnum.CHECK_BY_INVEST.getCode()) || o.equals(InspectTriggerConditionEnum.CHECK_BY_FINISH.getCode())).count();
        if (finishOrInvestCount > 0) {
            checkInspectSheetIsQualified(inspectMethodName, inspectTypeName, sheetEntities, abnormalBehavior);
            return;
        }

        // 首班时间校验（与创建时间大于等于首班时间点的 检验单做校验，只要存在一个合格的检验单就算通过，合格后在跨首班时间前都无需再次校验）
        long firstShiftCount = triggerConditionCodes.stream()
                .filter(o -> InspectTriggerConditionEnum.SHIFT_CHANGE_CHECK_BY_REPORT.getCode().equals(o)).count();
        if (firstShiftCount > 0) {
            Date firstShiftTime = dictService.getDayOutputBeginTime(new Date());
            checkInspectSheetIsQualifiedInTime(inspectMethodName, inspectTypeName, sheetEntities, abnormalBehavior, workOrderEntity,
                    firstShiftTime, InspectTriggerConditionEnum.SHIFT_CHANGE_CHECK_BY_REPORT.getCode());
            return;
        }

        // 每日检验 (与创建时间大于等于当天0点的检验单做校验，只要存在一个合格的检验单就算通过，已经绑定过的检验单不能用作下一次检验，合格后当天内无需再次校验)
        long dateTriggerCount = triggerConditionCodes.stream()
                .filter(o -> InspectTriggerConditionEnum.CROSS_NEW_DATE_CHECK_BY_REPORT.getCode().equals(o)).count();
        if (dateTriggerCount > 0) {
            Date date = DateUtil.initDateByDay();
            checkInspectSheetIsQualifiedInTime(inspectMethodName, inspectTypeName, sheetEntities, abnormalBehavior, workOrderEntity,
                    date, InspectTriggerConditionEnum.CROSS_NEW_DATE_CHECK_BY_REPORT.getCode());
            return;
        }
    }

    /**
     * 时间相关的检验逻辑
     */
    private void checkInspectSheetIsQualifiedInTime(String inspectMethodName, String inspectTypeName, List<InspectionSheetEntity> sheetEntities,
                                                    String abnormalBehavior, WorkOrderEntity workOrderEntity, Date time, String inspectTriggerConditionCode) {
        List<InspectionSheetEntity> inspectionSheetEntities = sheetEntities.stream()
                .filter(o -> o.getCreateTime().getTime() >= time.getTime())
                .collect(Collectors.toList());
        // 如果不存在送检单则直接报错
        if (CollectionUtils.isEmpty(inspectionSheetEntities)) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_INSPECT_FAIL.fmtDes(inspectMethodName, inspectTypeName, abnormalBehavior));
        }
        // 判断是否存在检验记录, 存在记录则表明已经校验过一次了，后续无需检验
//        List<String> inspectionSheetCodes = inspectionSheetEntities.stream().map(InspectionSheetEntity::getInspectionSheetCode).collect(Collectors.toList());
//        Long recordCount = checkRecordService.lambdaQuery()
//                .eq(WorkOrderInspectSheetCheckRecordEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber())
//                .eq(WorkOrderInspectSheetCheckRecordEntity::getInspectTriggerConditionCode, inspectTriggerConditionCode)
//                .in(WorkOrderInspectSheetCheckRecordEntity::getInspectSheetCode, inspectionSheetCodes)
//                .ge(WorkOrderInspectSheetCheckRecordEntity::getTime, time).count();
//        if (recordCount > 0) {
//            return;
//        }
        // 查询是否存在初检 || 复检为合格的送检单
        List<InspectionSheetEntity> qualifiedSheetEntities = judgeIsExistQualifiedSheets(inspectMethodName, inspectTypeName, inspectionSheetEntities, abnormalBehavior);
        // 初次检查
        InspectionSheetEntity sheetEntity = qualifiedSheetEntities.stream().filter(inspectionSheetEntity ->
                InspectionSheetConclusionEnum.QUALIFIED.getCode().equals(inspectionSheetEntity.getConclusion())).findFirst().orElse(null);
        if (Objects.isNull(sheetEntity)) {
            // 复检
            InspectionSheetEntity reviewSheetEntity = qualifiedSheetEntities.stream().filter(inspectionSheetEntity ->
                    Objects.equals(InspectionSheetConclusionEnum.QUALIFIED.getCode(), inspectionSheetEntity.getReviewResult())).findFirst().orElse(null);
            if (Objects.isNull(reviewSheetEntity)) {
                throw new ResponseException(RespCodeEnum.WORK_ORDER_INSPECT_FAIL.fmtDes(inspectMethodName, inspectTypeName, abnormalBehavior));
            }
//            WorkOrderInspectSheetCheckRecordEntity build = WorkOrderInspectSheetCheckRecordEntity.builder()
//                    .time(time)
//                    .inspectSheetCode(reviewSheetEntity.getInspectionSheetCode())
//                    .workOrderNumber(workOrderEntity.getWorkOrderNumber())
//                    .inspectTriggerConditionCode(inspectTriggerConditionCode)
//                    .build();
//            checkRecordService.save(build);
        }
//        else {
//            WorkOrderInspectSheetCheckRecordEntity build = WorkOrderInspectSheetCheckRecordEntity.builder()
//                    .time(time)
//                    .inspectSheetCode(sheetEntity.getInspectionSheetCode())
//                    .workOrderNumber(workOrderEntity.getWorkOrderNumber())
//                    .inspectTriggerConditionCode(inspectTriggerConditionCode)
//                    .build();
//            checkRecordService.save(build);
//        }
    }

    /**
     * 正常的校验逻辑
     */
    private void checkInspectSheetIsQualified(String inspectMethodName, String inspectTypeName, List<InspectionSheetEntity> list, String abnormalBehavior) {
        // 查询是否存在初检 || 复检为合格的送检单
        List<InspectionSheetEntity> qualifiedSheetEntities = judgeIsExistQualifiedSheets(inspectMethodName, inspectTypeName, list, abnormalBehavior);
        // 初次检查
        long count = qualifiedSheetEntities.stream().filter(inspectionSheetEntity ->
                InspectionSheetConclusionEnum.QUALIFIED.getCode().equals(inspectionSheetEntity.getConclusion())).count();
        if (count == 0) {
            // 复检
            long reviewCount = qualifiedSheetEntities.stream().filter(inspectionSheetEntity ->
                    Objects.equals(InspectionSheetConclusionEnum.QUALIFIED.getCode(), inspectionSheetEntity.getReviewResult())).count();
            if (reviewCount == 0) {
                throw new ResponseException(RespCodeEnum.WORK_ORDER_INSPECT_FAIL.fmtDes(inspectMethodName, inspectTypeName, abnormalBehavior));
            }
        }
    }

    /**
     * 查询是否存在初检 || 复检为合格的送检单
     */
    private List<InspectionSheetEntity> judgeIsExistQualifiedSheets(String inspectMethodName, String inspectTypeName, List<InspectionSheetEntity> list, String abnormalBehavior) {
        List<InspectionSheetEntity> qualifiedSheetEntities = list.stream()
                .filter(o ->
                        (StringUtils.isNotBlank(o.getConclusion()) && o.getConclusion().equals(InspectionSheetConclusionEnum.QUALIFIED.getCode())) ||
                                (StringUtils.isNotBlank(o.getReviewResult()) && o.getReviewResult().equals(InspectionSheetConclusionEnum.QUALIFIED.getCode()))
                )
                .collect(Collectors.toList());
        // 如果不存在送检单则直接报错
        if (CollectionUtils.isEmpty(qualifiedSheetEntities)) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_INSPECT_FAIL.fmtDes(inspectMethodName, inspectTypeName, abnormalBehavior));
        }
        return qualifiedSheetEntities;
    }
}
