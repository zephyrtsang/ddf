package com.yelink.dfs.service.impl.stock;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.CodeFactory;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.NumberRedisKeyPrefix;
import com.yelink.dfs.constant.order.DeliveryApplicationStateEnum;
import com.yelink.dfs.constant.product.MaterialStateEnum;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.constant.task.TaskStateEnum;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfs.entity.stock.DeliveryApplicationMaterialEntity;
import com.yelink.dfs.entity.stock.dto.SalePushDeliveryApplicationOrderDTO;
import com.yelink.dfs.entity.task.dto.TaskDeleteDTO;
import com.yelink.dfs.entity.task.dto.TaskUpsertDTO;
import com.yelink.dfs.entity.task.dto.TaskUpsertRowDTO;
import com.yelink.dfs.entity.task.vo.TaskUserVO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.stock.DeliveryApplicationMapper;
import com.yelink.dfs.open.v1.aksk.ams.ExtSaleOrderInterface;
import com.yelink.dfs.open.v1.approve.dto.SubmitApproveDTO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.pushdown.writeback.WriteBackSaleOrder2DeliveryApplication;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.approve.config.ApproveNodeConfigService;
import com.yelink.dfs.service.approve.config.ApproveTemplateService;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.common.config.FieldMappingService;
import com.yelink.dfs.service.common.config.OrderPushDownConfigService;
import com.yelink.dfs.service.common.config.OrderPushDownRecordService;
import com.yelink.dfs.service.common.config.OrderTypeConfigService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfs.service.stock.DeliveryApplicationMaterialService;
import com.yelink.dfs.service.stock.DeliveryApplicationService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.CodeDuplicateCheckUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.OperationType;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.constant.ams.MaterialListStateEnum;
import com.yelink.dfscommon.constant.ams.PurchaseStateEnum;
import com.yelink.dfscommon.constant.ams.ShowTypeEnum;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.constant.approve.config.IsApproveEnum;
import com.yelink.dfscommon.constant.dfs.OrderTypeShowTypeEnum;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.dto.AppMessageDataV2DTO;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.BillMaterialVo;
import com.yelink.dfscommon.dto.BillVo;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderDetailDTO;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderSelectOpenDTO;
import com.yelink.dfscommon.dto.common.config.BusinessTypeListVO;
import com.yelink.dfscommon.dto.common.config.FieldMappingSelectDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeInfoVO;
import com.yelink.dfscommon.dto.common.config.OrderTypeSelectDTO;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.dto.dfs.OrderMaterialListDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import com.yelink.dfscommon.dto.dfs.push.AbstractPushDTO;
import com.yelink.dfscommon.dto.dfs.push.SourceOrderPushDownMaterialListVO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownRecordDeleteDTO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownRecordSelectDTO;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderMaterialEntity;
import com.yelink.dfscommon.entity.ams.dto.SaleOrderExtendDTO;
import com.yelink.dfscommon.entity.ams.dto.SaleOrderVO;
import com.yelink.dfscommon.entity.common.BatchChangeStateDTO;
import com.yelink.dfscommon.entity.dfs.ActualPushDownConfigDTO;
import com.yelink.dfscommon.entity.dfs.FieldMappingEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownRecordEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import com.yelink.dfscommon.utils.WrapperUtil;
import com.yelink.dfscommon.vo.pushdown.DeliveryApplicationMaterialListVO;
import com.yelink.dfscommon.vo.pushdown.OrderMaterialListVO;
import com.yelink.inner.service.impl.kafka.task.TaskRegisterServiceImpl;
import com.yelink.oplog.manual.OpLogManualRecorder;
import com.yelink.oplog.manual.OpLogRecordRequest;
import com.yelink.sdk.task.constant.OrderCategoryEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-10 10:31
 */
@Slf4j
@Service
public class DeliveryApplicationServiceImpl extends ServiceImpl<DeliveryApplicationMapper, DeliveryApplicationEntity> implements DeliveryApplicationService {

    @Resource
    private CommonService commonService;
    @Resource
    private UserAuthenService userAuthenService;
    @Autowired
    private SysUserService userService;
    @Autowired
    private DeliveryApplicationMaterialService applicationMaterialService;
    @Resource
    private OrderPushDownRecordService pushDownRecordService;
    @Autowired
    private ApproveConfigService approveConfigService;
    @Resource
    private CodeFactory codeFactory;
    @Resource
    private WorkPropertise workPropertise;
    @Resource
    private MaterialService materialService;
    @Resource
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private OpLogManualRecorder opLogManualRecorder;
    @Resource
    private ExtSaleOrderInterface extSaleOrderInterface;
    @Resource
    private FieldMappingService fieldMappingService;
    @Resource
    private OrderPushDownConfigService pushDownConfigService;
    @Resource
    private OrderPushDownRecordService orderPushDownRecordService;
    @Resource
    private NumberRuleService numberRuleService;
    @Resource
    private RuleSeqService ruleSeqService;
    @Resource
    private WriteBackSaleOrder2DeliveryApplication writeBackSaleOrder2DeliveryApplication;
    @Resource
    private OrderTypeConfigService orderTypeConfigService;
    @Resource
    private ApproveNodeConfigService approveNodeConfigService;
    @Resource
    private ApproveTemplateService approveTemplateService;
    @Resource
    private TaskRegisterServiceImpl taskRegister;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private InfoNoticeConfigService infoNoticeConfigService;

    /**
     * 销售出货 applicationId
     */
    String DELIVERY_APPLICATION_APPLICATION_ID = "new.yk.genieos.dfs.scc.order-model.shipment_application";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createDeliveryApplication(DeliveryApplicationEntity entity) {
        // 防止并发操作，导致生成重复的订单号
        String key = NumberRedisKeyPrefix.DELIVERY_APPLICATION + entity.getApplicationNum();
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(key, new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            throw new ResponseException("该单据号并发占用，稍后再试");
        }
        try {
            if (Objects.nonNull(entity.getNumberRuleId())) {
                // 有numberRuleId时，使用编码规则生成编号
                RuleSeqDTO.RuleSeqDTOBuilder ruleSeqBuilder = RuleSeqDTO.builder().id(entity.getNumberRuleId());

                // 如果传入了编号，将其作为人工输入信息
                if (StringUtils.isNotBlank(entity.getApplicationNum())) {
                    Map<String, String> numberMap = new HashMap<>();
                    numberMap.put(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), entity.getApplicationNum());
                    ruleSeqBuilder.numberMap(numberMap);
                }

                // 使用工具类创建重复检查函数并生成唯一编码
                String uniqueCode = CodeDuplicateCheckUtil.generateUniqueCode(ruleSeqBuilder.build(), this, DeliveryApplicationEntity::getApplicationNum);
                entity.setApplicationNum(uniqueCode);
            } else {
                // 没有numberRuleId的情况
                if (StringUtils.isBlank(entity.getApplicationNum())) {
                    // 传入的编号为空且没有numberRuleId，抛出异常
                    throw new ResponseException(RespCodeEnum.NEED_NUMBER_RULE);
                } else {
                    // 传入的编号有值但没有numberRuleId，直接使用传入的编号作为最终值
                    notRepeat(entity.getApplicationNum());
                }
            }

            //校验单据类型和业务类型
            OrderTypeInfoVO orderTypeInfoVO = this.checkOrderTypeAndBusinessType(entity.getOrderType(), Constant.DELIVERY_APPLICATION);
            entity.setBusinessType(orderTypeInfoVO.getBusinessTypeCode());
            entity.setOrderType(orderTypeInfoVO.getOrderType());
            // 前端现在没传参，填充销售订单的数据
            fillSaleOrderData(entity);
            //保存出货单
            Date now = new Date();
            entity.setCreateTime(now);
            entity.setState(DeliveryApplicationStateEnum.CREATED.getCode());
            // 是否提交外部系统审批
            boolean submitOtherApprove = false;
            // 如果需要审批，则缺省为待提交状态
            Integer approveConfig = approveNodeConfigService.getApproveConfig(ApproveModuleEnum.DELIVERY_APPLICATION.getReleasedCode());
            if (IsApproveEnum.isApprove(approveConfig)) {
                // 如果提交审批，则状态为待审批
                if (Boolean.TRUE.equals(entity.getIsSubmitApprove())) {
                    entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
                    // 外部系统审批
                    if (!IsApproveEnum.SYSTEM.getCode().equals(approveConfig)) {
                        submitOtherApprove = true;
                    }
                } else {
                    entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_SUBMIT.getCode());
                }
            }
            this.save(entity);
            //保存物料明细
            List<DeliveryApplicationMaterialEntity> materialEntities = entity.getMaterialEntities();
            materialEntities.forEach(materielEntity -> {
                materielEntity.setId(null);
                materielEntity.setDeliveryApplicationId(entity.getId());
                materielEntity.setDeliveryApplicationNum(entity.getApplicationNum());
                materielEntity.setCreateTime(now);
            });
            applicationMaterialService.saveBatch(materialEntities);
            // 外部系统审批
            if (submitOtherApprove) {
                DeliveryApplicationEntity orderObject = getDeliveryApplicationDetail(entity.getId());
                SubmitApproveDTO approveDto = SubmitApproveDTO.builder()
                        .fullPathCode(ApproveModuleEnum.DELIVERY_APPLICATION.getReleasedCode())
                        .orderNumber(orderObject.getApplicationNum())
                        .orderObject(orderObject)
                        .userName(entity.getCreateBy())
                        .build();
                // 提交企微审批
                String outerApproveNumber = approveTemplateService.wechatApprove(approveDto);
                this.lambdaUpdate().eq(DeliveryApplicationEntity::getApplicationNum, entity.getApplicationNum())
                        .set(DeliveryApplicationEntity::getOuterApproveNumber, outerApproveNumber)
                        .update();
            }
            //如果新增出货申请信息的时候，则发布事件消息
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.DELIVERY_APPLICATION_ADD_MESSAGE);
            //注册任务中心
            pushToTask(true, entity);
            //计算出货申请数量并更新订单物料表
            messagePushToKafkaService.pushNewMessage(entity.getSaleOrderNumber(), Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.BACK_APPLIED_SHIPMENT_QUANTITY);
            //发送销售出货单据新增通知
            sendAddNotice(entity);
        } catch (Exception e) {
            log.error("新增出货申请单失败", e);
        } finally {
            redisTemplate.delete(key);
        }
    }

    /**
     * 发送单据新增通知
     *
     * @param deliveryApplicationEntity
     */
    @Async
    public void sendAddNotice(DeliveryApplicationEntity deliveryApplicationEntity) {
        // 跳转小程序的
        String defaultUrlData = String.format("/edit/%s", deliveryApplicationEntity.getId());
        AppMessageDataV2DTO app = AppMessageDataV2DTO.builder()
                .applicationId(DELIVERY_APPLICATION_APPLICATION_ID)
                .remark("点击编辑")
                .data(defaultUrlData)
                .build();
        // 新增销售出货通知
        NoticeConfigBuilder noticeConfigBuilder = NoticeConfigBuilder.builder()
                .sendUsername(deliveryApplicationEntity.getCreateBy())
                .redisKey(NoticeTypeEnum.ADD_DELIVERY_APPLICATION_ORDER_NOTICE.getCode() + "_" + deliveryApplicationEntity.getApplicationNum())
                .deliveryApplicationOrder(deliveryApplicationEntity.getApplicationNum())
                .relateSaleOrderNumber(deliveryApplicationEntity.getSaleOrderNumber())
                .customerCode(deliveryApplicationEntity.getCustomerCode())
                .customerName(deliveryApplicationEntity.getCustomerName())
                .createTime(deliveryApplicationEntity.getCreateTime() == null ? DateUtil.format(new Date(), DateUtil.DATETIME_FORMAT) : DateUtil.dateTimeStr(deliveryApplicationEntity.getCreateTime()))
                .noticeType(NoticeTypeEnum.ADD_DELIVERY_APPLICATION_ORDER_NOTICE.getCode())
                .apps(Arrays.asList(app))
                .build();
        infoNoticeConfigService.sendInfoNotice(noticeConfigBuilder);
    }

    /**
     * 发送单据状态变更通知
     *
     * @param oldState                  变更前的状态
     * @param deliveryApplicationEntity
     */
    @Async
    public void sendStateChangeNotice(Integer oldState, DeliveryApplicationEntity deliveryApplicationEntity) {
        // 跳转小程序的
        String defaultUrlData = String.format("/edit/%s", deliveryApplicationEntity.getId());
        AppMessageDataV2DTO app = AppMessageDataV2DTO.builder()
                .applicationId(DELIVERY_APPLICATION_APPLICATION_ID)
                .remark("点击编辑")
                .data(defaultUrlData)
                .build();
        //销售出货状态变化通知
        NoticeConfigBuilder noticeConfigBuilder = NoticeConfigBuilder.builder()
                .sendUsername(deliveryApplicationEntity.getUpdateBy())
                .preState(DeliveryApplicationStateEnum.getNameByCode(oldState))
                .stateName(DeliveryApplicationStateEnum.getNameByCode(deliveryApplicationEntity.getState()))
                .updateTime(deliveryApplicationEntity.getUpdateTime() == null ? DateUtil.format(new Date(), DateUtil.DATETIME_FORMAT) : DateUtil.dateTimeStr(deliveryApplicationEntity.getUpdateTime()))
                .redisKey(NoticeTypeEnum.DELIVERY_APPLICATION_ORDER_STATE_CHANGE_NOTICE.getCode() + "_" + deliveryApplicationEntity.getApplicationNum())
                .deliveryApplicationOrder(deliveryApplicationEntity.getApplicationNum())
                .relateSaleOrderNumber(deliveryApplicationEntity.getSaleOrderNumber())
                .customerCode(deliveryApplicationEntity.getCustomerCode())
                .customerName(deliveryApplicationEntity.getCustomerName())
                .noticeType(NoticeTypeEnum.DELIVERY_APPLICATION_ORDER_STATE_CHANGE_NOTICE.getCode())
                .apps(Arrays.asList(app))
                .build();
        infoNoticeConfigService.sendInfoNotice(noticeConfigBuilder);
    }

    /**
     * 判断编号是否重复
     */
    protected void notRepeat(String code) {
        //查询编号是否存在
        LambdaQueryWrapper<DeliveryApplicationEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DeliveryApplicationEntity::getApplicationNum, code);
        if (this.count(queryWrapper) > 0) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_CODE_DUPLICATE.getMsgDes());
        }
    }

    /**
     * 填充数据
     */
    private void fillSaleOrderData(DeliveryApplicationEntity entity) {
        if (StringUtils.isEmpty(entity.getSaleOrderNumber()) || CollectionUtils.isEmpty(entity.getMaterialEntities())) {
            return;
        }
        SaleOrderEntity saleOrder = extSaleOrderInterface.selectSaleOrderByNumber(SaleOrderDetailDTO.builder().saleOrderNumber(entity.getSaleOrderNumber()).build());
        if (Objects.isNull(saleOrder) || CollectionUtils.isEmpty(saleOrder.getSaleOrderMaterials())) {
            return;
        }
        List<SaleOrderMaterialEntity> saleOrderMaterials = saleOrder.getSaleOrderMaterials();
        if (StringUtils.isEmpty(entity.getCustomerCode())) {
            entity.setCustomerCode(saleOrder.getCustomerCode());
            entity.setCustomerName(saleOrder.getCustomerName());
        }
        List<DeliveryApplicationMaterialEntity> materialEntities = entity.getMaterialEntities();
        for (DeliveryApplicationMaterialEntity material : materialEntities) {
            List<SaleOrderMaterialEntity> relaSaleOrderMaterials = saleOrderMaterials.stream().filter(res -> res.getId().equals(material.getRelateOrderMaterialId())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(relaSaleOrderMaterials)) {
                continue;
            }
            if (StringUtils.isEmpty(material.getCustomerMaterialCode())) {
                material.setCustomerMaterialCode(relaSaleOrderMaterials.get(0).getCustomerMaterialCode());
            }
            if (StringUtils.isEmpty(material.getCustomerMaterialName())) {
                material.setCustomerMaterialName(relaSaleOrderMaterials.get(0).getCustomerMaterialName());
            }
            material.setRequireGoodsDate(relaSaleOrderMaterials.get(0).getRequireGoodsDate());
        }
    }

    /**
     * 新增生效单据
     *
     * @param entity
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void createReleasedDeliveryApplication(DeliveryApplicationEntity entity) {
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.DELIVERY_APPLICATION.getCode())) {
            throw new ResponseException(RespCodeEnum.ORDER_NEED_TO_APPROVE);
        }
        createReleased(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void createReleased(DeliveryApplicationEntity entity) {
        createDeliveryApplication(entity);
        entity.setState(DeliveryApplicationStateEnum.RELEASED.getCode());
        checkStateBeforeUpdate(entity);
    }

    /**
     * 系统自动生成的生产订单编码
     */
    private synchronized String getSysDeliveryApplicationNum(Integer i) {
        String applicationNum = codeFactory.getOrderNumber(workPropertise.getDeliveryApplicationHeader());
        LambdaQueryWrapper<DeliveryApplicationEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(DeliveryApplicationEntity::getApplicationNum, applicationNum);
        if (this.count(qw) > 0) {
            i++;
            if (i == 30) {
                throw new ResponseException(RespCodeEnum.ORDER_NUMBER_EXCEED_THIRTY_QUANTITY);
            }
            applicationNum = getSysDeliveryApplicationNum(i);
        }
        return applicationNum;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkStateBeforeUpdate(DeliveryApplicationEntity entity) {
        //校验单据类型和业务类型
        if (StringUtils.isEmpty(entity.getOrderType())) {
            entity.setBusinessType(null);
            entity.setOrderType(null);
        } else {
            OrderTypeInfoVO orderTypeInfoVO = this.checkOrderTypeAndBusinessType(entity.getOrderType(), Constant.DELIVERY_APPLICATION);
            entity.setBusinessType(orderTypeInfoVO.getBusinessTypeCode());
            entity.setOrderType(orderTypeInfoVO.getOrderType());
        }
        DeliveryApplicationEntity preEntity = this.getById(entity.getId());
        if (preEntity == null) {
            throw new ResponseException(RespCodeEnum.STOCK_DELIVERY_APPLICATION_NOT_FOUND);
        }
        Integer preState = preEntity.getState();
        Integer newState = entity.getState();
        // 是否提交外部系统审批
        boolean submitOtherApprove = false;
        // 如果需要审批，则缺省为待提交状态
        Integer approveConfig = approveNodeConfigService.getApproveConfig(ApproveModuleEnum.DELIVERY_APPLICATION.getReleasedCode());
        if (IsApproveEnum.isApprove(approveConfig) && WorkOrderStateEnum.CREATED.getCode().equals(entity.getState())) {
            if (Boolean.TRUE.equals(entity.getIsSubmitApprove())) {
                // 待提交或者已驳回时，提交审批
                entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
                // 外部系统审批
                if (!IsApproveEnum.SYSTEM.getCode().equals(approveConfig)) {
                    submitOtherApprove = true;
                }
            } else if (ApprovalStatusEnum.REJECTED.getCode() == entity.getApprovalStatus()) {
                // 已驳回保存后，审批状态改为待提交
                entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_SUBMIT.getCode());
            }
        }
        this.updateById(entity);
        // 更新
        updateDeliveryApplication(preEntity, entity);
        // 外部系统审批
        if (submitOtherApprove) {
            DeliveryApplicationEntity orderObject = getDeliveryApplicationDetail(entity.getId());
            SubmitApproveDTO approveDto = SubmitApproveDTO.builder()
                    .fullPathCode(ApproveModuleEnum.DELIVERY_APPLICATION.getReleasedCode())
                    .orderNumber(orderObject.getApplicationNum())
                    .orderObject(orderObject)
                    .userName(entity.getCreateBy())
                    .build();
            // 提交企微审批
            String outerApproveNumber = approveTemplateService.wechatApprove(approveDto);
            this.lambdaUpdate().eq(DeliveryApplicationEntity::getApplicationNum, entity.getApplicationNum())
                    .set(DeliveryApplicationEntity::getOuterApproveNumber, outerApproveNumber)
                    .update();
        }
        if (!preState.equals(newState)) {
            //变更为取消状态需要将下推数量改为0
            if (Objects.equals(DeliveryApplicationStateEnum.CANCELED.getCode(), entity.getState())) {
                OrderPushDownRecordEntity build = OrderPushDownRecordEntity.builder().
                        targetOrderType(OrderNumTypeEnum.DELIVERY_APPLICATION.getTypeCode())
                        .targetOrderNumber(entity.getApplicationNum()).abnormalRemark(com.yelink.dfscommon.constant.Constant.CANCEL).build();
                orderPushDownRecordService.batchUpdateAbnormalRemarkRecord(Collections.singletonList(build));
            }
            // 如果状态发生变更，需要发布状态变更消息
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_STATE_TOPIC, KafkaMessageTypeEnum.DELIVERY_APPLICATION_STATUS_CHANGE_MESSAGE);
            //销售出货状态变化通知
            sendStateChangeNotice(preState, entity);
        }
        // 如果更新出货申请信息的时候，则发布事件消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.DELIVERY_APPLICATION_UPDATE_MESSAGE);
        // 计算出货申请数量并更新订单物料表
        messagePushToKafkaService.pushNewMessage(entity.getSaleOrderNumber(), Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.BACK_APPLIED_SHIPMENT_QUANTITY);
        writeBackSaleOrder2DeliveryApplication.dealWriteBack(entity);
        //注册任务中心
        pushToTask(true, entity);
    }

    public void pushToTask(boolean register, DeliveryApplicationEntity o) {
        MaterialListStateEnum stateEnum = MaterialListStateEnum.getByCode(o.getState());
        TaskUpsertDTO task = TaskUpsertDTO.builder()
                .orderCategory(OrderCategoryEnum.DELIVERY_APPLICATION.getCode())
                .orderNumber(o.getApplicationNum())
                .upstreamOrderCategory(o.getSaleOrderNumber() == null ? null : OrderCategoryEnum.SALE_ORDER.getCode())
                .upstreamOrderNumber(o.getSaleOrderNumber())
                .taskProgress(progress(o.getMaterialEntities()))
                .userVO(TaskUserVO.builder()
                        .players(Arrays.asList(
                                TaskUserVO.UserVO.builder().username(o.getCreateBy()).build(),
                                TaskUserVO.UserVO.builder().username(o.getUpdateBy()).build(),
                                TaskUserVO.UserVO.builder().username(o.getApprover()).build(),
                                TaskUserVO.UserVO.builder().username(o.getActualApprover()).build()
                        ))
                        .directors(Collections.singletonList(
                                TaskUserVO.UserVO.builder().username(o.getCreateBy()).build()
                        ))
                        .build()
                )
                .operator(Optional.ofNullable(o.getUpdateBy()).orElse(o.getCreateBy()))
                .rows(Optional.ofNullable(o.getMaterialEntities()).orElse(Collections.emptyList()).stream()
                        .filter(e -> e.getId() != null)
                        .map(e -> TaskUpsertRowDTO.builder()
                                .materialCode(e.getMaterialCode())
                                .materialLineId(e.getId().longValue())
                                .build()
                        )
                        .collect(Collectors.toList())
                )
                .build();
        if (stateEnum != null) {
            task.setOrderState(String.valueOf(stateEnum.getCode()));
            task.setOrderStateName(stateEnum.getName());
            switch (stateEnum) {
                case CREATED:
                case RELEASED:
                    task.setTaskState(TaskStateEnum.IN_PROGRESS.getCode());
                    break;
                case FINISHED:
                case CLOSED:
                case CANCELED:
                    task.setTaskState(TaskStateEnum.COMPLETE.getCode());
                    break;
            }
        }
        if (register) {
            taskRegister.upsertTask(task);
        } else {
            taskRegister.deleteTask(JacksonUtil.convertObject(task, TaskDeleteDTO.class));
        }
    }

    private double progress(List<DeliveryApplicationMaterialEntity> relatedMaterialList) {
        if (CollectionUtils.isEmpty(relatedMaterialList)) {
            return 0d;
        }
        BigDecimal salesQuantity = relatedMaterialList.stream().map(DeliveryApplicationMaterialEntity::getSalesQuantity).filter(Objects::nonNull).map(BigDecimal::valueOf).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        BigDecimal stockQuantity = relatedMaterialList.stream().map(DeliveryApplicationMaterialEntity::getOutStockQuantity).filter(Objects::nonNull).map(BigDecimal::valueOf).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        if (stockQuantity.equals(BigDecimal.ZERO)) {
            return 0d;
        }
        return NullableDouble.of(stockQuantity).div(salesQuantity).scale(3).upper(1).cal(0);
    }

    /**
     * 修改销售出货单
     *
     * @param entity
     */
    private void updateDeliveryApplication(DeliveryApplicationEntity preEntity, DeliveryApplicationEntity entity) {
        Integer id = entity.getId();
        String applicationNum = entity.getApplicationNum();
        //保存物料明细
        List<DeliveryApplicationMaterialEntity> materialEntities = entity.getMaterialEntities();
        // 创建 -> 生效状态,可能删除物料
        List<Integer> ids = materialEntities.stream().map(DeliveryApplicationMaterialEntity::getId).collect(Collectors.toList());
        // 获取原用料清单绑定的物料
        List<DeliveryApplicationMaterialEntity> deliveryApplicationMaterialEntities = applicationMaterialService.lambdaQuery().eq(DeliveryApplicationMaterialEntity::getDeliveryApplicationId, preEntity.getId()).list();
        // 删除不存在的数据
        List<Integer> deletePreRowIds = deliveryApplicationMaterialEntities.stream()
                .map(DeliveryApplicationMaterialEntity::getId)
                .filter(preId -> !ids.contains(preId))
                .collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(deletePreRowIds)) {
            applicationMaterialService.removeByIds(deletePreRowIds);
        }
        materialEntities.forEach(materielEntity -> {
            if (Objects.isNull(materielEntity.getId())) {
                materielEntity.setDeliveryApplicationId(id);
                materielEntity.setDeliveryApplicationNum(applicationNum);
                // 这里前端传了物料的创建时间,需要覆盖
                materielEntity.setCreateTime(preEntity.getCreateTime());
            }
        });
        applicationMaterialService.saveOrUpdateBatch(materialEntities);
    }

    /**
     * 删除出货申请记录
     *
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeliveryApplicationEntity deleteDeliveryApplication(Integer id) {
        DeliveryApplicationEntity entity = this.getById(id);
        if (entity.getState() != DeliveryApplicationStateEnum.CREATED.getCode()) {
            throw new ResponseException(RespCodeEnum.STOCK_ORDER_HAS_RELEASED);
        }
        //1、删除关联物料信息
        QueryWrapper<DeliveryApplicationMaterialEntity> applicationMaterialWrapper = new QueryWrapper<>();
        applicationMaterialWrapper.lambda().eq(DeliveryApplicationMaterialEntity::getDeliveryApplicationId, id);
        applicationMaterialService.remove(applicationMaterialWrapper);
        this.removeById(id);
        // 下游单据删除时,上游单据的下推记录进行删除
        pushDownRecordService.deleteRecord(PushDownRecordDeleteDTO.builder()
                .targetOrderType(OrderNumTypeEnum.DELIVERY_APPLICATION.getTypeCode())
                .targetOrderNumber(entity.getApplicationNum())
                .build());
        // 计算出货申请数量并更新订单物料表
        messagePushToKafkaService.pushNewMessage(entity.getSaleOrderNumber(), Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.BACK_APPLIED_SHIPMENT_QUANTITY);
        // 如果删除出货申请信息的时候，则发布事件消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.DELIVERY_APPLICATION_DELETE_MESSAGE);
        //注册任务中心
        pushToTask(false, entity);
        return entity;


    }

    /**
     * 查询销售出货单详情
     *
     * @param applicationId
     * @return
     */
    @Override
    public DeliveryApplicationEntity getDeliveryApplicationDetail(Integer applicationId) {
        DeliveryApplicationEntity entity = this.getById(applicationId);
        setDetail(entity);
        return entity;
    }

    /**
     * 通过单号查询销售出货单详情
     *
     * @param applicationNum
     * @return
     */
    @Override
    public DeliveryApplicationEntity getDetailByApplicationNum(String applicationNum) {
        LambdaQueryWrapper<DeliveryApplicationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeliveryApplicationEntity::getApplicationNum, applicationNum);
        DeliveryApplicationEntity entity = this.getOne(wrapper);
        if (entity != null) {
            setDetail(entity);
        }
        return entity;
    }

    @Override
    public void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username) {
        if (id == null) {
            return;
        }
        LambdaQueryWrapper<DeliveryApplicationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(DeliveryApplicationEntity::getId, DeliveryApplicationEntity::getState, DeliveryApplicationEntity::getApprovalStatus)
                .eq(DeliveryApplicationEntity::getId, id);
        DeliveryApplicationEntity entity = this.getOne(wrapper);
        if (entity == null || entity.getState() == null) {
            return;
        }
        Integer preApprovalStatus = entity.getApprovalStatus();
        if (preApprovalStatus == null) {
            preApprovalStatus = entity.getState().equals(DeliveryApplicationStateEnum.CREATED.getCode()) ?
                    ApprovalStatusEnum.TO_BE_APPROVAL.getCode() : ApprovalStatusEnum.REJECTED.getCode();
        }
        boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();

        boolean toReject = approvalStatus == ApprovalStatusEnum.REJECTED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
        if (toApproved || toReject) {
            LambdaUpdateWrapper<DeliveryApplicationEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(DeliveryApplicationEntity::getId, id)
                    .set(DeliveryApplicationEntity::getApprovalStatus, approvalStatus)
                    .set(DeliveryApplicationEntity::getApprovalSuggestion, approvalSuggestion)
                    .set(DeliveryApplicationEntity::getActualApprover, username)
                    .set(DeliveryApplicationEntity::getUpdateBy, username)
                    .set(DeliveryApplicationEntity::getUpdateTime, new Date())
                    .set(DeliveryApplicationEntity::getApprovalTime, new Date());
            if (toApproved) {
                uw.set(DeliveryApplicationEntity::getState, DeliveryApplicationStateEnum.RELEASED.getCode());
            }
            this.update(uw);
        }
    }

    @Override
    public void approveBatch(ApproveBatchDTO dto) {
        List<Integer> ids = dto.getIds();
        Integer approvalStatus = dto.getApprovalStatus();
        if (CollectionUtils.isEmpty(ids) || approvalStatus == null) {
            return;
        }
        List<DeliveryApplicationEntity> entities = this.listByIds(ids);
//        List<String> approvers = entities.stream().map(DeliveryApplicationEntity::getApprover).distinct().collect(Collectors.toList());
//        approvers.remove(dto.getActualApprover());
//        if (!CollectionUtils.isEmpty(approvers)) {
//            throw new ResponseException(RespCodeEnum.CURRENT_USER_CAN_ONLY_APPROVED_HIS_OWN);
//        }
        List<DeliveryApplicationEntity> list = entities.stream().filter(o -> DeliveryApplicationStateEnum.CREATED.getCode() == o.getState())
                .peek(o -> {
                    if (o.getApprovalStatus() == null) {
                        o.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
                    }
                })
                .filter(o -> o.getApprovalStatus().equals(ApprovalStatusEnum.TO_BE_APPROVAL.getCode()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Date date = new Date();
        for (DeliveryApplicationEntity entity : list) {
            Integer preApprovalStatus = entity.getApprovalStatus();
            entity.setApprovalStatus(approvalStatus);
            entity.setApprovalSuggestion(dto.getApprovalSuggestion());
            entity.setActualApprover(dto.getActualApprover());
            entity.setApprovalTime(date);

            boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                    && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
            orderApprove(entity, toApproved);
            if (toApproved) {
                entity.setState(DeliveryApplicationStateEnum.RELEASED.getCode());
            }
        }
        this.updateBatchById(list);
    }

    @Override
    public void orderApprove(DeliveryApplicationEntity entity, boolean toApproved) {
        Integer oldState = entity.getState();
        if (toApproved) {
            entity.setState(DeliveryApplicationStateEnum.RELEASED.getCode());
        }
        boolean update = this.updateById(entity);
        if (update && toApproved && !entity.getState().equals(oldState)) {
            //推送状态变更消息
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.DELIVERY_APPLICATION_STATUS_CHANGE_MESSAGE);
            //销售出货状态变化通知
            sendStateChangeNotice(oldState, entity);
        }
    }

    @Override
    public List<DeliveryApplicationEntity> getListByCodes(List<String> orderNumberList) {
        if (CollectionUtils.isEmpty(orderNumberList)) {
            return new ArrayList<>();
        }
        return this.lambdaQuery()
                .in(DeliveryApplicationEntity::getApplicationNum, orderNumberList)
                .list();
    }

    private void setDetail(DeliveryApplicationEntity entity) {
        getDeliveryApplicationMaterial(entity);
        entity.setStateName(DeliveryApplicationStateEnum.getNameByCode(entity.getState()));
        List<DeliveryApplicationEntity> list = new ArrayList<>();
        list.add(entity);
        setNameForList(list);
    }

    private void getDeliveryApplicationMaterial(DeliveryApplicationEntity entity) {
        QueryWrapper<DeliveryApplicationMaterialEntity> materielWrapper = new QueryWrapper<>();
        materielWrapper.lambda().eq(DeliveryApplicationMaterialEntity::getDeliveryApplicationId, entity.getId());
        List<DeliveryApplicationMaterialEntity> materielEntities = applicationMaterialService.list(materielWrapper);
        for (DeliveryApplicationMaterialEntity materielEntity : materielEntities) {
            materielEntity.setMaterialFields(materialService.getEntityByCodeAndSkuId(materielEntity.getMaterialCode(), materielEntity.getSkuId()));
            materielEntity.setIsGiftName(materielEntity.getIsGift() ? "是" : "否");
        }
        entity.setMaterialEntities(materielEntities);
    }

    /**
     * 处理状态和名称
     */
    public void setNameForList(List<DeliveryApplicationEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Set<String> usernameSet = list.stream().map(DeliveryApplicationEntity::getCreateBy).filter(Objects::nonNull).collect(Collectors.toSet());
        usernameSet.addAll(list.stream().map(DeliveryApplicationEntity::getUpdateBy).filter(Objects::nonNull).collect(Collectors.toSet()));
        usernameSet.addAll(list.stream().map(DeliveryApplicationEntity::getApprover).filter(Objects::nonNull).collect(Collectors.toSet()));
        usernameSet.addAll(list.stream().map(DeliveryApplicationEntity::getActualApprover).filter(Objects::nonNull).collect(Collectors.toSet()));
        usernameSet.addAll(list.stream().map(DeliveryApplicationEntity::getApplicant).filter(Objects::nonNull).collect(Collectors.toSet()));
        List<SysUserEntity> userList = userService.getListByUserNames(usernameSet);
        Map<String, String> nickNames = userList.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        Map<String, String> signatureUrlMap = userList.stream().filter(o -> StringUtils.isNotBlank(o.getSignatureUrl())).collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getSignatureUrl));
        List<BusinessTypeListVO> businessTypeListVOS = orderTypeConfigService.getOrderTypeListByOrderCategory(OrderTypeSelectDTO.builder().categoryCode(Constant.DELIVERY_APPLICATION).build());
        Map<String, List<BusinessTypeListVO.OrderTypeListVO>> businessMap = businessTypeListVOS.stream().collect(Collectors.toMap(BusinessTypeListVO::getBusinessTypeCode, BusinessTypeListVO::getOrderTypeListVOList));
        Map<String, String> orderTypeMap = businessMap.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toMap(BusinessTypeListVO.OrderTypeListVO::getOrderType, BusinessTypeListVO.OrderTypeListVO::getOrderTypeName));
        Map<String, String> businessTypeMap = businessTypeListVOS.stream().collect(Collectors.toMap(BusinessTypeListVO::getBusinessTypeCode, BusinessTypeListVO::getBusinessTypeName));
        for (DeliveryApplicationEntity entity : list) {
            // 展示状态名
            entity.setStateName(DeliveryApplicationStateEnum.getNameByCode(entity.getState()));
            entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
            // 展示人名
            entity.setActualApproverName(nickNames.getOrDefault(entity.getActualApprover(), entity.getActualApprover()));
            entity.setActualApproverSignatureUrl(signatureUrlMap.get(entity.getActualApprover()));
            entity.setApproverName(nickNames.getOrDefault(entity.getApprover(), entity.getApprover()));
            entity.setCreateByName(nickNames.getOrDefault(entity.getCreateBy(), entity.getCreateBy()));
            entity.setUpdateByName(nickNames.getOrDefault(entity.getUpdateBy(), entity.getUpdateBy()));
            entity.setApplicantName(nickNames.getOrDefault(entity.getApplicant(), entity.getApplicant()));
            entity.setOrderTypeName(orderTypeMap.get(entity.getOrderType()));
            entity.setBusinessTypeName(businessTypeMap.get(entity.getBusinessType()));
        }
        ;

        List<String> saleOrderNumbers = list.stream().map(DeliveryApplicationEntity::getSaleOrderNumber).distinct().collect(Collectors.toList());
        PageResult<SaleOrderVO> pageResult = extSaleOrderInterface.getPage(SaleOrderSelectOpenDTO.builder().saleOrderNumbers(saleOrderNumbers).build());
        if (CollectionUtils.isEmpty(pageResult.getRecords())) {
            return;
        }
        Map<String, SaleOrderVO> orderMap = pageResult.getRecords().stream().collect(Collectors.toMap(SaleOrderVO::getSaleOrderNumber, o -> o));
        for (DeliveryApplicationEntity entity : list) {
            entity.setStateName(DeliveryApplicationStateEnum.getNameByCode(entity.getState()));
            SaleOrderVO saleOrderEntity = orderMap.get(entity.getSaleOrderNumber());
            if (saleOrderEntity != null) {
                entity.setSaleOrderId(saleOrderEntity.getSaleOrderId());
                entity.setSaleOrderName(saleOrderEntity.getSaleOrderNumber());
                entity.setCustomerCode(saleOrderEntity.getCustomerCode());
                entity.setCustomerName(saleOrderEntity.getCustomerName());
            }
        }
    }

    @Override
    public List<SalePushDeliveryApplicationOrderDTO.PushMaterialListVO> getSalePushMaterialList(AbstractPushDTO pushDown) {
        List<SourceOrderPushDownMaterialListVO> sourcePushDownMaterialList = pushDown.getSourcePushDownMaterialList();
        if (CollectionUtils.isEmpty(sourcePushDownMaterialList)) {
            return new ArrayList<>();
        }
        List<String> saleOrderNumbers = sourcePushDownMaterialList.stream().map(SourceOrderPushDownMaterialListVO::getSourceOrderNumber).collect(Collectors.toList());
        SaleOrderSelectOpenDTO saleOrderSelectDTO = SaleOrderSelectOpenDTO.builder()
                .showType(ShowTypeEnum.MATERIAL.getType())
                .saleOrderNumbers(saleOrderNumbers)
                .build();
        PageResult<SaleOrderVO> saleOrderPage = extSaleOrderInterface.getPage(saleOrderSelectDTO);
        if (CollectionUtils.isEmpty(saleOrderPage.getRecords())) {
            throw new ResponseException("所选销售订单不存在");
        }
        Map<String, SaleOrderVO> saleOrderMap = saleOrderPage.getRecords().stream().collect(Collectors.toMap(SaleOrderVO::getSaleOrderNumber, v -> v, (v1, v2) -> v1));
        Map<Integer, SaleOrderMaterialEntity> idSaleOrderMaterialMap = saleOrderPage.getRecords().stream().collect(Collectors.toMap(saleOrderVO -> saleOrderVO.getSaleOrderMaterial().getId(), SaleOrderVO::getSaleOrderMaterial));

        String username = userAuthenService.getUsername();

        // 如果存在字段映射关系，需将上游单据的值赋值到对应下游单据的值进去
        List<FieldMappingEntity> fieldMappings = fieldMappingService.getFieldMappingList(FieldMappingSelectDTO.builder()
                .upstreamOrderType(OrderCategoryEnum.SALE_ORDER.getCode())
                .downstreamOrderType(OrderCategoryEnum.DELIVERY_APPLICATION.getCode())
                .build());

        List<SalePushDeliveryApplicationOrderDTO.PushMaterialListVO> retList = new ArrayList<>();
        try {
            for (SourceOrderPushDownMaterialListVO pushMaterial : sourcePushDownMaterialList) {
                SaleOrderMaterialEntity saleOrderMaterial = idSaleOrderMaterialMap.get(pushMaterial.getSourceOrderMaterialId());
                SaleOrderVO saleOrder = saleOrderMap.get(pushMaterial.getSourceOrderNumber());
                if (Objects.isNull(saleOrderMaterial) || Objects.isNull(saleOrder)) {
                    continue;
                }
                // 组装拓展字段实体，用于字段映射下推
                SaleOrderExtendDTO extendDTO = SaleOrderExtendDTO.getSaleOrderExtendDTO(saleOrder, saleOrderMaterial);
                MaterialEntity materialEntity = materialService.getEntityByCodeAndSkuId(pushMaterial.getMaterialCode(), pushMaterial.getSkuId());
                retList.add(SalePushDeliveryApplicationOrderDTO.PushMaterialListVO.builder()
                        .sourceOrderMaterialId(pushMaterial.getSourceOrderMaterialId())
                        .sourceOrderNumber(pushMaterial.getSourceOrderNumber())
                        .relateOrderMaterialId(saleOrderMaterial.getId())
                        .materialId(materialEntity.getId())
                        .materialCode(pushMaterial.getMaterialCode())
                        .materialName(materialEntity.getName())
                        .materialType(materialEntity.getType())
                        .skuId(pushMaterial.getSkuId())
                        .materialFields(materialEntity)
                        .thisPushDownQuantity(pushMaterial.getThisPushDownQuantity())
                        .saleOrderId(saleOrder.getSaleOrderId())
                        .saleOrderNumber(saleOrder.getSaleOrderNumber())
                        .applicant(username)
                        .remark(saleOrder.getRemark())
                        .externalMaterialId(saleOrderMaterial.getExternalMaterialId())
                        .isGift(saleOrderMaterial.getIsGift())
                        .remark(saleOrder.getRemark())
                        .externalMaterialId(saleOrderMaterial.getExternalMaterialId())
                        .amount(pushMaterial.getThisPushDownQuantity())
                        .salesQuantity(saleOrderMaterial.getSalesQuantity())
                        .customerMaterialCode(saleOrderMaterial.getCustomerMaterialCode())
                        .customerMaterialName(saleOrderMaterial.getCustomerMaterialName())
                        .requireGoodsDate(saleOrderMaterial.getRequireGoodsDate())
                        .businessUnitCode(saleOrderMaterial.getBusinessUnitCode())
                        .businessUnitName(saleOrderMaterial.getBusinessUnitName())
                        .deliveryApplicationExtendFieldOne(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationExtendFieldOne", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationExtendFieldTwo(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationExtendFieldTwo", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationExtendFieldThree(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationExtendFieldThree", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationExtendFieldFour(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationExtendFieldFour", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationExtendFieldFive(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationExtendFieldFive", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationExtendFieldSix(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationExtendFieldSix", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationExtendFieldSeven(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationExtendFieldSeven", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationExtendFieldEight(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationExtendFieldEight", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationExtendFieldNine(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationExtendFieldNine", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationExtendFieldTen(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationExtendFieldTen", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationMaterialExtendFieldOne(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationMaterialExtendFieldOne", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationMaterialExtendFieldTwo(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationMaterialExtendFieldTwo", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationMaterialExtendFieldThree(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationMaterialExtendFieldThree", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationMaterialExtendFieldFour(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationMaterialExtendFieldFour", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationMaterialExtendFieldFive(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationMaterialExtendFieldFive", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationMaterialExtendFieldSix(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationMaterialExtendFieldSix", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationMaterialExtendFieldSeven(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationMaterialExtendFieldSeven", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationMaterialExtendFieldEight(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationMaterialExtendFieldEight", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationMaterialExtendFieldNine(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationMaterialExtendFieldNine", extendDTO, SaleOrderExtendDTO.class))
                        .deliveryApplicationMaterialExtendFieldTen(ColumnUtil.getFieldMappingValue(fieldMappings, "deliveryApplicationMaterialExtendFieldTen", extendDTO, SaleOrderExtendDTO.class))
                        .build());
            }
        } catch (Exception e) {
            throw new ResponseException("字段映射异常");
        }
        return retList;
    }

    @Transactional(rollbackFor = Exception.class)
    @Async
    @Override
    public void salePushDeliveryApplicationOrder(SalePushDeliveryApplicationOrderDTO.PushOrderReq pushDown, String username, String code,
                                                com.yelink.oplog.context.RequestContextHelper.RequestContext context) {
        List<SourceOrderPushDownMaterialListVO> sourcePushDownMaterialList = pushDown.getSourcePushDownMaterialList();
        List<SalePushDeliveryApplicationOrderDTO.PushMaterialListVO> pushOrderMaterialList = pushDown.getPushOrderMaterialList();
        // 下推的单据
        List<String> pushSourceOrderNumbers = sourcePushDownMaterialList.stream().map(SourceOrderPushDownMaterialListVO::getSourceOrderNumber).distinct().collect(Collectors.toList());
        String progressKey = RedisKeyPrefix.PUSH_DOWN_PROGRESS + code;
        // 初始化进度，获取锁（给单加锁,同一个单，在没有下推完成之前，不能多次下推）
        // 对用户也要加锁（如果不加，后续取缓存的时候有问题）
        commonService.initLockProgress(progressKey, pushSourceOrderNumbers, RedisKeyPrefix.SALE_ORDER_PUSH_DOWN_LOCK, 10, TimeUnit.MINUTES, username);
        try {
            // 获取下推规则详情
            ActualPushDownConfigDTO pushDownConfig = pushDownConfigService.getPushDownConfig(pushDown.getItemId());
            // 是否开启审批
            boolean enableApproval = approveConfigService.getConfigByCode(ApproveModuleEnum.DELIVERY_APPLICATION.getCode());
            // 下推成生效状态,但开启了审批
            boolean approvalAndReleased = enableApproval && Integer.valueOf(pushDownConfig.getTargetOrderState()).equals(DeliveryApplicationStateEnum.RELEASED.getCode());
            int pushOrderState = approvalAndReleased ? DeliveryApplicationStateEnum.CREATED.getCode() : Integer.parseInt(pushDownConfig.getTargetOrderState());

            List<DeliveryApplicationEntity> saves = new ArrayList<>();
            for (SalePushDeliveryApplicationOrderDTO.PushMaterialListVO pushMaterial : pushOrderMaterialList) {
                DeliveryApplicationMaterialEntity applicationMaterialBuild = new DeliveryApplicationMaterialEntity();
                BeanUtils.copyProperties(pushMaterial, applicationMaterialBuild);
                applicationMaterialBuild.setMaterialCode(pushMaterial.getMaterialCode());
                applicationMaterialBuild.setRelateOrderMaterialId(pushMaterial.getRelateOrderMaterialId());

                List<DeliveryApplicationEntity> sampleSaves = saves.stream().filter(res -> res.getSaleOrderNumber().equals(pushMaterial.getSaleOrderNumber())).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(sampleSaves)) {
                    // 同一个销售订单下的物料行只创建一个出货申请单
                    pushMaterial.setApplicationNum(sampleSaves.get(0).getApplicationNum());

                    sampleSaves.get(0).getMaterialEntities().add(applicationMaterialBuild);
                } else {
                    // 单号
                    String applicationNum = getRuleGenerateCode(pushDown.getRuleId(), pushMaterial.getPrefixDetail(), pushMaterial.getSaleOrderNumber());
                    // 新增时有自动生成单号逻辑
                    applicationNum = StringUtils.isNotBlank(applicationNum) ? applicationNum : getSysDeliveryApplicationNum(1);
                    pushMaterial.setApplicationNum(applicationNum);
                    // 构造新增对象
                    DeliveryApplicationEntity build = new DeliveryApplicationEntity();
                    BeanUtils.copyProperties(pushMaterial, build);
                    build.setApplicationNum(applicationNum);
                    build.setMaterialEntities(Stream.of(applicationMaterialBuild).collect(Collectors.toList()));
                    build.setCreateBy(username);
                    saves.add(build);
                }
            }
            // 新增
            List<String> pushCreateOrderCodes = new ArrayList<>();
            for (int i = 0; i < saves.size(); i++) {
                DeliveryApplicationEntity save = saves.get(i);
                // 更新修改人字段
                save.setUpdateBy(username);
                if (pushOrderState == PurchaseStateEnum.CREATED.getCode()) {
                    this.createDeliveryApplication(save);
                } else {
                    this.createReleased(save);
                }
                pushCreateOrderCodes.add(save.getApplicationNum());
                // 计算进度
                Double process = MathUtil.divideDouble(i + 1, pushOrderMaterialList.size(), 2);
                process = process.equals(1.0) ? 0.99 : process;
                commonService.updateProgress(progressKey, process, null);
            }

            List<DeliveryApplicationMaterialEntity> addMaterialList = applicationMaterialService.lambdaQuery()
                    .in(DeliveryApplicationMaterialEntity::getDeliveryApplicationNum, pushCreateOrderCodes).list();
            // 记录下推记录
            List<OrderPushDownRecordEntity> pushRecords = new ArrayList<>();
            for (SourceOrderPushDownMaterialListVO sourcePush : sourcePushDownMaterialList) {
                // 找到后台新增的单据物料行，只有一个
                List<DeliveryApplicationMaterialEntity> addList = addMaterialList.stream()
                        .filter(res -> res.getRelateOrderMaterialId().equals(sourcePush.getSourceOrderMaterialId()))
                        .collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(addList)) {
                    pushRecords.add(OrderPushDownRecordEntity.builder()
                            .sourceOrderType(pushDownConfig.getSourceOrderType())
                            .sourceOrderNumber(sourcePush.getSourceOrderNumber())
                            .sourceOrderMaterialId(sourcePush.getSourceOrderMaterialId())
                            .materialCode(sourcePush.getMaterialCode())
                            .pushDownQuantity(sourcePush.getThisPushDownQuantity())
                            .targetOrderType(pushDownConfig.getTargetOrderType())
                            .targetOrderNumber(addList.get(0).getDeliveryApplicationNum())
                            .targetOrderPushDownQuantity(addList.get(0).getAmount())
                            .targetOrderMaterialCode(addList.get(0).getMaterialCode())
                            .targetOrderMaterialId(addList.get(0).getId())
                            .pushDownCode(code)
                            .createBy(username)
                            .build());
                }
            }
            List<OrderPushDownRecordEntity> savedRecords = orderPushDownRecordService.batchAddRecord(pushRecords);

            // 🔥 手动记录操作日志（批量操作，使用传入的上下文）
            String batchId = opLogManualRecorder.startBatch();
            for (OrderPushDownRecordEntity record : savedRecords) {
                String detail = String.format("""
                                从原单据号%s下推到【%s】%s
                                原单据下推数量：%.2f
                                目标单据物料编码：%s""",
                        record.getSourceOrderNumber(),
                        record.getTargetOrderTypeName(), record.getTargetOrderNumber(),
                        record.getPushDownQuantity(), record.getTargetOrderMaterialCode());
                opLogManualRecorder.recordWithContext(
                        OpLogRecordRequest.inBatch(
                                batchId,
                                "下推",
                                com.yelink.oplog.constant.OperationType.PUSH,
                                record.getTargetOrderTypeName(),
                                record.getTargetOrderNumber(),
                                detail,
                                username
                        ),
                        context  // 🔥 传入从主线程获取的上下文
                );
            }

            // 手动更新进度
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(String.format("下推了%s个销售出货单，其中成功%s个，失败0个；", pushCreateOrderCodes.size(), pushCreateOrderCodes.size()));
            if (approvalAndReleased) {
                stringBuilder.append("\n当前单据已开启审批流程现已下推单据为创建态，请审批后进行生效。");
            }
            commonService.updateProgress(progressKey, 1.0, stringBuilder.toString());
        } catch (Exception e) {
            commonService.importProgressException(progressKey, e);
            log.warn("下推过程中出错", e);
        } finally {
            // 删除锁
            commonService.releaseLock(pushSourceOrderNumbers, RedisKeyPrefix.SALE_ORDER_PUSH_DOWN_LOCK, username);
        }
    }

    @Override
    public List<DeliveryApplicationMaterialListVO> getPushDownMaterialList(OrderMaterialListDTO dto) {
        // 如果不支持反选下推，则直接返回
        if (Boolean.FALSE.equals(dto.getIsSupportMaterialLineReversePushDown())) {
            return new ArrayList<>();
        }
        List<DeliveryApplicationMaterialEntity> applicationMaterialEntities = applicationMaterialService.listByIds(dto.getOrderMaterialIds());
        // 获取物料列表
        Set<String> materialCodes = applicationMaterialEntities.stream().map(DeliveryApplicationMaterialEntity::getMaterialCode).collect(Collectors.toSet());
        List<MaterialEntity> materialEntities = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list();
        Map<String, MaterialEntity> codeMaterialMap = materialEntities.stream().collect(Collectors.toMap(MaterialEntity::getCode, v -> v));
        // 获取下推记录列表
        PushDownRecordSelectDTO recordSelectDTO = PushDownRecordSelectDTO.builder()
                .sourceOrderType(dto.getSourceOrderType())
                .sourceOrderMaterialIds(dto.getOrderMaterialIds())
                .targetOrderType(dto.getTargetOrderType())
                .build();
        Page<OrderPushDownRecordEntity> recordPage = pushDownRecordService.getRecordList(recordSelectDTO);
        Map<Integer, List<OrderPushDownRecordEntity>> map = recordPage.getRecords().stream().collect(Collectors.groupingBy(OrderPushDownRecordEntity::getSourceOrderMaterialId));
        List<DeliveryApplicationMaterialListVO> vos = applicationMaterialEntities.stream().map(o -> {
                    List<OrderPushDownRecordEntity> recordEntities = map.getOrDefault(o.getId(), new ArrayList<>());
                    // 过滤下推标识一致的数据（下推标识一致的数据说明是同一次的源单据下推）
                    List<OrderPushDownRecordEntity> distinctRecordEntities = recordEntities.stream().filter(WrapperUtil.distinctByKey(OrderPushDownRecordEntity::getPushDownCode)).collect(Collectors.toList());
                    double pushDownQuantitySum = distinctRecordEntities.stream().mapToDouble(OrderPushDownRecordEntity::getPushDownQuantity).sum();
                    String pushDownStatusName = pushDownQuantitySum == 0 ? "未下推" : pushDownQuantitySum < o.getAmount() ? "部分下推" : "已下推";
                    boolean materialPushDown = Objects.nonNull(dto.getOrderMaterialIds()) && dto.getOrderMaterialIds().contains(o.getId());
                    DeliveryApplicationMaterialListVO deliveryApplicationMaterialListVO = new DeliveryApplicationMaterialListVO();
                    //查询物料对应的仓库信息用户下推调拨单校验
//                    ResponseData stockInventoryByCode = stockInventoryDetailInterface.getWarehouseCodesByCode(o.getMaterialCode());
//                    List<StockInventoryDetailEntity> warehouseCodes = JacksonUtil.getResponseArray(stockInventoryByCode, StockInventoryDetailEntity.class);
//                    deliveryApplicationMaterialListVO.setStockInventoryDetailEntities(warehouseCodes);
                    OrderMaterialListVO materialListVO = DeliveryApplicationMaterialListVO.builder()
                            .sourceOrderMaterialId(o.getId())
                            .businessUnitCode(o.getBusinessUnitCode())
                            .businessUnitName(o.getBusinessUnitName())
                            .sourceOrderNumber(o.getDeliveryApplicationNum())
                            .materialCode(o.getMaterialCode())
                            .materialName(codeMaterialMap.getOrDefault(o.getMaterialCode(), new MaterialEntity()).getName())
                            .skuId(o.getSkuId())
                            .planQuantity(o.getAmount())
                            // 下推数量 = 关联的下推记录的下推数量之和
                            .pushDownQuantity(pushDownQuantitySum)
                            // 下推次数 = 关联的下推记录个数总和
                            .pushDownTimes(distinctRecordEntities.size())
                            // 本次下推数量 = 计划数量 - 已下推数量
                            .thisPushDownQuantity(MathUtil.sub(o.getAmount(), pushDownQuantitySum) < 0 ? 0 : MathUtil.sub(o.getAmount(), pushDownQuantitySum))
                            // 下推状态
                            // 未下推(下推数量=0)、部分下推（0<下推数量<计划数量）、已下推（下推数量>=计划数量）
                            .pushDownStatusName(pushDownStatusName)
                            // 前端勾选的数据(按单查询时全勾选)
                            .isChoose(com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isEmpty(dto.getOrderMaterialIds()) || materialPushDown)
                            .build();
                    BeanUtils.copyProperties(materialListVO, deliveryApplicationMaterialListVO);
                    return deliveryApplicationMaterialListVO;
                }
        ).collect(Collectors.toList());
        return vos;
    }


    public OrderTypeInfoVO checkOrderTypeAndBusinessType(String type, String fullPathCode) {
        if (org.springframework.util.StringUtils.isEmpty(type)) {
            return orderTypeConfigService.getDefaultOrderTypeCodeByCategoryCode(fullPathCode);
        }
        List<BusinessTypeListVO> businessTypeListVOS = orderTypeConfigService.getOrderTypeListByOrderCategory(OrderTypeSelectDTO.builder().categoryCode(fullPathCode).showType(OrderTypeShowTypeEnum.SHOW_ENABLE.getCode()).build());
        Map<String, List<BusinessTypeListVO.OrderTypeListVO>> businessMap = businessTypeListVOS.stream().collect(Collectors.toMap(BusinessTypeListVO::getBusinessTypeCode, BusinessTypeListVO::getOrderTypeListVOList));
        Map<String, String> collect = businessMap.entrySet().stream()
                .flatMap(entry -> entry.getValue().stream()
                        .map(orderType -> new AbstractMap.SimpleEntry<>(orderType.getOrderType(), entry.getKey())))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        String s = collect.get(type);
        if (org.springframework.util.StringUtils.isEmpty(s)) {
            throw new ResponseException("单据类型不存在系统中");
        }
        return OrderTypeInfoVO.builder()
                .orderType(type)
                .businessTypeCode(s)
                .build();
    }

    /**
     * 根据编码规则，拼接编码规则值，组装成单号
     */
    private String getRuleGenerateCode(Integer ruleId, String prefixDetail, String relatedSaleOrderCode) {
        if (StringUtils.isBlank(prefixDetail)) {
            return null;
        }
        // 拼接编码规则值
        Map<String, String> relatedMap = new HashMap<>(8);
        generateDeliveryCode(relatedSaleOrderCode, relatedMap);

        // 有numberRuleId时，使用编码规则生成编号
        RuleSeqDTO.RuleSeqDTOBuilder ruleSeqBuilder = RuleSeqDTO.builder().id(ruleId);

        // 使用工具类创建重复检查函数并生成唯一编码
        String orderCode = CodeDuplicateCheckUtil.generateUniqueCode(ruleSeqBuilder.build(), this, DeliveryApplicationEntity::getApplicationNum);

        // 编码规则有自动生成序号的，seq加1
        ruleSeqService.updateSeqEntity(relatedMap, ruleId, false);
        return orderCode;
    }

    private void generateDeliveryCode(String relatedSaleOrderCode, Map<String, String> relatedMap) {
        // 使用数据库中的配置代码
        relatedMap.put("saleOrderOnlyPushDown", relatedSaleOrderCode);
    }

    @Override
    public List<BillVo> judgeBeforeInsert(DeliveryApplicationEntity entity) {
        Map<Integer, Double> applicationMaterialMap = new HashMap<>();
        List<BillVo> billVos = new ArrayList<>();
        List<BillMaterialVo> billMaterialVos = new ArrayList<>();
        // 获取销售订单绑定的物料
        PageResult<SaleOrderVO> page = extSaleOrderInterface.getPage(SaleOrderSelectOpenDTO.builder().saleOrderNumber(entity.getSaleOrderNumber()).showType(ShowTypeEnum.MATERIAL.getType()).build());

        if (CollectionUtils.isEmpty(page.getRecords())) {
            return null;
        }
        Map<Integer, Double> saleOrderMaterialMap = page.getRecords().stream()
                .map(SaleOrderVO::getSaleOrderMaterial).collect(Collectors.toMap(SaleOrderMaterialEntity::getId, SaleOrderMaterialEntity::getSalesQuantity));
        // 获取此次绑定的物料信息
        List<DeliveryApplicationMaterialEntity> materialEntities = entity.getMaterialEntities();
        // 此判断是为了兼容销售出货单可以不绑定物料的情况，如果后续加了限制，可以删除这个判断
        if (CollectionUtils.isEmpty(materialEntities)) {
            return null;
        }
        Map<Integer, Double> thisMap = materialEntities.stream()
                .collect(Collectors.toMap(DeliveryApplicationMaterialEntity::getRelateOrderMaterialId, DeliveryApplicationMaterialEntity::getAmount));

        // 获取销售订单关联的销售出货单的物料数量之和(不包含取消状态下的单据)
        LambdaQueryWrapper<DeliveryApplicationEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(DeliveryApplicationEntity::getSaleOrderNumber, entity.getSaleOrderNumber());
        List<DeliveryApplicationEntity> applicationEntities = this.list(qw);
        List<Integer> ids = applicationEntities.stream()
                .filter(o -> !o.getState().equals(DeliveryApplicationStateEnum.CANCELED.getCode()))
                .map(DeliveryApplicationEntity::getId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(ids)) {
            LambdaQueryWrapper<DeliveryApplicationMaterialEntity> materielWrapper = new LambdaQueryWrapper<>();
            materielWrapper.in(DeliveryApplicationMaterialEntity::getDeliveryApplicationId, ids);
            List<DeliveryApplicationMaterialEntity> materielEntities = applicationMaterialService.list(materielWrapper);

            applicationMaterialMap = materielEntities.stream()
                    .filter(o -> thisMap.containsKey(o.getRelateOrderMaterialId()))
                    .collect(Collectors.toMap(DeliveryApplicationMaterialEntity::getRelateOrderMaterialId, DeliveryApplicationMaterialEntity::getAmount, Double::sum));
        }
        // 循环遍历本次提交的物料数量，如果销售订单关联的销售出货单的数量之和(包括当前的销售出货单) > 销售订单的计划数量，给前端提示
        for (Map.Entry<Integer, Double> entry : thisMap.entrySet()) {
            Integer relateSaleOrderMaterialId = entry.getKey();
            PageResult<SaleOrderVO> pageResult = extSaleOrderInterface.getPage(SaleOrderSelectOpenDTO.builder().showType(ShowTypeEnum.MATERIAL.getType()).saleOrderMaterialIds(Stream.of(relateSaleOrderMaterialId).collect(Collectors.toList())).build());

            double amount = entry.getValue();
            double saleOrderAmount = saleOrderMaterialMap.get(relateSaleOrderMaterialId) == null ? 0.0 : saleOrderMaterialMap.get(relateSaleOrderMaterialId);
            double beforeAddAmount = applicationMaterialMap.get(relateSaleOrderMaterialId) == null ? 0.0 : applicationMaterialMap.get(relateSaleOrderMaterialId);
            if (beforeAddAmount + amount > saleOrderAmount) {
                double diff = beforeAddAmount + amount - saleOrderAmount;
                billMaterialVos.add(BillMaterialVo.builder()
                        .materialCode(CollectionUtils.isEmpty(pageResult.getRecords()) ? null : pageResult.getRecords().get(0).getSaleOrderMaterial().getMaterialCode())
                        .quantity(diff)
                        .build());
            }
        }
        billVos.add(BillVo.builder()
                .billTypeCode(Constant.DELIVERY_APPLICATION)
                .relatedBillNumber(entity.getSaleOrderNumber())
                .relatedBillTypeCode(Constant.SALE_ORDER)
                .materialVos(billMaterialVos).build());
        return billVos;
    }

    @Override
    public List<DeliveryApplicationEntity> getEntityListBySaleOrder(String orderNumber) {
        LambdaQueryWrapper<DeliveryApplicationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeliveryApplicationEntity::getSaleOrderNumber, orderNumber).in(DeliveryApplicationEntity::getState, DeliveryApplicationStateEnum.RELEASED.getCode()
                , DeliveryApplicationStateEnum.CREATED.getCode(),
                DeliveryApplicationStateEnum.FINISHED.getCode(),
                DeliveryApplicationStateEnum.CLOSED.getCode());
        List<DeliveryApplicationEntity> list = this.list(wrapper);
        if (!CollectionUtils.isEmpty(list)) {
            list.forEach(this::setDetail);
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateState(BatchChangeStateDTO batchApprovalDTO, String username) {
        List<DeliveryApplicationEntity> list = this.lambdaQuery().in(DeliveryApplicationEntity::getId, batchApprovalDTO.getIds()).list();
        // 改状态时，要求状态都是一样的才能改
        long stateCount = list.stream().map(DeliveryApplicationEntity::getState).distinct().count();
        if (stateCount > 1) {
            throw new ResponseException(RespCodeEnum.MUST_BE_IN_THE_SAME_STATE_TO_MODIFY);
        }
        //开启审批后不可直接将创建状态改为生效
        Boolean responseObject = approveConfigService.getConfigByCode(ApproveModuleEnum.DELIVERY_APPLICATION.getCode());
        Integer integer = list.stream().map(DeliveryApplicationEntity::getState).distinct().collect(Collectors.toList()).get(0);
        if (MaterialStateEnum.CREATE.getCode() == integer && responseObject) {
            throw new ResponseException(RespCodeEnum.APPROVE_IS_USER_UPDATE_STATE_IS_EFFECT);
        }
        if (integer > batchApprovalDTO.getState()) {
            throw new ResponseException(RespCodeEnum.UPDATE_STATE_NOT_CROSS_LEVEL);
        }
        for (DeliveryApplicationEntity deliveryApplication : list) {
            Integer oldState = deliveryApplication.getState();
            deliveryApplication.setState(batchApprovalDTO.getState());
            deliveryApplication.setUpdateBy(username);
            boolean update = this.updateById(deliveryApplication);
            //变更为取消状态需要将下推数量改为0
            if (DeliveryApplicationStateEnum.CANCELED.getCode() == deliveryApplication.getState()) {
                OrderPushDownRecordEntity build = OrderPushDownRecordEntity.builder().
                        targetOrderType(OrderNumTypeEnum.DELIVERY_APPLICATION.getTypeCode())
                        .targetOrderNumber(deliveryApplication.getApplicationNum()).abnormalRemark(com.yelink.dfscommon.constant.Constant.CANCEL).build();
                orderPushDownRecordService.batchUpdateAbnormalRemarkRecord(Collections.singletonList(build));
            }
            if (update && !oldState.equals(batchApprovalDTO.getState())) {
                //推送状态变更消息
                messagePushToKafkaService.pushNewMessage(deliveryApplication, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.DELIVERY_APPLICATION_STATUS_CHANGE_MESSAGE);
                //销售出货状态变化通知
                sendStateChangeNotice(oldState, deliveryApplication);
            }
            messagePushToKafkaService.pushNewMessage(deliveryApplication, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.DELIVERY_APPLICATION_UPDATE_MESSAGE);
            //注册任务中心
            pushToTask(true, deliveryApplication);
        }
    }


    @Override
    public DeliveryApplicationEntity getSimpleEntityByApplicationNum(String applicationNum) {
        LambdaQueryWrapper<DeliveryApplicationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeliveryApplicationEntity::getApplicationNum, applicationNum);
        return this.getOne(wrapper);
    }


}
