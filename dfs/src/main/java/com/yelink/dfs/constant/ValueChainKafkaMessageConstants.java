package com.yelink.dfs.constant;

/**
 * @description: 定于wms的kafka消息常量
 * @author: zhuangwq
 * @time: 2022/7/14
 */
public class ValueChainKafkaMessageConstants {


    private ValueChainKafkaMessageConstants(){

    }

    /**
     * service 模块
     */
    public static final String DELIVERY_APPLICATION_MSG_SERVICE = "deliveryApplicationMsgService";
    public static final String WORK_ORDER_MATERIAL_LIST_MSG_SERVICE = "workOrderMaterialListMsgService";
    public static final String WECHAT_MSG_SERVICE = "weChatMsgService";
    public static final String WORK_ORDER_MSG_SERVICE = "workOrderMsgService";

    public static final String WORK_ORDER_PUSH_MSG_SERVICE = "workOrderPushMsgService";
    public static final String WORK_ORDER_MATERIAL_LIST_PUSH_MSG_SERVICE = "workOrderMaterialListPushMsgService";
    public static final String ORDER_PUSH_DOWN_RECORD_MSG_SERVICE = "orderPushDownRecordMsgService";

}
