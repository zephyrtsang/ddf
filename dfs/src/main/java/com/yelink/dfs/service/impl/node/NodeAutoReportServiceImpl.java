package com.yelink.dfs.service.impl.node;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.node.NodeFieldInputTypeEnum;
import com.yelink.dfs.constant.node.NodeReportStateEnum;
import com.yelink.dfs.constant.node.ReportBillTypeEnum;
import com.yelink.dfs.constant.node.ReportNodeTypeEnum;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfs.entity.node.NodeDefinitionEntity;
import com.yelink.dfs.entity.node.NodeProcessReportRecordEntity;
import com.yelink.dfs.entity.node.NodeSequenceEntity;
import com.yelink.dfs.entity.node.SaleOrderNodeConfigureEntity;
import com.yelink.dfs.entity.node.dto.FieldValueDTO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.open.v1.aksk.ams.ExtPurchaseInterface;
import com.yelink.dfs.open.v1.aksk.ams.ExtPurchaseRequestInterface;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.node.NodeAutoReportService;
import com.yelink.dfs.service.node.NodeDefinitionService;
import com.yelink.dfs.service.node.NodeProcessReportRecordService;
import com.yelink.dfs.service.node.NodeSequenceService;
import com.yelink.dfs.service.node.SaleOrderNodeConfigureService;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.ams.PurchaseStateEnum;
import com.yelink.dfscommon.dto.ams.open.purchase.SaleOrderListByRequestDTO;
import com.yelink.dfscommon.dto.ams.purchase.PurchaseOpenSelectDTO;
import com.yelink.dfscommon.dto.ams.purchase.PurchaseRequestOpenSelectDTO;
import com.yelink.dfscommon.entity.ams.PurchaseEntity;
import com.yelink.dfscommon.entity.ams.PurchaseRequestEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * 自动上报节点数据处理
 *
 * @author xiong
 * @Date 2022-04-25 15:49
 */
@Slf4j
@Service
public class NodeAutoReportServiceImpl implements NodeAutoReportService {
    @Autowired
    private OrderWorkOrderService orderWorkOrderService;
    @Autowired
    private SaleOrderNodeConfigureService saleOrderNodeConfigureService;
    @Autowired
    private NodeSequenceService nodeSequenceService;
    @Autowired
    private NodeProcessReportRecordService reportRecordService;
    @Autowired
    private NodeDefinitionService definitionService;
    @Autowired
    private NodeDefinitionService nodeDefinitionService;
    @Autowired
    protected MessagePushToKafkaService messagePushToKafkaService;
    @Autowired
    private ExtPurchaseInterface extPurchaseInterface;
    @Autowired
    private ExtPurchaseRequestInterface extPurchaseRequestInterface;

    /**
     * ######采购环节#####################################
     * 采购单自动上报
     *
     * @return
     */
    @Async
    @Override
    public void purchaseAutoReport(PurchaseEntity purchaseEntity) {
        if (purchaseEntity == null
                || StringUtils.isBlank(purchaseEntity.getRequestCode())
                || PurchaseStateEnum.CREATED.getCode() == purchaseEntity.getState()
                || PurchaseStateEnum.CANCELED.getCode() == purchaseEntity.getState()) {
            return;
        }
        // 采购需求单
        List<String> requestCodes = Arrays.asList(purchaseEntity.getRequestCode().split(Constant.SEP));
        // 通过采购需求单查询关联的销售订单编号
        List<String> saleOrderNumberLists = extPurchaseRequestInterface.getOrderListByPurchaseRequest(SaleOrderListByRequestDTO.builder().requestNumbers(requestCodes).relateType(OrderNumTypeEnum.SALE_ORDER.getTypeCode()).build());
        if (CollectionUtils.isEmpty(saleOrderNumberLists)) {
            return;
        }

        //查询销售订单配置绑定
        LambdaQueryWrapper<SaleOrderNodeConfigureEntity> configureWrapper = new LambdaQueryWrapper<>();
        configureWrapper.in(SaleOrderNodeConfigureEntity::getSaleOrderNumber, saleOrderNumberLists);
        List<SaleOrderNodeConfigureEntity> configureEntities = saleOrderNodeConfigureService.list(configureWrapper);
        if (CollectionUtils.isEmpty(configureEntities)) {
            return;
        }
        //销售订单下所有物料的配置的所有节点都更新
        //查询订单下所有节点
        List<String> collect = configureEntities.stream().map(SaleOrderNodeConfigureEntity::getNodeConfigureCode).distinct().collect(Collectors.toList());
        LambdaQueryWrapper<NodeSequenceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(NodeSequenceEntity::getNodeConfigureCode, collect);
        List<NodeSequenceEntity> nodeSequenceEntities = nodeSequenceService.list(wrapper);
        //过滤采购节点
        String orderType = ReportBillTypeEnum.PURCHASE_ORDER.getType();
        List<NodeSequenceEntity> entities = nodeSequenceEntities.stream()
                .filter(o -> filterNodeByReportBill(o.getNodeDefinitionCode(), orderType)).collect(Collectors.toList());
        insertRecordForPurchase(configureEntities, entities);
    }

    /**
     * 插入记录
     *
     * @param configureEntities
     * @param sequenceEntityList
     */
    private void insertRecordForPurchase(List<SaleOrderNodeConfigureEntity> configureEntities, List<NodeSequenceEntity> sequenceEntityList) {
        if (CollectionUtils.isEmpty(sequenceEntityList)) {
            return;
        }
        Map<String, List<NodeSequenceEntity>> map = sequenceEntityList.stream().collect(Collectors.groupingBy(NodeSequenceEntity::getNodeConfigureCode));
        List<NodeProcessReportRecordEntity> list = new ArrayList<>();
        Date now = new Date();
        for (SaleOrderNodeConfigureEntity configureEntity : configureEntities) {
            String saleOrderNumber = configureEntity.getSaleOrderNumber();
            String configureCode = configureEntity.getNodeConfigureCode();
            List<NodeSequenceEntity> sequenceEntities = map.get(configureCode);
            if (CollectionUtils.isEmpty(sequenceEntities)) {
                continue;
            }
            //销售订单获取所有的采购单
            List<PurchaseEntity> purchaseEntities = getAllPurchaseBySaleOrder(saleOrderNumber);
            if (CollectionUtils.isEmpty(purchaseEntities)) {
                continue;
            }
            String materialCode = configureEntity.getMaterialCode();
            Integer state = getRecordStateForPurchase(purchaseEntities);
            Double process = getRecordProcessForPurchase(purchaseEntities);
            String dataJson = getRecordDataJsonForPurchase(purchaseEntities);
            for (NodeSequenceEntity sequenceEntity : sequenceEntities) {
                String nodeDefinitionCode = sequenceEntity.getNodeDefinitionCode();
                String nodeDefinitionName = sequenceEntity.getNodeDefinitionName();
                //产品经理说自动上报的节点不处理上报子类型
                NodeProcessReportRecordEntity build = NodeProcessReportRecordEntity.builder()
                        .saleOrderNumber(saleOrderNumber)
                        .materialCode(materialCode)
                        .nodeConfigureCode(configureCode)
                        .nodeDefinitionCode(nodeDefinitionCode)
                        .nodeDefinitionName(nodeDefinitionName)
                        .state(state)
                        .process(process)
                        .dataJson(dataJson)
                        .createTime(now)
                        .build();
                list.add(build);
            }
        }
        reportRecordService.saveBatch(list);
    }

    /**
     * 获取所有的采购单
     *
     * @param saleOrderNumber
     * @return
     */
    private List<PurchaseEntity> getAllPurchaseBySaleOrder(String saleOrderNumber) {
        PageResult<PurchaseRequestEntity> pageResult = extPurchaseRequestInterface.getPage(PurchaseRequestOpenSelectDTO.builder().orderNum(saleOrderNumber).build());
        if (CollectionUtils.isEmpty(pageResult.getRecords())) {
            return new ArrayList<>();
        }
        List<String> requestCodes = pageResult.getRecords().stream().map(PurchaseRequestEntity::getRequestNum).collect(Collectors.toList());
        PurchaseOpenSelectDTO build = PurchaseOpenSelectDTO.builder()
                .state(PurchaseStateEnum.RELEASED.getCode() + Constant.SEP + PurchaseStateEnum.FINISHED.getCode() + Constant.SEP + PurchaseStateEnum.CLOSED.getCode())
                .requestCodes(requestCodes)
                .build();
        PageResult<PurchaseEntity> page = extPurchaseInterface.getPage(build);

        return page.getRecords();
    }

    /**
     * 采购获取节点状态
     *
     * @param list
     * @return
     */
    private Integer getRecordStateForPurchase(List<PurchaseEntity> list) {
        long count = list.stream().map(PurchaseEntity::getState).filter(state -> PurchaseStateEnum.RELEASED.getCode() == state).count();
        if (count > 0) {
            //还有未完成的
            list.sort(Comparator.comparing(PurchaseEntity::getPlanTime).reversed());
            Date planTime = list.get(0).getPlanTime();
            Date now = new Date();
            return now.before(planTime) ? NodeReportStateEnum.IN_PROGRESS.getCode() : NodeReportStateEnum.DELAY_IN_PROGRESS.getCode();
        }
        list.sort(Comparator.comparing(PurchaseEntity::getPlanTime).reversed());
        Date planTime = list.get(0).getPlanTime();
        list.sort(Comparator.comparing(PurchaseEntity::getRealTime, Comparator.nullsFirst(Date::compareTo)).reversed());
        Date realTime = list.get(0).getRealTime();
        if (realTime == null) {
            return NodeReportStateEnum.COMPLETED.getCode();
        }
        return realTime.before(planTime) ? NodeReportStateEnum.COMPLETED.getCode() : NodeReportStateEnum.DELAY_COMPLETED.getCode();
    }

    /**
     * 采购获取节点进度
     *
     * @param list
     * @return
     */
    private Double getRecordProcessForPurchase(List<PurchaseEntity> list) {
        long count = list.stream().map(PurchaseEntity::getState)
                .filter(state -> PurchaseStateEnum.FINISHED.getCode() == state || PurchaseStateEnum.CLOSED.getCode() == state).count();
        double value = BigDecimal.valueOf(count).divide(BigDecimal.valueOf(list.size()), 2, BigDecimal.ROUND_HALF_UP).doubleValue();
        return value * 100;
    }

    /**
     * 采购获取节点字段json
     * 计划时间：计划开始取采购订单最早生效的时间（年月日），计划完成取计划完成采购时间（取最晚的时间，年月日）
     * 实际时间：实际开始取采购订单最早的生效时间（年月日），实际完成取最晚的完成时间（年月日）
     * 计划工时：最晚的计划完成采购时间与最早的采购订单生效时间的工时差（后台计算为天+小时，取整）
     * 实际工时：采购订单都完成了，取采购订单最晚的完成时间与最早的采购订单生效时间的工时差（后台计算为天+小时，取整）
     *
     * @param list
     * @return
     */
    private String getRecordDataJsonForPurchase(List<PurchaseEntity> list) {
        //(产品经理原话)采购订单的计划开始时间在系统取不到，采购订单在生效时也没有保存生效时间，那就去取采购订单创建的时间作为采购订单计划开始时间
        List<FieldValueDTO> dtos = new ArrayList<>();
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        //最早计划开始时间
        list.sort(Comparator.comparing(PurchaseEntity::getCreateTime));
        Date createTime = list.get(0).getCreateTime();
        dtos.add(FieldValueDTO.builder()
                .name("计划开始时间")
                .value(format.format(createTime))
                .type(NodeFieldInputTypeEnum.DATE.getCode())
                .build());
        //最晚计划完成时间
        list.sort(Comparator.comparing(PurchaseEntity::getPlanTime).reversed());
        Date planTime = list.get(0).getPlanTime();
        dtos.add(FieldValueDTO.builder()
                .name("计划完成时间")
                .value(format.format(planTime))
                .type(NodeFieldInputTypeEnum.DATE.getCode())
                .build());
        //最晚实际完成时间
        list.sort(Comparator.comparing(PurchaseEntity::getRealTime, Comparator.nullsFirst(Date::compareTo)).reversed());
        Date realTime = list.get(0).getRealTime();
        String realTimeStr = realTime == null ? "--" : format.format(realTime);
        dtos.add(FieldValueDTO.builder()
                .name("实际开始时间")
                .value(format.format(createTime))
                .type(NodeFieldInputTypeEnum.DATE.getCode())
                .build());
        dtos.add(FieldValueDTO.builder()
                .name("实际完成时间")
                .value(realTimeStr)
                .type(NodeFieldInputTypeEnum.DATE.getCode())
                .build());
        //计划工时
        long planTimes = planTime.getTime() - createTime.getTime();
        dtos.add(FieldValueDTO.builder()
                .name("计划工时")
                .value(DateUtil.millisecondToString(planTimes))
                .type(NodeFieldInputTypeEnum.TEXT.getCode())
                .build());
        //实际工时
        if (realTime != null) {
            long actualTimes = realTime.getTime() - createTime.getTime();
            dtos.add(FieldValueDTO.builder()
                    .name("实际工时")
                    .value(DateUtil.millisecondToString(actualTimes))
                    .type(NodeFieldInputTypeEnum.TEXT.getCode())
                    .build());
        } else {
            dtos.add(FieldValueDTO.builder()
                    .name("实际工时")
                    .value("--")
                    .type(NodeFieldInputTypeEnum.TEXT.getCode())
                    .build());
        }
        return JSONObject.toJSONString(dtos);
    }

    /**
     * ######生产环节#####################################
     * 生产工单自动上报
     *
     * @return
     */
    @Async
    @Override
    public void workOrderAutoReport(WorkOrderEntity workOrderEntity) {
        if (StringUtils.isNotBlank(workOrderEntity.getPnumber())
                || WorkOrderStateEnum.CREATED.getCode().equals(workOrderEntity.getState())
                || WorkOrderStateEnum.RELEASED.getCode().equals(workOrderEntity.getState())
                || WorkOrderStateEnum.CANCELED.getCode().equals(workOrderEntity.getState())) {
            log.info("工单为父工单或工单未投产");
            return;
        }
        //发布消息到kafka
        pushNodeMessage(workOrderEntity);
        String materialCode = workOrderEntity.getMaterialCode();
        //查询销售订单
        List<SaleOrderEntity> saleOrders = orderWorkOrderService.saleOrderListByWorkId(workOrderEntity);
        //查询生产工单关联的生产订单关联的销售订单
        List<SaleOrderEntity> orderEntities = orderWorkOrderService.listSaleOrderByWorkIdOfProductOrder(workOrderEntity.getWorkOrderId());
        saleOrders.addAll(orderEntities);
        if (CollectionUtils.isEmpty(saleOrders)) {
            return;
        }
        //查询销售订单和物料的配置绑定
        List<String> orders = saleOrders.stream().map(SaleOrderEntity::getSaleOrderNumber).distinct().collect(Collectors.toList());
        LambdaQueryWrapper<SaleOrderNodeConfigureEntity> configureWrapper = new LambdaQueryWrapper<>();
        configureWrapper.eq(SaleOrderNodeConfigureEntity::getMaterialCode, materialCode)
                .in(SaleOrderNodeConfigureEntity::getSaleOrderNumber, orders);
        List<SaleOrderNodeConfigureEntity> configureEntities = saleOrderNodeConfigureService.list(configureWrapper);
        if (CollectionUtils.isEmpty(configureEntities)) {
            return;
        }
        //销售订单下所有物料的配置的所有节点都更新
        //查询订单下所有节点
        List<String> collect = configureEntities.stream().map(SaleOrderNodeConfigureEntity::getNodeConfigureCode).distinct().collect(Collectors.toList());
        LambdaQueryWrapper<NodeSequenceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(NodeSequenceEntity::getNodeConfigureCode, collect);
        List<NodeSequenceEntity> nodeSequenceEntities = nodeSequenceService.list(wrapper);
        //过滤工单节点
        String orderType = ReportBillTypeEnum.WORK_ORDER.getType();
        List<NodeSequenceEntity> entities = nodeSequenceEntities.stream()
                .filter(o -> filterNodeByReportBill(o.getNodeDefinitionCode(), orderType)).collect(Collectors.toList());
        insertRecordForWorkOrder(configureEntities, entities);
    }

    private void insertRecordForWorkOrder(List<SaleOrderNodeConfigureEntity> configureEntities, List<NodeSequenceEntity> sequenceEntityList) {
        if (CollectionUtils.isEmpty(sequenceEntityList)) {
            return;
        }
        Map<String, List<NodeSequenceEntity>> map = sequenceEntityList.stream().collect(Collectors.groupingBy(NodeSequenceEntity::getNodeConfigureCode));
        List<NodeProcessReportRecordEntity> list = new ArrayList<>();
        Date now = new Date();
        for (SaleOrderNodeConfigureEntity configureEntity : configureEntities) {
            String saleOrderNumber = configureEntity.getSaleOrderNumber();
            String configureCode = configureEntity.getNodeConfigureCode();
            String materialCode = configureEntity.getMaterialCode();
            List<NodeSequenceEntity> sequenceEntities = map.get(configureCode);
            if (CollectionUtils.isEmpty(sequenceEntities)) {
                continue;
            }
            //销售订单获取所有工单
            List<WorkOrderEntity> workOrderEntities = orderWorkOrderService.listWorkOrderByOrderAndType(saleOrderNumber, OrderNumTypeEnum.SALE_ORDER.getTypeCode());
            //获取销售订单关联的生产订单，在查询生产订单关联的工单
            List<WorkOrderEntity> workOrders = orderWorkOrderService.listWorkOrderOfProductOrderBySaleOrder(saleOrderNumber);
            workOrderEntities.addAll(workOrders);
            //过滤子工单、创建和取消状态工单,物料不同的工单
            List<WorkOrderEntity> collect = workOrderEntities.stream().filter(o -> StringUtils.isBlank(o.getPnumber())
                    && !WorkOrderStateEnum.CREATED.getCode().equals(o.getState())
                    && !WorkOrderStateEnum.RELEASED.getCode().equals(o.getState())
                    && !WorkOrderStateEnum.CANCELED.getCode().equals(o.getState())
                    && materialCode.equals(o.getMaterialCode()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(collect)) {
                continue;
            }
            Integer state = getRecordStateForWorkOrder(collect);
            Double process = getRecordProcessForWorkOrder(collect);
            String dataJson = getRecordDataJsonForWorkOrder(collect);
            for (NodeSequenceEntity sequenceEntity : sequenceEntities) {
                String nodeDefinitionCode = sequenceEntity.getNodeDefinitionCode();
                String nodeDefinitionName = sequenceEntity.getNodeDefinitionName();
                //产品经理说自动上报的节点不处理上报子类型
                NodeProcessReportRecordEntity build = NodeProcessReportRecordEntity.builder()
                        .saleOrderNumber(saleOrderNumber)
                        .materialCode(materialCode)
                        .nodeConfigureCode(configureCode)
                        .nodeDefinitionCode(nodeDefinitionCode)
                        .nodeDefinitionName(nodeDefinitionName)
                        .state(state)
                        .process(process)
                        .dataJson(dataJson)
                        .createTime(now)
                        .build();
                list.add(build);
            }
        }
        reportRecordService.saveBatch(list);
    }

    /**
     * 工单获取节点状态
     *
     * @param list
     * @return
     */
    private Integer getRecordStateForWorkOrder(List<WorkOrderEntity> list) {
        long count = list.stream().map(WorkOrderEntity::getState).filter(state -> WorkOrderStateEnum.RELEASED.getCode().equals(state)
                || WorkOrderStateEnum.INVESTMENT.getCode().equals(state) || WorkOrderStateEnum.HANG_UP.getCode().equals(state)).count();
        if (count > 0) {
            //还有未完成的
            list.sort(Comparator.comparing(WorkOrderEntity::getEndDate).reversed());
            Date endDate = list.get(0).getEndDate();
            Date now = new Date();
            return now.before(endDate) ? NodeReportStateEnum.IN_PROGRESS.getCode() : NodeReportStateEnum.DELAY_IN_PROGRESS.getCode();
        }
        //最晚计划完成时间
        list.sort(Comparator.comparing(WorkOrderEntity::getEndDate).reversed());
        Date endDate = list.get(0).getEndDate();
        //最晚实际完成时间
        list.sort(Comparator.comparing(WorkOrderEntity::getActualEndDate, Comparator.nullsFirst(Date::compareTo)).reversed());
        Date actualEndDate = list.get(0).getActualEndDate();
        if (actualEndDate == null) {
            return NodeReportStateEnum.COMPLETED.getCode();
        }
        return actualEndDate.before(endDate) ? NodeReportStateEnum.COMPLETED.getCode() : NodeReportStateEnum.DELAY_COMPLETED.getCode();
    }

    /**
     * 工单获取节点进度
     * 进度：该销售订单关联的所有生产工单（主生产工单，生效、投产、挂起、完成；可能有多张），所有工单已完成数量/所有工单计划完成数量，%取整。
     *
     * @param list
     * @return
     */
    private Double getRecordProcessForWorkOrder(List<WorkOrderEntity> list) {
        double finishCount = list.stream().mapToDouble(WorkOrderEntity::getFinishCount).filter(Objects::nonNull).sum();
        double planQuantity = list.stream().mapToDouble(WorkOrderEntity::getPlanQuantity).filter(Objects::nonNull).sum();
        double value = BigDecimal.valueOf(finishCount).divide(BigDecimal.valueOf(planQuantity), 2, BigDecimal.ROUND_HALF_UP).doubleValue();
        log.error("工单进度：完成数:{},计划数：{},进度:{}", finishCount, planQuantity, value * 100);
        return value * 100;
    }

    /**
     * 采购获取节点字段json
     * 计划时间：该销售订单关联的所有生产工单（主生产工单，生效、投产、挂起、完成；可能有多张），所有工单计划开始时间最早的时间、计划完成时间最晚的时间。
     * ④实际时间：接上，该工单集实际开始时间（取投产时间最早的）、实际结束时间（取完成时间最晚的，有就显示，没有就空着）
     * ⑤计划工时：该销售订单关联的所有生产工单（主生产工单，生效、投产、挂起、完成；可能有多张），计划工时之和（后端是小时，前端换算成天+小时）
     * ⑥实际工时：该销售订单关联的所有生产工单（主生产工单，生效、投产、挂起、完成；可能有多张），实际工时之和（后端是小时，前端换算成天+小时）
     *
     * @param list
     * @return
     */
    private String getRecordDataJsonForWorkOrder(List<WorkOrderEntity> list) {
        //最早计划开始时间
        list.sort(Comparator.comparing(WorkOrderEntity::getState));
        Date startDate = list.get(0).getStartDate();
        //最晚计划完成时间
        list.sort(Comparator.comparing(WorkOrderEntity::getState).reversed());
        Date endDate = list.get(0).getEndDate();
        //最早实际开始时间
        list.sort(Comparator.comparing(WorkOrderEntity::getActualStartDate, Comparator.nullsLast(Date::compareTo)));
        Date actualStartDate = list.get(0).getActualStartDate();
        //最晚实际完成时间
        list.sort(Comparator.comparing(WorkOrderEntity::getActualEndDate, Comparator.nullsFirst(Date::compareTo)).reversed());
        Date actualEndDate = list.get(0).getActualEndDate();
        //计划工时
        long planTotal = 0;
        long actualTotal = 0;
        for (WorkOrderEntity entity : list) {
            planTotal += entity.getEndDate().getTime() - entity.getStartDate().getTime();
            Date actualStartDate1 = entity.getActualStartDate();
            Date actualEndDate1 = entity.getActualEndDate();
            if (actualEndDate1 != null && actualStartDate1 != null) {
                actualTotal += actualEndDate1.getTime() - actualStartDate1.getTime();
            }
        }
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        String actualStartStr = actualStartDate == null ? "--" : format.format(actualStartDate);
        String actualEndStr = actualEndDate == null ? "--" : format.format(actualEndDate);
        String planHours = DateUtil.millisecondToString(planTotal);
        String actualHours = actualTotal == 0 ? "--" : DateUtil.millisecondToString(actualTotal);
        List<FieldValueDTO> dtos = new ArrayList<>();
        dtos.add(FieldValueDTO.builder()
                .name("计划开始时间")
                .value(format.format(startDate))
                .type(NodeFieldInputTypeEnum.DATE.getCode())
                .build());
        dtos.add(FieldValueDTO.builder()
                .name("计划完成时间")
                .value(format.format(endDate))
                .type(NodeFieldInputTypeEnum.DATE.getCode())
                .build());
        dtos.add(FieldValueDTO.builder()
                .name("实际开始时间")
                .value(actualStartStr)
                .type(NodeFieldInputTypeEnum.DATE.getCode())
                .build());
        dtos.add(FieldValueDTO.builder()
                .name("实际完成时间")
                .value(actualEndStr)
                .type(NodeFieldInputTypeEnum.DATE.getCode())
                .build());
        dtos.add(FieldValueDTO.builder()
                .name("计划工时")
                .value(planHours)
                .type(NodeFieldInputTypeEnum.TEXT.getCode())
                .build());
        dtos.add(FieldValueDTO.builder()
                .name("实际工时")
                .value(actualHours)
                .type(NodeFieldInputTypeEnum.TEXT.getCode())
                .build());
        return JSONObject.toJSONString(dtos);
    }


    /**
     * 过滤单据节点
     *
     * @param definitionCode
     * @param reportBill
     * @return
     */
    private boolean filterNodeByReportBill(String definitionCode, String reportBill) {
        if (StringUtils.isAnyBlank(definitionCode, reportBill)) {
            return false;
        }
        LambdaQueryWrapper<NodeDefinitionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NodeDefinitionEntity::getNodeDefinitionCode, definitionCode)
                .eq(NodeDefinitionEntity::getReportType, ReportNodeTypeEnum.BILL.getType())
                .eq(NodeDefinitionEntity::getReportBill, reportBill)
                .last("limit 1");
        NodeDefinitionEntity entity = definitionService.getOne(wrapper);
        return entity != null;

    }


    /**
     * 匹配规则进行发送消息到doc
     * 状态变化的时候才需要调用此方法去推送节点信息上报
     *
     * @param newEntity
     */
    private void pushNodeMessage(WorkOrderEntity newEntity) {
        //转为扩展类
        NodeExtendDTO nodeExtendDTO = JSONObject.parseObject(JSON.toJSONString(newEntity), NodeExtendDTO.class);

        //1、判断生产订单是否关联销售订单
        //通过生产工单-》生产订单 -》销售订单编号
        if (StringUtils.isBlank(nodeExtendDTO.getSaleOrderNumber())) {
            List<SaleOrderEntity> saleOrders = orderWorkOrderService.listSaleOrderByWorkIdOfProductOrder(nodeExtendDTO.getWorkOrderId());
            if (!CollectionUtils.isEmpty(saleOrders)) {
                nodeExtendDTO.setSaleOrderNumber(saleOrders.stream().map(SaleOrderEntity::getSaleOrderNumber).collect(Collectors.joining(",")));
            }
        }
        String saleOrderNumber = nodeExtendDTO.getSaleOrderNumber();
        if (StringUtils.isNotBlank(saleOrderNumber)) {
            //2、获取关联的销售订单 节点配置code,只要一个规则匹配到就发送消息 ->涉及到主生产工单（物料也要保持一致）
            List<SaleOrderNodeConfigureEntity> saleOrderNodeConfigureEntities = saleOrderNodeConfigureService.selectBySaleOrderNumbers(saleOrderNumber);
            if (CollectionUtils.isEmpty(saleOrderNodeConfigureEntities)) {
                return;
            }
            log.debug("生产订单关联的销售订单的节点配置:{}", JSONObject.toJSONString(saleOrderNodeConfigureEntities));
            for (SaleOrderNodeConfigureEntity saleOrderNodeConfigureEntity : saleOrderNodeConfigureEntities) {
                // 3、通过节点配置code获取节点列表，判断是否包含生产工单，单据自动上报节点 - 》关联多个生产订单发送多条消息
                if (!saleOrderNodeConfigureEntity.getMaterialCode().equals(nodeExtendDTO.getMaterialCode())) {
                    log.debug("物料不匹配，涉及到主生产工单（物料也要保持一致）：{}", JSONObject.toJSONString(nodeExtendDTO));
                    continue;
                }
                //查询节点配置对应的节点列表
                List<NodeSequenceEntity> list = nodeSequenceService.selectByNodeConfigureCode(saleOrderNodeConfigureEntity.getNodeConfigureCode());
                log.debug("节点配置获取到节点顺序信息列表:{}", JSONObject.toJSONString(list));
                //根据节点列表查询到节点详细信息
                for (NodeSequenceEntity nodeSequenceEntity : list) {
                    NodeDefinitionEntity nodeDefinitionEntity = nodeDefinitionService.getByNodeDefinition(nodeSequenceEntity.getNodeDefinitionCode());
                    log.debug("节点定义详细信息:{}", JSONObject.toJSONString(nodeDefinitionEntity));
                    if (nodeDefinitionEntity.getReportType().equals(ReportNodeTypeEnum.BILL.getType()) &&
                            ReportBillTypeEnum.WORK_ORDER.getType().equals(nodeDefinitionEntity.getReportBill())) {
                        //设置匹配到的销售订单编号
                        nodeExtendDTO.setSaleOrderNumber(saleOrderNodeConfigureEntity.getSaleOrderNumber());
                        nodeExtendDTO.setNodeDefinitionCode(nodeDefinitionEntity.getNodeDefinitionCode());
                        nodeExtendDTO.setNodeDefinitionName(nodeDefinitionEntity.getNodeDefinitionName());
                        nodeExtendDTO.setConfigureCode(nodeSequenceEntity.getNodeConfigureCode());
                        log.info("单据上报信息节点匹配成功，推送生产工单节点上报消息");
                        //4、匹配成功，推送节点上报数据信息
                        messagePushToKafkaService.pushNewMessage(nodeExtendDTO, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.WORK_ORDER_UPDATE_NODE_MESSAGE);
                    }
                }
            }
            return;
        }
        log.info("该生产工单未关联销售订单，无需匹配规则");
    }

    @EqualsAndHashCode(callSuper = true)
    @Data
    private static class NodeExtendDTO extends WorkOrderEntity {
        /**
         * 节点定义code
         */
        private String nodeDefinitionCode;

        /**
         * 节点定义名称
         */
        private String nodeDefinitionName;

        /**
         * 配置代码
         */
        private String configureCode;

    }

}
