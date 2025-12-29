package com.yelink.notice.constant;

/**
 * @description: 订阅消息与topic
 * @author: shuang
 * @time: 2021/12/7
 */
public enum TopicEnum {
    /**
     * topic:topic描述
     */
    WORK_STATION_TOPIC("station/+", "工位数据主题"),
    WORK_ORDER_COUNT_TOPIC("workOrder/count/+", "工单数据主题"),
    WORK_STATION_INPUT_TOPIC("stationInput/+", "工位投入数数据主题"),
    LINE_TOPIC("line/+", "产线数据主题"),
    SYN_PROGRESS("synProgress", "同步进度"),
    LABORATORY_SPECIMEN_TOPIC("laboratorySpecimen/+", "实验室样品数据主题"),
    FURNANCE_TOPIC("furnance/+", "电炉数据主题"),
    FURNANCE_CODE_TOPIC("furnance/code/+", "电炉炉次号数据主题"),
    SECONDARY_MATERIAL_TOPIC("secondaryMaterial/+", "辅料数据主题"),

    CRAFT_PROCEDURE_TOPIC("craftProcedure/+", "工艺工序主题"),
    WORK_ORDER_APPENDIX_TOPIC("workOrderAppendix/+", "生产工单附件主题"),
    MATERIAL_APPENDIX_TOPIC("materialAppendix/+", "物料附件主题"),

    WORK_ORDER_STATE_TOPIC("workOrderState/+", "工单状态主题"),
    // 消息流转用的
    WORK_ORDER_STATE_NOTICE_ALL_TOPIC("workOrderStateMsg/+", "工单状态消息_无限制主题"),
    WORK_ORDER_STATE_NOTICE_LINE_TOPIC("workOrderStateMsgLine/+", "工单状态消息_产线主题"),
    WORK_ORDER_STATE_NOTICE_WORK_CENTER_TOPIC("workOrderStateMsgWorkCenter/+", "工单状态消息_工作中心主题"),
    JIN_ZHI_DFS_TOPIC("jinZhiDfsTopic/+", "精致DFS主题"),
    COMPONENT_DATA_TOPIC("componentDataTopic/+", "组件假数据主题"),
    ;
    /**
     * 主题编码
     */
    private final String topic;

    /**
     * 描述
     */
    private final String description;


    TopicEnum(String topic, String description) {
        this.topic = topic;
        this.description = description;
    }

    public String getTopic() {
        return topic;
    }

    public String getDescription() {
        return description;
    }
}
