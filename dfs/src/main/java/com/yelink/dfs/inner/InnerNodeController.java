package com.yelink.dfs.inner;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.node.DeliverStatusEnum;
import com.yelink.dfs.constant.node.NodeAddTypeEnum;
import com.yelink.dfs.constant.node.NodeStateEnum;
import com.yelink.dfs.entity.node.NodeConfigureEntity;
import com.yelink.dfs.entity.node.NodeDefinitionEntity;
import com.yelink.dfs.entity.node.NodeProcessReportRecordEntity;
import com.yelink.dfs.entity.node.NodeSequenceEntity;
import com.yelink.dfs.entity.node.SaleOrderNodeConfigureEntity;
import com.yelink.dfs.entity.node.dto.FieldValueDTO;
import com.yelink.dfs.entity.screen.dto.NodeSaleOrderCountDTO;
import com.yelink.dfs.service.node.NodeAutoReportService;
import com.yelink.dfs.service.node.NodeConfigureService;
import com.yelink.dfs.service.node.NodeProcessReportRecordService;
import com.yelink.dfs.service.node.NodeReportFiledService;
import com.yelink.dfs.service.node.NodeSequenceService;
import com.yelink.dfs.service.node.SaleOrderNodeConfigureService;
import com.yelink.dfscommon.api.dfs.NodeInterface;
import com.yelink.dfscommon.entity.ams.PurchaseEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 节点实现接口
 *
 * @author yejiarun
 * @Date 2022/05/07 12:01
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerNodeController implements NodeInterface {

    private SaleOrderNodeConfigureService saleOrderNodeConfigureService;
    private NodeConfigureService nodeConfigureService;
    private NodeSequenceService nodeSequenceService;
    private NodeProcessReportRecordService reportRecordService;
    private NodeReportFiledService reportFiledService;
    private NodeAutoReportService nodeAutoReportService;

    /**
     * 获取工厂配置节点
     *
     * @return
     */
    @Override
    public ResponseData getBaseNodes() {
        List<NodeSequenceEntity> list = getFactoryConfiguration();
        return ResponseData.success(list);
    }

    /**
     * 未完成的销售订单物料行节点
     * 订单大屏左上角增加“全部”按钮，表示目前未完成的销售订单物料行数（即正常数+延期数），大屏默认展示的全部信息，
     * 可通过鼠标、遥控器操作点击全部/正常/延期/累计完成按钮，来查看各自的销售订单物料行明细。
     */
    @Override
    public ResponseData getMaterialNodes(String dataType, Integer current, Integer size) {
        HashMap<String, Function<String, List<Integer>>> map = new HashMap<>();
        map.put("normal", this::getNormalIds);
        map.put("abnormal", this::getAbnormalIds);
        map.put("normalAndAbnormal", this::getNormalAndAbnormalIds);
        map.put("completed", this::getCompletedIds);
        Function<String, List<Integer>> function = map.get(dataType);
        Page<SaleOrderNodeConfigureEntity> page = new Page<>();
        if (function == null) {
            page.setCurrent(current).setSize(size);
            return ResponseData.success(page);
        }
        //获取id
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT);
        String currentStr = LocalDateTime.now().format(formatter);
        List<Integer> apply = function.apply(currentStr);
        List<Integer> ids = apply.stream().skip((current - 1) * size).limit(size).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(ids)) {
            page.setTotal(apply.size()).setCurrent(current).setSize(size);
            return ResponseData.success(page);
        }
        List<SaleOrderNodeConfigureEntity> list = saleOrderNodeConfigureService.listByIds(ids);
        setValueForScreen(list);
        page.setRecords(list).setTotal(apply.size()).setCurrent(current).setSize(size);
        return ResponseData.success(page);
    }

    /**
     * 订单大屏订单数量统计
     *
     * @return
     */
    @Override
    public ResponseData getSaleMaterialCount() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT);
        String currentStr = LocalDateTime.now().format(formatter);
        //正常
        List<Integer> normalIds = getNormalIds(currentStr);
        //延期
        List<Integer> abnormalIds = getAbnormalIds(currentStr);
        //正常+延期
        List<Integer> normalAndAbnormalIds = getNormalAndAbnormalIds(currentStr);
        //完成
        List<Integer> completedIds = getCompletedIds(currentStr);
        NodeSaleOrderCountDTO build = NodeSaleOrderCountDTO.builder()
                .normal(normalIds.size())
                .abnormal(abnormalIds.size())
                .normalAndAbnormal(normalAndAbnormalIds.size())
                .completed(completedIds.size())
                .build();
        return ResponseData.success(build);
    }

    @Override
    public ResponseData purchaseAutoReport(PurchaseEntity purchaseEntity) {
        nodeAutoReportService.purchaseAutoReport(purchaseEntity);
        return ResponseData.success();
    }

    @Override
    public ResponseData workOrderAutoReport(WorkOrderEntity workOrderEntity) {
        com.yelink.dfs.entity.order.WorkOrderEntity entity = JSON.parseObject(JSON.toJSONString(workOrderEntity), com.yelink.dfs.entity.order.WorkOrderEntity.class);
        nodeAutoReportService.workOrderAutoReport(entity);
        return ResponseData.success();
    }

    @Override
    public ResponseData getNodeDefinition(String materialCode, String saleOrderNumber) {
        QueryWrapper<NodeConfigureEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(NodeConfigureEntity::getState, NodeStateEnum.RELEASE.getCode())
                .eq(NodeConfigureEntity::getMaterialCode, materialCode)
                .eq(NodeConfigureEntity::getSaleOrderNumber, saleOrderNumber);
        NodeConfigureEntity nodeConfigureEntity = nodeConfigureService.getOne(queryWrapper);
        List<NodeDefinitionEntity> entityList = nodeConfigureService.getNodeListByConfigureCode(nodeConfigureEntity != null ? nodeConfigureEntity.getConfigureCode() : null);
        if (CollectionUtils.isEmpty(entityList)) {
            log.debug("没有匹配上节点配置");
            return ResponseData.success(new ArrayList<>());
        }
        return ResponseData.success(entityList);
    }

    /**
     * 获取正常的订单id
     *
     * @param currentStr
     * @return
     */
    private List<Integer> getNormalIds(String currentStr) {
        LambdaQueryWrapper<SaleOrderNodeConfigureEntity> normalWrapper = new LambdaQueryWrapper<>();
        normalWrapper.select(SaleOrderNodeConfigureEntity::getId)
                .eq(SaleOrderNodeConfigureEntity::getState, DeliverStatusEnum.EFFECT_STATUS.getValue())
                //实际数量未完成的
                .and(wp -> wp.isNull(SaleOrderNodeConfigureEntity::getActualQuantity)
                        .or().apply("actual_quantity < quantity"))
                //未延期的
                .and(wp -> wp.isNull(SaleOrderNodeConfigureEntity::getDeliveryDate)
                        .ge(SaleOrderNodeConfigureEntity::getPlannedDeliveryDate, currentStr)
                        .or(wp1 -> wp1.isNotNull(SaleOrderNodeConfigureEntity::getDeliveryDate)
                                .apply("planned_delivery_date > delivery_date")))
                .orderByAsc(SaleOrderNodeConfigureEntity::getPlannedDeliveryDate);
        List<SaleOrderNodeConfigureEntity> list = saleOrderNodeConfigureService.list(normalWrapper);
        return list.stream().map(SaleOrderNodeConfigureEntity::getId).collect(Collectors.toList());
    }

    /**
     * 获取异常的列表
     *
     * @param currentStr
     * @return
     */
    private List<Integer> getAbnormalIds(String currentStr) {
        LambdaQueryWrapper<SaleOrderNodeConfigureEntity> abnormalWrapper = new LambdaQueryWrapper<>();
        abnormalWrapper.select(SaleOrderNodeConfigureEntity::getId)
                .eq(SaleOrderNodeConfigureEntity::getState, DeliverStatusEnum.EFFECT_STATUS.getValue())
                //实际数量未完成的
                .and(wp -> wp.isNull(SaleOrderNodeConfigureEntity::getActualQuantity)
                        .or().apply("actual_quantity < quantity"))
                //延期的
                .and(wp -> wp.isNull(SaleOrderNodeConfigureEntity::getDeliveryDate)
                        .lt(SaleOrderNodeConfigureEntity::getPlannedDeliveryDate, currentStr)
                        .or(wp1 -> wp1.isNotNull(SaleOrderNodeConfigureEntity::getDeliveryDate)
                                .apply("planned_delivery_date < delivery_date")))
                .orderByAsc(SaleOrderNodeConfigureEntity::getPlannedDeliveryDate);
        List<SaleOrderNodeConfigureEntity> list = saleOrderNodeConfigureService.list(abnormalWrapper);
        return list.stream().map(SaleOrderNodeConfigureEntity::getId).collect(Collectors.toList());
    }

    /**
     * 获取正常+异常的ids
     *
     * @return
     */
    private List<Integer> getNormalAndAbnormalIds(String currentStr) {
        LambdaQueryWrapper<SaleOrderNodeConfigureEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(SaleOrderNodeConfigureEntity::getId)
                .eq(SaleOrderNodeConfigureEntity::getState, DeliverStatusEnum.EFFECT_STATUS.getValue())
                .and(wp -> wp.isNull(SaleOrderNodeConfigureEntity::getActualQuantity)
                        .or().apply("actual_quantity < quantity"))
                .orderByAsc(SaleOrderNodeConfigureEntity::getPlannedDeliveryDate);
        List<SaleOrderNodeConfigureEntity> list = saleOrderNodeConfigureService.list(wrapper);
        return list.stream().map(SaleOrderNodeConfigureEntity::getId).collect(Collectors.toList());
    }

    /**
     * 获取完成的ids
     * 需求原话：今年累计完成的销售订单物料行有多少
     *
     * @param currentStr
     * @return
     */
    private List<Integer> getCompletedIds(String currentStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT);
        LocalDate localDate = LocalDate.parse(currentStr, formatter);
        LocalDateTime time = LocalDateTime.of(localDate.with(TemporalAdjusters.firstDayOfYear()), LocalTime.MIN);
        String firstDayOfYear = time.format(formatter);
        LambdaQueryWrapper<SaleOrderNodeConfigureEntity> completedWrapper = new LambdaQueryWrapper<>();
        completedWrapper.select(SaleOrderNodeConfigureEntity::getId)
                .eq(SaleOrderNodeConfigureEntity::getState, DeliverStatusEnum.COMPLETE_STATUS.getValue())
                .ge(SaleOrderNodeConfigureEntity::getCreateTime, firstDayOfYear)
                .orderByAsc(SaleOrderNodeConfigureEntity::getPlannedDeliveryDate);
        List<SaleOrderNodeConfigureEntity> list = saleOrderNodeConfigureService.list(completedWrapper);
        return list.stream().map(SaleOrderNodeConfigureEntity::getId).collect(Collectors.toList());
    }

    //#####################大屏处理#####################

    /**
     * 获取工厂配置节点
     *
     * @return
     */
    private List<NodeSequenceEntity> getFactoryConfiguration() {
        LambdaQueryWrapper<NodeConfigureEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NodeConfigureEntity::getAddType, NodeAddTypeEnum.FACTORY_CONFIGURATION.getType())
                .eq(NodeConfigureEntity::getState, NodeStateEnum.RELEASE.getCode())
                .orderByDesc(NodeConfigureEntity::getCreateTime)
                .orderByDesc(NodeConfigureEntity::getId)
                .last("limit 1");
        NodeConfigureEntity entity = nodeConfigureService.getOne(wrapper);
        List<NodeSequenceEntity> list = new ArrayList<>();
        if (entity != null) {
            //获取节点配置顺序信息
            list = nodeSequenceService.selectByNodeConfigureCode(entity.getConfigureCode());
        }
        return list;
    }


    /**
     * 处理大屏数据
     *
     * @param list
     */
    private void setValueForScreen(List<SaleOrderNodeConfigureEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        //获取表头
        List<NodeSequenceEntity> titles = getFactoryConfiguration();
        Date time = DateUtil.getEndTimeOfCurrentDay(new Date());
        for (SaleOrderNodeConfigureEntity entity : list) {
            //根据配置获取节点,获取到的节点都是已选的,未选择的未做查询
            List<NodeDefinitionEntity> nodes = nodeConfigureService.getNodeListByConfigureCode(entity.getNodeConfigureCode());
            Map<String, NodeDefinitionEntity> nodeMap = nodes.stream().collect(Collectors.toMap(NodeDefinitionEntity::getNodeDefinitionCode, o -> o));
            List<NodeDefinitionEntity> nodeEntities = new ArrayList<>();
            StringBuilder exceptionBuilder = new StringBuilder();
            //过滤出表头中存在的节点并按表头排序
            for (NodeSequenceEntity sequenceEntity : titles) {
                String definitionCode = sequenceEntity.getNodeDefinitionCode();
                NodeDefinitionEntity definitionEntity = nodeMap.get(definitionCode);
                //不存在的设为“空”
                if (definitionEntity == null) {
                    nodeEntities.add(NodeDefinitionEntity.builder().nodeDefinitionName(sequenceEntity.getNodeDefinitionName()).screenState("空").build());
                    continue;
                }
                //节点获取最新记录
                NodeProcessReportRecordEntity lastRecord = reportRecordService.getLastRecordByOrderAndCode(entity.getSaleOrderNumber(), entity.getMaterialCode(), definitionEntity.getNodeDefinitionCode());
                definitionEntity.setLastRecord(lastRecord);
                //无记录的设为“未开始”
                if (lastRecord == null) {
                    nodeEntities.add(NodeDefinitionEntity.builder().nodeDefinitionName(sequenceEntity.getNodeDefinitionName()).screenState("未开始").build());
                    continue;
                }
                String dataJson = lastRecord.getDataJson();
                //处理字段json
                List<FieldValueDTO> fieldList = getFieldList(dataJson);
                lastRecord.setFields(fieldList);
                //构造大屏第一页数据
                //完成日期、异常描述
                Map<String, String> fieldMap = new HashMap<>();
                fieldList.forEach(o -> fieldMap.put(o.getName(), o.getValue()));
                String finishDate = getFinishDate(fieldMap);
                String exceptionDesc = getExceptionDesc(fieldMap);
                lastRecord.setFinishDate(finishDate);
                if (StringUtils.isNotBlank(exceptionDesc)) {
                    exceptionBuilder.append(exceptionDesc).append(";");
                }
                //处理第二屏日期字段
                List<FieldValueDTO> fields = reportFiledService.makeUpDateField(fieldList);
                //处理第二屏公时字段
                List<FieldValueDTO> fields1 = reportFiledService.makeUpHourField(fieldList);
                lastRecord.setFields(fields1);
                nodeEntities.add(definitionEntity);
            }
            //异常描述
            entity.setExceptions(exceptionBuilder.toString());
            //关联节点
            entity.setNodes(nodeEntities);
            //状态
            String normalOrDelay = saleOrderNodeConfigureService.getNormalOrDelayName(time, entity.getPlannedDeliveryDate(), entity.getDeliveryDate());
            entity.setNormalOrDelay(normalOrDelay);
        }
    }

    /**
     * Json转list
     *
     * @param dataJson
     * @return
     */
    private List<FieldValueDTO> getFieldList(String dataJson) {
        if (StringUtils.isBlank(dataJson)) {
            return new ArrayList<>();
        }
        return JSONArray.parseArray(dataJson, FieldValueDTO.class);
    }

    /**
     * 获取完成日期
     *
     * @param map
     */
    private String getFinishDate(Map<String, String> map) {
        String str = "";
        if (CollectionUtils.isEmpty(map)) {
            return str;
        }
        //实际完成时间
        String finishKey = "实际完成时间";
        String value = map.get(finishKey);
        if (StringUtils.isNotBlank(value) && !"--".equals(value)) {
            SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
            SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd");
            try {
                Date date = format.parse(value);
                str = dateFormat.format(date);
            } catch (ParseException e) {
                log.error("实际完成时间转换异常", e);
            }
        }
        return str;
    }

    /**
     * 获取异常描述
     *
     * @param map
     */
    private String getExceptionDesc(Map<String, String> map) {
        String str = "";
        if (CollectionUtils.isEmpty(map)) {
            return str;
        }
        //异常描述
        String exceptionKey = "异常描述";
        if (map.containsKey(exceptionKey)) {
            str = map.get(exceptionKey);
        }
        return str;
    }

}
