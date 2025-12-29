package com.yelink.dfs.service.impl.node;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.node.AppointTypeEnum;
import com.yelink.dfs.constant.node.NodeAddTypeEnum;
import com.yelink.dfs.constant.node.NodeStateEnum;
import com.yelink.dfs.constant.node.ReportNodeTypeEnum;
import com.yelink.dfs.constant.node.SaleOrderStateEnum;
import com.yelink.dfs.entity.node.NodeConfigureEntity;
import com.yelink.dfs.entity.node.NodeDefinitionEntity;
import com.yelink.dfs.entity.node.NodeProcessReportRecordEntity;
import com.yelink.dfs.entity.node.NodeSequenceEntity;
import com.yelink.dfs.entity.node.SaleOrderNodeConfigureEntity;
import com.yelink.dfs.entity.node.dto.FieldValueDTO;
import com.yelink.dfs.entity.node.dto.OrderListDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.node.SaleOrderNodeConfigureMapper;
import com.yelink.dfs.service.node.NodeConfigureService;
import com.yelink.dfs.service.node.NodeProcessReportRecordService;
import com.yelink.dfs.service.node.NodeReportFiledService;
import com.yelink.dfs.service.node.NodeSequenceService;
import com.yelink.dfs.service.node.SaleOrderNodeConfigureService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.wms.DeliverStatusEnum;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderMaterialEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-24 09:57
 */
@Slf4j
@Service
@AllArgsConstructor
public class SaleOrderNodeConfigureServiceImpl extends ServiceImpl<SaleOrderNodeConfigureMapper, SaleOrderNodeConfigureEntity> implements SaleOrderNodeConfigureService {
    private SysUserService userService;
    private NodeConfigureService nodeConfigureService;
    private NodeProcessReportRecordService reportRecordService;
    private NodeReportFiledService reportFiledService;
    private NodeSequenceService nodeSequenceService;
    private MaterialService materialService;

    @Override
    public Page<SaleOrderNodeConfigureEntity> getList(Integer size, Integer current, String customerName, String saleOrderNumber,
                                                      String materialCode, String materialName, Integer approvalStatus, String actualApprover) {
        LambdaQueryWrapper<SaleOrderNodeConfigureEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper, SaleOrderNodeConfigureEntity::getCustomerName, customerName);
        WrapperUtil.like(wrapper, SaleOrderNodeConfigureEntity::getMaterialCode, materialCode);
        WrapperUtil.like(wrapper, SaleOrderNodeConfigureEntity::getSaleOrderNumber, saleOrderNumber);
        WrapperUtil.eq(wrapper, SaleOrderNodeConfigureEntity::getApprovalStatus, approvalStatus);
        WrapperUtil.eq(wrapper, SaleOrderNodeConfigureEntity::getActualApprover, actualApprover);
        if (StringUtils.isNotBlank(materialName)) {
            MaterialEntitySelectDTO dto = new MaterialEntitySelectDTO();
            dto.setName(materialName);
            List<String> materialCodes = materialService.materialCodesByMaterialFields(dto);
            if (CollectionUtils.isEmpty(materialCodes)) {
                Page<SaleOrderNodeConfigureEntity> page = current == null || size == null ? new Page<>() : new Page<>(current, size);
                page.setRecords(new ArrayList<>());
                return page;
            }
            wrapper.in(SaleOrderNodeConfigureEntity::getMaterialCode, materialCodes);
        }
        wrapper.orderByDesc(SaleOrderNodeConfigureEntity::getCreateTime)
                .orderByDesc(SaleOrderNodeConfigureEntity::getId);
        Page<SaleOrderNodeConfigureEntity> page = new Page<>();
        if (current == null || size == null) {
            List<SaleOrderNodeConfigureEntity> list = list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = page(new Page<>(current, size), wrapper);
        }
        setNameForList(page.getRecords());
        return page;
    }

    @Override
    public void updateState(SaleOrderEntity orderEntity) {
        List<SaleOrderMaterialEntity> orderMaterialEntityList = orderEntity.getSaleOrderMaterials();
        if (CollectionUtils.isEmpty(orderMaterialEntityList)) {
            log.error("dfs的订单物料数据不能为空");
            return;
        }
        //当状态变为生效状态时则添加数据。
        Integer state = orderEntity.getState();
        if (DeliverStatusEnum.EFFECT_STATUS.getValue().equals(state)) {
            //保证接口幂等性
            long temp = this.lambdaQuery().eq(SaleOrderNodeConfigureEntity::getSaleOrderNumber,orderEntity.getSaleOrderNumber()).count();
            if(temp > 0){
                return;
            }

            List<SaleOrderNodeConfigureEntity> list = new ArrayList<>();
            for (SaleOrderMaterialEntity orderMaterialEntity : orderMaterialEntityList) {
                //获取销售订单的配置代号
                String configureCode = getNodeConfigureCode(orderEntity.getSaleOrderNumber(), orderMaterialEntity);
                if (configureCode == null) {
                    log.info("该销售订单为查询到任何项目管理配置代号:{}", orderEntity.getSaleOrderNumber());
                    continue;
                }

                list.add(SaleOrderNodeConfigureEntity.builder()
                        .saleOrderNumber(orderEntity.getSaleOrderNumber())
                        .materialCode(orderMaterialEntity.getMaterialCode())
                        .nodeConfigureCode(configureCode)
                        .customerName(orderEntity.getCustomerName())
                        .materialRemark(orderMaterialEntity.getMaterialRemark())
                        .magNickname(orderEntity.getSalesmanName())
                        .quantity(orderMaterialEntity.getSalesQuantity())
                        .plannedDeliveryDate(orderMaterialEntity.getRequireGoodsDate())
                        .priority(orderMaterialEntity.getPriority())
                        .createBy(orderEntity.getCreateBy())
                        .updateBy(orderEntity.getUpdateBy())
                        .createTime(orderEntity.getCreateTime())
                        .updateTime(orderEntity.getUpdateTime())
                        .approver(orderEntity.getApprover())
                        .orderDate(orderMaterialEntity.getOrderDate())
                        .actualApprover(orderEntity.getActualApprover())
                        .approvalStatus(orderEntity.getApprovalStatus())
                        .state(orderEntity.getState())
                        .build());
            }
            this.saveBatch(list);
        }
        //完成 / 关闭 / 取消 更新
        for (SaleOrderMaterialEntity orderMaterialEntity : orderMaterialEntityList) {
            LambdaQueryWrapper<SaleOrderNodeConfigureEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SaleOrderNodeConfigureEntity::getSaleOrderNumber, orderEntity.getSaleOrderNumber())
                    .eq(SaleOrderNodeConfigureEntity::getMaterialCode, orderMaterialEntity.getMaterialCode())
                    .orderByDesc(SaleOrderNodeConfigureEntity::getCreateTime)
                    .orderByDesc(SaleOrderNodeConfigureEntity::getId).last("limit 1");
            SaleOrderNodeConfigureEntity saleOrderNodeConfigureEntity = this.getOne(wrapper);
            if (saleOrderNodeConfigureEntity != null) {
                saleOrderNodeConfigureEntity.setState(orderEntity.getState());
                saleOrderNodeConfigureEntity.setApprover(orderEntity.getApprover());
                saleOrderNodeConfigureEntity.setMaterialRemark(orderMaterialEntity.getMaterialRemark());
                saleOrderNodeConfigureEntity.setActualQuantity(orderMaterialEntity.getAppliedQuantity());
                this.updateById(saleOrderNodeConfigureEntity);
            }
        }
    }

    @Override
    public List<String> getBingdingNodeOrderList() {
        LambdaQueryWrapper<SaleOrderNodeConfigureEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(SaleOrderNodeConfigureEntity::getSaleOrderNumber);
        List<SaleOrderNodeConfigureEntity> list = this.list(wrapper);
        if (!CollectionUtils.isEmpty(list)) {
            return list.stream().map(SaleOrderNodeConfigureEntity::getSaleOrderNumber).collect(Collectors.toList());
        }
        return null;
    }


    @Override
    public List<NodeSequenceEntity> getByMaterial(String orderNumber, String materialCode) {
        LambdaQueryWrapper<SaleOrderNodeConfigureEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(SaleOrderNodeConfigureEntity::getNodeConfigureCode)
                .eq(SaleOrderNodeConfigureEntity::getSaleOrderNumber, orderNumber)
                .eq(SaleOrderNodeConfigureEntity::getMaterialCode, materialCode)
                .last(" limit 1");
        SaleOrderNodeConfigureEntity entity = this.getOne(queryWrapper);
        if (entity != null && StringUtils.isNotBlank(entity.getNodeConfigureCode())) {
            return nodeSequenceService.selectByNodeConfigureCode(entity.getNodeConfigureCode());
        }
        return null;
    }

    @Override
    public List<SaleOrderNodeConfigureEntity> selectBySaleOrderNumbers(String saleOrderNumbers) {
        String[] saleOrderNumberArray = saleOrderNumbers.split(",");
        QueryWrapper<SaleOrderNodeConfigureEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda()
                .in(SaleOrderNodeConfigureEntity::getSaleOrderNumber, Arrays.asList(saleOrderNumberArray));
        return list(wrapper);
    }

    /**
     * 获取配置代号
     *
     * @param orderNumber
     * @param orderMaterialEntity
     * @return
     */
    private String getNodeConfigureCode(String orderNumber, SaleOrderMaterialEntity orderMaterialEntity) {
        NodeConfigureEntity one;
        //优先查找销售订单绑定的物料的的配置代号
        QueryWrapper<NodeConfigureEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda()
                .eq(NodeConfigureEntity::getSpecifyObject, AppointTypeEnum.SALE_ORDER_MATERIAL.getType())
                .eq(NodeConfigureEntity::getSaleOrderNumber, orderNumber)
                .eq(NodeConfigureEntity::getMaterialCode, orderMaterialEntity.getMaterialCode())
                .eq(NodeConfigureEntity::getState, NodeStateEnum.RELEASE.getCode())
                .orderByDesc(NodeConfigureEntity::getCreateTime)
                .orderByDesc(NodeConfigureEntity::getId)
                .last("limit 1");
        one = nodeConfigureService.getOne(wrapper);
        if (one == null) {
            //为空则查找该物料绑定的配置代号
            QueryWrapper<NodeConfigureEntity> wrapper1 = new QueryWrapper<>();
            wrapper1.lambda()
                    .eq(NodeConfigureEntity::getSpecifyObject, AppointTypeEnum.MATERIAL.getType())
                    .eq(NodeConfigureEntity::getMaterialCode, orderMaterialEntity.getMaterialCode())
                    .eq(NodeConfigureEntity::getState, NodeStateEnum.RELEASE.getCode())
                    .orderByDesc(NodeConfigureEntity::getCreateTime)
                    .orderByDesc(NodeConfigureEntity::getId)
                    .last("limit 1");
            one = nodeConfigureService.getOne(wrapper1);
        }
        if (one == null) {
            MaterialEntity entity = materialService.getById(orderMaterialEntity.getMaterialId());
            //为空则查找该物料类型绑定的配置代号
            QueryWrapper<NodeConfigureEntity> wrapper2 = new QueryWrapper<>();
            wrapper2.lambda()
                    .eq(NodeConfigureEntity::getSpecifyObject, AppointTypeEnum.MATERIAL_TYPE.getType())
                    .eq(NodeConfigureEntity::getMaterialType, entity.getType())
                    .eq(NodeConfigureEntity::getState, NodeStateEnum.RELEASE.getCode())
                    .orderByDesc(NodeConfigureEntity::getCreateTime)
                    .orderByDesc(NodeConfigureEntity::getId)
                    .last("limit 1");
            one = nodeConfigureService.getOne(wrapper2);
        }
        if (one == null) {
            //为空则查找所指定的配置代号
            QueryWrapper<NodeConfigureEntity> wrapper3 = new QueryWrapper<>();
            wrapper3.lambda()
                    .eq(NodeConfigureEntity::getAddType, NodeAddTypeEnum.FACTORY_CONFIGURATION.getType())
                    .eq(NodeConfigureEntity::getState, NodeStateEnum.RELEASE.getCode())
                    .orderByDesc(NodeConfigureEntity::getCreateTime)
                    .orderByDesc(NodeConfigureEntity::getId)
                    .last("limit 1");
            one = nodeConfigureService.getOne(wrapper3);
        }
        if (one != null) {
            return one.getConfigureCode();
        }
        return null;
    }

    /**
     * 展示状态、名称、审批人名称
     *
     * @param list
     */
    private void setNameForList(List<SaleOrderNodeConfigureEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        ArrayList<String> userNames = new ArrayList<>();
        for (SaleOrderNodeConfigureEntity entity : list) {
            userNames.add(entity.getCreateBy());
            userNames.add(entity.getApprover());
            userNames.add(entity.getActualApprover());
        }
        List<SysUserEntity> userEntities = userService.getListByUserNames(userNames);
        Map<String, String> userMap = userEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        List<String> materialCodes = list.stream().map(SaleOrderNodeConfigureEntity::getMaterialCode).collect(Collectors.toList());
        Map<String, MaterialEntity> materialMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(materialCodes)){
            List<MaterialEntity> materialEntities = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list();
            materialMap = materialEntities.stream().collect(Collectors.toMap(MaterialEntity::getCode, o -> o));
        }
        Map<String, String> signatureUrlMap = userService.getSignatureUrlMap(userNames);
        for (SaleOrderNodeConfigureEntity entity : list) {
            entity.setStateName(DeliverStatusEnum.getNameByCode(entity.getState()));
            // 展示审核状态名称
            entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
            //创建人
            entity.setCreateByName(userMap.get(entity.getCreateBy()));
            //审批人
            entity.setApproverName(userMap.get(entity.getApprover()));
            //实际审批人
            entity.setActualApproverName(userMap.get(entity.getActualApprover()));
            entity.setActualApproverSignatureUrl(signatureUrlMap.get(entity.getActualApprover()));
            entity.setMaterialFields(materialMap.get(entity.getMaterialCode()));
        }
    }


    @Override
    public OrderListDTO getListForApp(String customerName, String materialName, String remark, String start, String end) {

        LambdaQueryWrapper<SaleOrderNodeConfigureEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(customerName), SaleOrderNodeConfigureEntity::getCustomerName, customerName);
        if (StringUtils.isNotBlank(materialName) || StringUtils.isNotBlank(remark)) {
            MaterialEntitySelectDTO dto = new MaterialEntitySelectDTO();
            dto.setName(materialName);
            dto.setName(remark);
            List<String> materialCodes = materialService.materialCodesByMaterialFields(dto);
            if (CollectionUtils.isEmpty(materialCodes)) {
                return OrderListDTO.builder().build();
            }
            wrapper.in(SaleOrderNodeConfigureEntity::getMaterialCode, materialCodes);
        }
        if (StringUtils.isNoneBlank(start, end)) {
            LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ofPattern(DateUtil.DATE_FORMAT));
            LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ofPattern(DateUtil.DATE_FORMAT));
            String startStr = LocalDateTime.of(startDate, LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            String endStr = LocalDateTime.of(endDate, LocalTime.MAX).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            wrapper.between(SaleOrderNodeConfigureEntity::getPlannedDeliveryDate, startStr, endStr);
        }
        List<SaleOrderNodeConfigureEntity> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return OrderListDTO.builder().build();
        }
        Date time = DateUtil.getEndTimeOfCurrentDay(new Date());
        list.forEach(o -> {
            o.setMaterialFields(materialService.lambdaQuery().eq(MaterialEntity::getCode,o.getMaterialCode()).one());
            Double actualQuantity = o.getActualQuantity();
            Double quantity = o.getQuantity();
            if (actualQuantity != null && quantity != null && quantity != 0) {
                double process = BigDecimal.valueOf(actualQuantity)
                        .divide(BigDecimal.valueOf(quantity), 2, RoundingMode.HALF_UP).doubleValue();
                o.setProcess(process);
            }
            String state = getNormalOrDelayName(time, o.getPlannedDeliveryDate(), o.getDeliveryDate());
            o.setNormalOrDelay(state);
        });
        //正常订单：未完成交付的订单物料行，且当前日期还未超过计划交付时间的订单物料行
        //异常订单：未完成交付的订单物料行，且当前日期已超过计划交付时间的订单物料行
        //订单追溯：已完成交付的订单物料行：
        //含销售订单状态未完成，但是物料行已完成；
        //含销售订单完成、关闭状态，物料行未填写实际数量、时间信息（这种情况默认进度为100%，状态为正常）
        List<SaleOrderNodeConfigureEntity> collect = list.stream()
                .filter(o -> DeliverStatusEnum.EFFECT_STATUS.getValue().equals(o.getState()))
                .filter(o -> o.getActualQuantity() == null || (o.getQuantity() != null && o.getQuantity() > o.getActualQuantity()))
                .collect(Collectors.toList());
        List<SaleOrderNodeConfigureEntity> normal = collect.stream()
                .filter(o -> o.getPlannedDeliveryDate() != null && time.before(o.getPlannedDeliveryDate()))
                .collect(Collectors.toList());
        //总的去掉异常和正常，就是追溯
        //异常和异常去掉正常，就是异常
        list.removeAll(collect);
        collect.removeAll(normal);
        return OrderListDTO.builder().normal(normal).normalCount(normal.size()).abnormal(collect).abnormalCount(collect.size()).finish(list).build();
    }

    /**
     * 处理正常/延期状态
     *
     * @param time
     * @param plannedDeliveryDate
     * @param deliveryDate
     * @return
     */
    @Override
    public String getNormalOrDelayName(Date time, Date plannedDeliveryDate, Date deliveryDate) {
        //正常/延期状态
        String state = SaleOrderStateEnum.NORMAL.getName();
        if (plannedDeliveryDate != null && deliveryDate != null) {
            if (deliveryDate.after(plannedDeliveryDate)) {
                state = SaleOrderStateEnum.DELAY.getName();
            }
        } else if (plannedDeliveryDate != null && time.after(plannedDeliveryDate)) {
            state = SaleOrderStateEnum.DELAY.getName();
        }
        return state;
    }

    /**
     * 获取订单物料的节点明细列表
     *
     * @param order
     * @param materialCode
     * @param nodeConfigureCode
     * @return
     */
    @Override
    public List<NodeDefinitionEntity> orderDetail(String order, String materialCode, String nodeConfigureCode) {
        //获取节点列表
        List<NodeDefinitionEntity> nodes = nodeConfigureService.getNodeListByConfigureCode(nodeConfigureCode);
        //手工上报
        List<NodeDefinitionEntity> collect = nodes.stream().filter(o -> ReportNodeTypeEnum.ARTIFICIAL.getType().equals(o.getReportType())).collect(Collectors.toList());
       // SaleOrderNodeConfigureEntity configure = getNodeConfigureByCode(order, materialCode, nodeConfigureCode);
        //String materialName = configure == null ? null : configure.getMaterialName();
        //节点列表查询最新记录
        for (NodeDefinitionEntity definitionEntity : collect) {
            NodeProcessReportRecordEntity record = reportRecordService.getLastRecordByOrderAndCode(order, materialCode, definitionEntity.getNodeDefinitionCode());
            if (record == null) {
                //如果没有上报记录则给前端展示未开始状态
                record = NodeProcessReportRecordEntity.builder().stateName("未开始").build();
            }
            //获取完整字段
            List<FieldValueDTO> list = reportFiledService.getListByType(definitionEntity.getReportSubType());
            String dataJson = record.getDataJson();
            if (StringUtils.isNotBlank(dataJson)) {
                List<FieldValueDTO> dtos = JSONArray.parseArray(dataJson, FieldValueDTO.class);
                if (!CollectionUtils.isEmpty(dtos)) {
                    //以完整字段为准，将旧json的值放到完整字段中去
                    Map<String, String> map = dtos.stream().filter(dto -> dto.getValue() != null)
                            .collect(Collectors.toMap(FieldValueDTO::getName, FieldValueDTO::getValue));
                    list.forEach(dto -> dto.setValue(map.get(dto.getName())));
                }
            }
            //将完整字段给前端
            dataJson = JSONArray.toJSONString(list);
            //将日期合成一个字段
            List<FieldValueDTO> fields = reportFiledService.makeUpDateField(list);
            record.setDataJson(dataJson);
            record.setFields(fields);
            record.setSaleOrderNumber(order);
            record.setMaterialCode(materialCode);
            record.setMaterialFields(materialService.lambdaQuery().eq(MaterialEntity::getCode,materialCode).one());
            record.setNodeConfigureCode(nodeConfigureCode);
            record.setNodeDefinitionCode(definitionEntity.getNodeDefinitionCode());
            record.setNodeDefinitionName(definitionEntity.getNodeDefinitionName());
            record.setReportSubType(definitionEntity.getReportSubType());
            definitionEntity.setLastRecord(record);
        }
        return collect;
    }



}
