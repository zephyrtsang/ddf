package com.yelink.dfs.service.impl.common;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;


/**
 * @Description: 业务相关配置
 * @Author: zengzhengfu
 * @Date: 2020/12/23
 */
@Slf4j
@Component
@Getter
public class WorkPropertise {

    @Value(value = "${maxCounterInterval}")
    private long maxCounterInterval;
    @Value(value = "${maxFaciInterval}")
    private long maxFaciInterval;
    @Value("${header.furnace}")
    private String furnaceHeader;
    @Value("${header.workOrder}")
    private String workOrderHeader;
    @Value("${header.maintainRecordOrder}")
    private String maintainRecordOrderHeader;
    @Value("${header.maintainOrder}")
    private String maintainOrderHeader;
    @Value("${header.stockInput}")
    private String stockInputHeader;
    @Value("${header.stockOutput}")
    private String stockOutputHeader;
    @Value("${header.stockDelivery}")
    private String stockDeliveryHeader;
    @Value("${header.DeliveryApplication}")
    private String deliveryApplicationHeader;
    @Value("${header.bom}")
    private String bomHeader;
    @Value("${header.alarm}")
    private String alarmHeader;
    @Value("${header.takeOutApplication}")
    private String takeOutApplication;
    @Value("${header.event}")
    private String eventHeader;
    @Value("#{${priority}}")
    private Map<Integer, String> priority;
    @Value("${dfs.tableSchema}")
    private String tableSchema;
    @Value("${linux.DiskUsage}")
    private Double diskUsage;
    @Value("${workOrder.autoShift}")
    private Boolean autoShiftWorkOrder;
    @Value("${iot.serviceUrl}")
    private String serviceUrl;
    @Value("${iot.commandUrl}")
    private String commandUrl;
    @Value("${iot.grantType}")
    private String grantType;
    @Value("${iot.username}")
    private String username;
    @Value("${iot.password}")
    private String password;
    @Value("${iot.clientId}")
    private String clientId;
    @Value("${iot.clientSecret}")
    private String clientSecret;
    @Value("${inner.kafka.lampExaminers}")
    private String lampExaminersTopic;
    @Value("${inner.kafka.bottleWashingMachineACX160}")
    private String bottleWashingMachineACX160;
    @Value("${inner.kafka.fillingMachineDongFuLong}")
    private String fillingMachineDongFuLong;
    @Value("${inner.kafka.airConditioningSystem}")
    private String airConditioningSystem;
    @Value("${factory}")
    private String factory;
    @Value("${workOrder.autoGenNameSuffix}")
    private Boolean autoGenNameSuffix;
    @Value("${standardValue.planAchievementRate}")
    private Double planAchievementRate;
    @Value("${fakeData.autoExecution}")
    private Boolean autoExecutionTargetDate;

    @Value("${downloadPath.purchaseModelPath}")
    private String purchaseModelPath;

    @Value("${workOrder.selectFac}")
    private Boolean selectFac;
    @Value("${oauth.tokenUrl}")
    private String tokenUrl;
    @Value("${oauth.kcClientId}")
    private String kcClientId;
    @Value("${oauth.kcClientSecret}")
    private String kcClientSecret;
    @Value("${oauthModel.type}")
    private String oauthType;


    @Value("${spring.data.redis.host}")
    private String redisHost;
    @Value("${spring.data.redis.port}")
    private String redisPort;

    @Value("${keycloak.auth-server-url}")
    private String authServerUrl;

    @Value("${kc.master-realm-user-name}")
    private String adminUserName;

    @Value("${kc.master-realm-user-password}")
    private String adminPassword;

    @Value("${kc.target-realm}")
    private String targetRealm;

    @Value("${kc.master-resource}")
    private String masterResource;

    @Value("${keycloak.realm}")
    private String realm;
    @Value("${keycloak.resource}")
    private String resource;
    @Value("${isNewOrder}")
    private Boolean isNewOrder;
    /**
     * 调用精制客户端
     */
    @Value("${jingzhi.tokenUrl}")
    private String jzTokenUrl;
    @Value("${jingzhi.grantType}")
    private String jzGrantType;
    @Value("${jingzhi.clientSecret}")
    private String jzClientSecret;
    @Value("${jingzhi.clientId}")
    private String jzClientId;
    @Value("${jzmark}")
    private String jzMark;
    /**
     * 调用云端客户端
     */
    @Value("${pushProxy.ipPort}")
    private String pushProxyIpPort;
    @Value("${pushProxy.grantType}")
    private String pushProxyGrantType;
    @Value("${pushProxy.clientId}")
    private String pushProxyClientId;
    @Value("${pushProxy.username}")
    private String pushProxyUsername;
    @Value("${pushProxy.password}")
    private String pushProxyPassword;
    @Value("${pushProxy.clientSecret}")
    private String pushProxyClientSecret;


    /**
     * 是否开启作业工单特性
     */
    @Value("${isOpenOperationOrder}")
    private Boolean isOpenOperationOrder;

    /**
     * ECM平台设备告警处理小程序的appID
     */
    @Value("${alarmNotice.appId}")
    private String noticeAppId;

    /**
     * 是否开启消息推送（某个工序生产完成时，若工序的完成数量小于销售订单数量）
     */
    @Value("${isPushProcedureMsgNotice}")
    private Boolean isPushProcedureMsgNotice;

    @Value("${minio.bucketName}")
    private String minioBucketName;

    private String[] sensorEnames = {"Ia", "Ib", "Ic"};
    private int sensorStop = 0;
    private int sensorRunning = 1;
    private int sensorPause = 2;

    /**
     * 设备缓存时间
     */
    public int getSensorExpires() {
        return 2 * (int) maxCounterInterval / 1000 / 60;
    }

    /**
     * 一键还原数据库
     */
    @Value("${dfs.tableSchema}")
    private String reTableSchema;

    /**
     * 内部联调时的配置
     */
//    @Value(value = "${spring.profiles.active}")
//    private String environment;
//    @Value(value = "${openApi.localGateway}")
//    private String localHostGateway;
    @Value(value = "${openApi.accessKeyId}")
    private String accessKeyId;
    @Value(value = "${openApi.accessKeySecret}")
    private String accessKeySecret;


    /**
     * 扫码信息缓存时间
     */
    @Value("${scanner.recordTime}")
    private Integer scannerRecordTime;

}
