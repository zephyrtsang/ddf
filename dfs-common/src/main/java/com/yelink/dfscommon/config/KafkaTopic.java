package com.yelink.dfscommon.config;

import cn.hutool.extra.spring.SpringUtil;
import lombok.Data;
import org.springframework.stereotype.Component;

/**
 * @author idea
 * 由于现网需存在测试态功能，从dfs内部发送的出去的topic需要保证与正式环境的不一致
 * 作为一个容器的bean， 使用spel可作用于@KafkaListener注解的字段上
 */
@Data
@Component("kafkaTopic")
public class KafkaTopic {

    private static final String SUFFIX;
    static {
        KafkaTopicConfig kafkaTopicConfig = SpringUtil.getBean(KafkaTopicConfig.class);
        SUFFIX = kafkaTopicConfig.getValue();
    }

    private String websocket = "event_websocket" + SUFFIX;
    /**
     * 中转服务数据的topic
     */
    private String transferSocket = "transfer_topic" + SUFFIX;

    /**
     * 每一台机器都会被监听消费topic
     */
    private String forwardRemindMessage = "forward_remind_message" + SUFFIX;

    /**
     * 增删改主数据：物料、工厂模型、配置、bom、工艺工序等等
     */
    private String eventMainData = "event_main_data" + SUFFIX;

    /**
     * 增删改价值流：ams、dfs、qms等除wms 的单据
     */
    private String eventValueChain = "event_value_chain" + SUFFIX;

    /**
     * 增删改  权限、用户、角色、部门
     */
    private String eventAuthorityAudit = "event_authority_audit" + SUFFIX;

    /**
     * 增删改指标
     */
    private String eventMetrics = "event_metrics" + SUFFIX;

    /**
     * ams 采购增删改
     */
    private String eventPurchase = "event_purchase" + SUFFIX;

    /**
     * 包工记录增删改
     */
    private String eventRecord = "event_record" + SUFFIX;

    /**
     * 告警 增删改
     */
    private String eventAlarm = "event_alarm" + SUFFIX;

    /**
     * 主数据状态变更
     */
    private String eventMainDataState = "event_main_data_state" + SUFFIX;

    /**
     * 价值流数据状态变更
     */
    private String eventValueChainState = "event_value_chain_state" + SUFFIX;


    /**
     * 增删改仓库单据
     */
    private String eventWarehouse = "event_warehouse" + SUFFIX;
    /**
     * 仓库价值流状态变更
     */
    private String eventWarehouseState = "event_warehouse_state" + SUFFIX;

    /**
     * 采购状态变更
     */
    private String eventPurchaseState = "event_purchase_state" + SUFFIX;


    @Deprecated
    private String dfsWarehouse = "dfs_warehouse" + SUFFIX;


    /**
     * 演示数据
     */
    private String deviceTest = "deviceTest" + SUFFIX;

    /**
     * 演示数据
     */
    private String fakeCounter = "fakeCounter" + SUFFIX;
}
