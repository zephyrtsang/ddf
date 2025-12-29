package com.yelink.dfs.service.impl.node;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.node.NodeReportStateEnum;
import com.yelink.dfs.entity.node.NodeProcessReportRecordEntity;
import com.yelink.dfs.entity.node.NodeSequenceEntity;
import com.yelink.dfs.entity.node.dto.FieldValueDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.node.NodeProcessReportRecordMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.node.NodeProcessReportRecordService;
import com.yelink.dfs.service.node.NodeSequenceService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-24 16:58
 */
@Service
@AllArgsConstructor
public class NodeProcessReportRecordServiceImpl extends ServiceImpl<NodeProcessReportRecordMapper, NodeProcessReportRecordEntity> implements NodeProcessReportRecordService {
    private SysUserService userService;
    private MessagePushToKafkaService messagePushToKafkaService;
    private NodeSequenceService nodeSequenceService;

    @Override
    public List<NodeProcessReportRecordEntity> getNodeConfigureList(String saleOrderNumber, String materialCode, String nodeConfigureCode) {
        List<NodeProcessReportRecordEntity> entities = new ArrayList<>();
        LambdaQueryWrapper<NodeProcessReportRecordEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NodeProcessReportRecordEntity::getNodeConfigureCode, nodeConfigureCode)
                .eq(NodeProcessReportRecordEntity::getSaleOrderNumber, saleOrderNumber)
                .eq(NodeProcessReportRecordEntity::getMaterialCode, materialCode);
        List<NodeProcessReportRecordEntity> list = this.list(wrapper);
        if (!CollectionUtils.isEmpty(list)) {
            //分组 只展示每个节点最新的记录
            Map<String, List<NodeProcessReportRecordEntity>> collect = list.stream().collect(Collectors
                    .groupingBy(NodeProcessReportRecordEntity::getNodeDefinitionCode));
            for (Map.Entry<String, List<NodeProcessReportRecordEntity>> entry : collect.entrySet()) {
                List<NodeProcessReportRecordEntity> value = entry.getValue();
                //排序
                value.sort(Comparator.comparing(NodeProcessReportRecordEntity::getCreateTime, Comparator.nullsFirst(Date::compareTo)).reversed());
                NodeProcessReportRecordEntity nodeProcessReportRecordEntity = value.get(0);
                showNameAndState(nodeProcessReportRecordEntity);
                entities.add(nodeProcessReportRecordEntity);
            }
        }
        //获取有效配置,加入未上报的节点信息
        List<NodeSequenceEntity> nodeSequenceEntities = nodeSequenceService.listBy(nodeConfigureCode, true);
        return nodeSequenceEntities.stream().map(nodeSequenceEntity ->
                entities.stream().filter(nodeProcessReportRecordEntity -> nodeProcessReportRecordEntity.getNodeDefinitionCode().equals(nodeSequenceEntity.getNodeDefinitionCode()))
                        .findFirst()
                        .orElse(
                                NodeProcessReportRecordEntity.builder()
                                        .stateName("未开始")
                                        .nodeDefinitionCode(nodeSequenceEntity.getNodeDefinitionCode())
                                        .nodeDefinitionName(nodeSequenceEntity.getNodeDefinitionName())
                                        .process(0.0)
                                        .build()
                        )
        ).collect(Collectors.toList());
    }

    @Override
    public List<NodeProcessReportRecordEntity> getNodeReportList(String saleOrderNumber, String materialCode, String nodeDefinitionCode) {
        LambdaQueryWrapper<NodeProcessReportRecordEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NodeProcessReportRecordEntity::getNodeDefinitionCode, nodeDefinitionCode)
                .eq(NodeProcessReportRecordEntity::getSaleOrderNumber, saleOrderNumber)
                .eq(NodeProcessReportRecordEntity::getMaterialCode, materialCode);
        List<NodeProcessReportRecordEntity> list = this.list(wrapper);
        if (!CollectionUtils.isEmpty(list)) {
            list.forEach(this::showNameAndState);
        }
        return list;
    }

    /**
     * 展示状态名称和上报人
     *
     * @param entity
     */
    private void showNameAndState(NodeProcessReportRecordEntity entity) {
        //创建人
        String userNickName = userService.getNicknameByUsername(entity.getCreateBy());
        entity.setCreateByName(userNickName);
        entity.setStateName(NodeReportStateEnum.getNameByCode(entity.getState()));
    }

    /**
     * 通过编号获取最新记录
     *
     * @param order
     * @param materialCode
     * @param nodeDefinitionCode
     * @return
     */
    @Override
    public NodeProcessReportRecordEntity getLastRecordByOrderAndCode(String order, String materialCode, String nodeDefinitionCode) {
        LambdaQueryWrapper<NodeProcessReportRecordEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NodeProcessReportRecordEntity::getSaleOrderNumber, order)
                .eq(NodeProcessReportRecordEntity::getMaterialCode, materialCode)
                .eq(NodeProcessReportRecordEntity::getNodeDefinitionCode, nodeDefinitionCode)
                .orderByDesc(NodeProcessReportRecordEntity::getCreateTime)
                .orderByDesc(NodeProcessReportRecordEntity::getId)
                .last("limit 1");
        NodeProcessReportRecordEntity recordEntity = this.getOne(wrapper);
        if (recordEntity != null) {
            recordEntity.setStateName(NodeReportStateEnum.getNameByCode(recordEntity.getState()));
        }
        return recordEntity;
    }

    @Override
    public List<NodeProcessReportRecordEntity> getReportRecord(String order, String materialCode, String nodeDefinitionCode) {
        LambdaQueryWrapper<NodeProcessReportRecordEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NodeProcessReportRecordEntity::getSaleOrderNumber, order)
                .eq(NodeProcessReportRecordEntity::getMaterialCode, materialCode)
                .eq(NodeProcessReportRecordEntity::getNodeDefinitionCode, nodeDefinitionCode)
                .orderByDesc(NodeProcessReportRecordEntity::getCreateTime);
        List<NodeProcessReportRecordEntity> list = this.list(wrapper);
        setNameByList(list);
        return list;


    }

    private void setNameByList(List<NodeProcessReportRecordEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        String[] userNames = list.stream().map(NodeProcessReportRecordEntity::getCreateBy).filter(StringUtils::isNotBlank).distinct().toArray(String[]::new);
        List<SysUserEntity> userEntities = userService.selectByUsernames(userNames);
        Map<String, String> map = userEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        list.forEach(o -> {
            o.setCreateByName(map.get(o.getCreateBy()));
            if (StringUtils.isNotBlank(o.getDataJson())) {
                List<FieldValueDTO> dtos = JSONArray.parseArray(o.getDataJson(), FieldValueDTO.class);
                o.setFields(dtos);
            }
        });
    }

    /**
     * 新增记录
     *
     * @param entity
     */
    @Override
    public void addEntity(NodeProcessReportRecordEntity entity) {
        List<FieldValueDTO> fields = entity.getFields();
        if (CollectionUtils.isEmpty(fields)) {
            throw new ResponseException("字段信息不可以为空");
        }
        if (entity.getProcess() == null || entity.getState() == null) {
            throw new ResponseException("进度、状态不可以为空");
        }
        String jsonString = JSONObject.toJSONString(fields);
        entity.setDataJson(jsonString);
        entity.setCreateTime(new Date());
        this.save(entity);
        // 推送消息到doc
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.SALE_ORDER_NODE_REPORT_MESSAGE);
    }

    /**
     * 修改记录
     *
     * @param entity
     */
    @Override
    public void updateEntity(NodeProcessReportRecordEntity entity) {
        List<FieldValueDTO> fields = entity.getFields();
        if (CollectionUtils.isEmpty(fields)) {
            throw new ResponseException("字段信息不可以为空");
        }
        if (entity.getProcess() == null || entity.getState() == null) {
            throw new ResponseException("进度、状态不可以为空");
        }
        String jsonString = JSONObject.toJSONString(fields);
        entity.setDataJson(jsonString);
        entity.setUpdateTime(new Date());
        this.updateById(entity);
        // 推送消息到doc
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.SALE_ORDER_NODE_REPORT_MESSAGE);
    }
}
