package com.yelink.dfs.service.impl.stock;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.AppendixTypeEnum;
import com.yelink.dfs.constant.NumberRedisKeyPrefix;
import com.yelink.dfs.constant.product.MaterialStateEnum;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.constant.stock.StockDeliveryStateEnum;
import com.yelink.dfs.constant.stock.WarehouseTypeEnum;
import com.yelink.dfs.constant.task.TaskStateEnum;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfs.entity.stock.StockDeliveryEntity;
import com.yelink.dfs.entity.stock.StockDeliveryMaterialEntity;
import com.yelink.dfs.entity.stock.dto.StockDeliveryDTO;
import com.yelink.dfs.entity.stock.dto.StockDeliveryMaterialPageDTO;
import com.yelink.dfs.entity.stock.dto.StockMaterialSendRecordDTO;
import com.yelink.dfs.entity.task.dto.TaskDeleteDTO;
import com.yelink.dfs.entity.task.dto.TaskUpsertDTO;
import com.yelink.dfs.entity.task.dto.TaskUpsertRowDTO;
import com.yelink.dfs.entity.task.vo.TaskUserVO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.event.StockDeliveryStateEvent;
import com.yelink.dfs.mapper.stock.StockDeliveryMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.common.AppendixService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfs.service.stock.DeliveryApplicationService;
import com.yelink.dfs.service.stock.StockDeliveryMaterialService;
import com.yelink.dfs.service.stock.StockDeliveryService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.CodeDuplicateCheckUtil;
import com.yelink.dfscommon.api.dfs.OpenApiInterface;
import com.yelink.dfscommon.api.wms.StockInAndOutInterface;
import com.yelink.dfscommon.api.wms.StockRelateOrderInterface;
import com.yelink.dfscommon.api.wms.StockSaleInterface;
import com.yelink.dfscommon.api.wms.StockWarehouseInterface;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.constant.ams.MaterialListStateEnum;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.constant.wms.InputOrOutputRelateTypeEnum;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.MyPage;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderDetailDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import com.yelink.dfscommon.dto.wms.StockSaleNumberReq;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderMaterialEntity;
import com.yelink.dfscommon.entity.common.BatchChangeStateDTO;
import com.yelink.dfscommon.entity.wms.WarehouseEntity;
import com.yelink.dfscommon.entity.wms.WmsStockSale;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.FieldUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.service.KafkaWebSocketPublisher;
import com.yelink.inner.service.impl.kafka.task.TaskRegisterServiceImpl;
import com.yelink.sdk.task.constant.OrderCategoryEnum;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-07 17:43
 */
@Service
public class StockDeliveryServiceImpl extends ServiceImpl<StockDeliveryMapper, StockDeliveryEntity> implements StockDeliveryService {

    @Resource
    private SysUserService userService;
    @Resource
    private StockDeliveryMaterialService deliveryMaterialService;
    @Resource
    private ApproveConfigService approveConfigService;
    @Resource
    private ApplicationContext applicationContext;
    @Resource
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private StockWarehouseInterface warehouseInterface;
    @Resource
    private DeliveryApplicationService deliveryApplicationService;
    @Resource
    private MaterialService materialService;
    @Resource
    private OpenApiInterface openApiInterface;
    @Resource
    private StockSaleInterface stockSaleInterface;
    @Resource
    protected AppendixService appendixService;
    @Resource
    protected KafkaWebSocketPublisher kafkaWebSocketPublisher;
    @Resource
    protected UploadService uploadService;
    @Resource
    protected StockDeliveryServiceImpl stockDeliveryService;
    @Resource
    private TaskRegisterServiceImpl taskRegister;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    /**
     * 查询所有发货记录
     *
     * @param stockDeliveryDTO
     * @return
     */
    @Override
    public Page<StockDeliveryEntity> getList(StockDeliveryDTO stockDeliveryDTO) {
        Integer current = stockDeliveryDTO.getCurrent() == null ? 1 : stockDeliveryDTO.getCurrent();
        Integer size = stockDeliveryDTO.getSize() == null ? 10 : stockDeliveryDTO.getSize();
        LambdaQueryWrapper<StockDeliveryEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(Objects.nonNull(stockDeliveryDTO.getState()), StockDeliveryEntity::getState, stockDeliveryDTO.getState());
        lambda.eq(StringUtils.isNotBlank(stockDeliveryDTO.getSaleOrderCode()), StockDeliveryEntity::getSaleOrderCode, stockDeliveryDTO.getSaleOrderCode());
        lambda.eq(Objects.nonNull(stockDeliveryDTO.getApprovalStatus()), StockDeliveryEntity::getApprovalStatus, stockDeliveryDTO.getApprovalStatus());
        lambda.like(StringUtils.isNotBlank(stockDeliveryDTO.getOutputOrder()), StockDeliveryEntity::getOutputOrder, stockDeliveryDTO.getOutputOrder());
        lambda.like(StringUtils.isNotBlank(stockDeliveryDTO.getSendNumber()), StockDeliveryEntity::getSendNumber, stockDeliveryDTO.getSendNumber());
        lambda.like(StringUtils.isNotBlank(stockDeliveryDTO.getApprover()), StockDeliveryEntity::getApprover, stockDeliveryDTO.getApprover());
        lambda.like(StringUtils.isNotBlank(stockDeliveryDTO.getCustomerName()), StockDeliveryEntity::getCustomerName, stockDeliveryDTO.getCustomerName());
        lambda.like(StringUtils.isNotBlank(stockDeliveryDTO.getCustomerAddress()), StockDeliveryEntity::getCustomerAddress, stockDeliveryDTO.getCustomerAddress());
        lambda.like(StringUtils.isNotBlank(stockDeliveryDTO.getCustomerPhone()), StockDeliveryEntity::getCustomerPhone, stockDeliveryDTO.getCustomerPhone());
        if (StringUtils.isNotBlank(stockDeliveryDTO.getStates())) {
            lambda.in(StockDeliveryEntity::getState, Arrays.stream(stockDeliveryDTO.getStates().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList()));
        }
        if (StringUtils.isNotBlank(stockDeliveryDTO.getStartTime()) && StringUtils.isNotBlank(stockDeliveryDTO.getEndTime())) {
            lambda.between(StockDeliveryEntity::getActualTime, stockDeliveryDTO.getStartTime(), stockDeliveryDTO.getEndTime());
        }
        if (StringUtils.isNotBlank(stockDeliveryDTO.getPlanStartTime()) && StringUtils.isNotBlank(stockDeliveryDTO.getPlanEndTime())) {
            lambda.between(StockDeliveryEntity::getPlanTime, stockDeliveryDTO.getPlanStartTime(), stockDeliveryDTO.getPlanEndTime());
        }
        if (StringUtils.isNotBlank(stockDeliveryDTO.getCreateStartTime()) && StringUtils.isNotBlank(stockDeliveryDTO.getCreateEndTime())) {
            lambda.between(StockDeliveryEntity::getCreateTime, stockDeliveryDTO.getCreateStartTime(), stockDeliveryDTO.getCreateEndTime());
        }
        //lambda.orderByDesc(StockDeliveryEntity::getCreateTime);
        //通过物料查询出货申请（模糊查询）
        Page<StockDeliveryEntity> page = getStockDeliveryByMaterial(lambda, stockDeliveryDTO, current, size);
        showStateAndName(page.getRecords());
        return page;
    }

    @Override
    public Page<StockDeliveryEntity> getSimpleList(StockDeliveryDTO selectDto) {
        QueryWrapper<StockDeliveryEntity> inventoryDetailWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<StockDeliveryEntity> lambda = inventoryDetailWrapper.lambda();
        lambda
                .eq(StringUtils.isNoneBlank(selectDto.getOutputOrder()), StockDeliveryEntity::getOutputOrder, selectDto.getOutputOrder())
                .eq(StringUtils.isNoneBlank(selectDto.getSendNumber()), StockDeliveryEntity::getSendNumber, selectDto.getSendNumber())
                .eq(StringUtils.isNotBlank(selectDto.getSaleOrderCode()), StockDeliveryEntity::getSaleOrderCode, selectDto.getSaleOrderCode())
                .eq(!ObjectUtils.isEmpty(selectDto.getState()), StockDeliveryEntity::getState, selectDto.getState());
        if (StringUtils.isNotBlank(selectDto.getStartTime()) && StringUtils.isNotBlank(selectDto.getEndTime())) {
            lambda.between(StockDeliveryEntity::getActualTime, selectDto.getStartTime(), selectDto.getEndTime());
        }
        if (StringUtils.isNotBlank(selectDto.getStates())) {
            lambda.in(StockDeliveryEntity::getState, Arrays.stream(selectDto.getStates().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList()));
        }
        return this.page(selectDto.sortPage(), lambda);
    }

    private Page<StockDeliveryEntity> getStockDeliveryByMaterial(LambdaQueryWrapper<StockDeliveryEntity> lambda, StockDeliveryDTO stockDeliveryDTO, Integer current, Integer size) {
        List<StockDeliveryEntity> list = this.list(lambda);
        if (CollectionUtils.isEmpty(list)) {
            return new Page<>();
        }
        List<Integer> deliveryIds = list.stream().map(StockDeliveryEntity::getDeliveryId).collect(Collectors.toList());
        LambdaQueryWrapper<StockDeliveryMaterialEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(StockDeliveryMaterialEntity::getDeliveryId, deliveryIds);
        wrapper.eq(StringUtils.isNotBlank(stockDeliveryDTO.getBusinessUnitCode()), StockDeliveryMaterialEntity::getBusinessUnitCode, stockDeliveryDTO.getBusinessUnitCode());
        wrapper.in(!CollectionUtils.isEmpty(stockDeliveryDTO.getBusinessUnitCodeList()), StockDeliveryMaterialEntity::getBusinessUnitCode, stockDeliveryDTO.getBusinessUnitCodeList());
        wrapper.like(StringUtils.isNotBlank(stockDeliveryDTO.getBusinessUnitName()), StockDeliveryMaterialEntity::getBusinessUnitName, stockDeliveryDTO.getBusinessUnitName());
        if (!FieldUtil.objectIsNull(stockDeliveryDTO.getMaterialFields())) {
            List<String> materialCodes = materialService.materialCodesByMaterialFields(stockDeliveryDTO.getMaterialFields());
            if (CollectionUtils.isEmpty(materialCodes)) {
                Page<StockDeliveryEntity> page = current == null || size == null ? new Page<>() : new Page<>(current, size);
                page.setRecords(new ArrayList<>());
                return page;
            }
            wrapper.in(StockDeliveryMaterialEntity::getMaterielCode, materialCodes);
        }
        wrapper.orderByDesc(StockDeliveryMaterialEntity::getId);
        Page<StockDeliveryMaterialEntity> page = deliveryMaterialService.page(new Page<>(current, size), wrapper);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        Map<Integer, StockDeliveryEntity> stockDeliveryEntityMap = list.stream().collect(Collectors.toMap(StockDeliveryEntity::getDeliveryId, o -> o));
        List<StockDeliveryEntity> collect = new ArrayList<>();
        for (StockDeliveryMaterialEntity entity : page.getRecords()) {
            StockDeliveryEntity stockDeliveryEntity = stockDeliveryEntityMap.get(entity.getDeliveryId());
            stockDeliveryEntity.setAmount(entity.getAmount());
            stockDeliveryEntity.setMaterialFields(materialService.getMaterialEntityByCode(entity.getMaterielCode()));
            stockDeliveryEntity.setBusinessUnitCode(entity.getBusinessUnitCode());
            stockDeliveryEntity.setBusinessUnitName(entity.getBusinessUnitName());
            collect.add(stockDeliveryEntity);
        }
        MyPage<StockDeliveryEntity> myPage = new MyPage<>(current, size);
        myPage.setRecords(collect).setTotal(page.getTotal());
        StockDeliveryMaterialPageDTO dto = getSumForMaterials();
        myPage.setDto(dto);
        return myPage;
    }

    private StockDeliveryMaterialPageDTO getSumForMaterials() {
        QueryWrapper<StockDeliveryMaterialEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("IFNULL(sum(amount),0) AS amount");
        StockDeliveryMaterialEntity entity = deliveryMaterialService.getOne(queryWrapper);
        StockDeliveryMaterialPageDTO build = StockDeliveryMaterialPageDTO.builder().build();
        if (entity == null) {
            return build;
        }
        //物料数量
        build.setAmount(entity.getAmount());
        return build;
    }

    //给前端展示状态名称、创建人真实名字、审核人名字、批准人名字
    private void showStateAndName(List<StockDeliveryEntity> list) {
        List<SysUserEntity> sysUserEntities = userService.selectList();
        Map<String, String> nickNames = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        Map<String, String> signatureUrlMap = userService.getSignatureUrlMap(null);
        list.forEach(entity -> {
            // 展示状态名
            entity.setStateName(StockDeliveryStateEnum.getNameByCode(entity.getState()));
            entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
            // 展示人名
            entity.setApproverName(nickNames.get(entity.getApprover()) == null ? entity.getApprover() : nickNames.get(entity.getApprover()));
            entity.setActualApproverName(nickNames.get(entity.getActualApprover()) == null ? entity.getActualApprover() : nickNames.get(entity.getActualApprover()));
            entity.setActualApproverSignatureUrl(signatureUrlMap.get(entity.getActualApprover()));
            entity.setCreateName(nickNames.get(entity.getCreateBy()) == null ? entity.getCreateBy() : nickNames.get(entity.getCreateBy()));
            entity.setSenderName(nickNames.get(entity.getSender()));
        });
    }

    /**
     * 创建发货单
     *
     * @param entity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createSendOrder(StockDeliveryEntity entity) {
        // 防止并发操作，导致生成重复的订单号
        String key = NumberRedisKeyPrefix.STOCK_DELIVERY + entity.getSendNumber();
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(key, new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            throw new ResponseException("该单据号并发占用，稍后再试");
        }
        try {
            if (Objects.nonNull(entity.getNumberRuleId())) {
                // 有numberRuleId时，使用编码规则生成编号
                RuleSeqDTO.RuleSeqDTOBuilder ruleSeqBuilder = RuleSeqDTO.builder().id(entity.getNumberRuleId());

                // 如果传入了编号，将其作为人工输入信息
                if (StringUtils.isNotBlank(entity.getSendNumber())) {
                    Map<String, String> numberMap = new HashMap<>();
                    numberMap.put(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), entity.getSendNumber());
                    ruleSeqBuilder.numberMap(numberMap);
                }

                // 使用工具类创建重复检查函数并生成唯一编码
                String uniqueCode = CodeDuplicateCheckUtil.generateUniqueCode(ruleSeqBuilder.build(), this, StockDeliveryEntity::getSendNumber);
                entity.setSendNumber(uniqueCode);
            } else {
                // 没有numberRuleId的情况
                if (StringUtils.isBlank(entity.getSendNumber())) {
                    // 传入的编号为空且没有numberRuleId，抛出异常
                    throw new ResponseException(RespCodeEnum.NEED_NUMBER_RULE);
                } else {
                    // 传入的编号有值但没有numberRuleId，直接使用传入的编号作为最终值
                    notRepeat(entity.getSendNumber());
                }
            }

            //保存出货单
            entity.setState(StockDeliveryStateEnum.CREATED.getCode());
            // 如果需要审批，则缺省为待审核状态
            if (Boolean.TRUE.equals(approveConfigService.getConfigByCode(ApproveModuleEnum.DELIVERY.getCode()))) {
                entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
            }
            String saleOrderNumber = getRelateSaleOrderNumber(entity);
            entity.setSaleOrderCode(saleOrderNumber);
            this.save(entity);
            saveNewFile(entity, true);
            //调用新增出货单的方法时推送消息
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.STOCK_DELIVERY_ADD_MESSAGE);
            // 注册任务中心
            pushToTask(true, entity);
            Integer deliveryId = entity.getDeliveryId();
            //保存物料明细
            List<StockDeliveryMaterialEntity> materialEntities = entity.getMaterialEntities();
            materialEntities.forEach(materielEntity -> materielEntity.setDeliveryId(deliveryId));
            deliveryMaterialService.saveBatch(materialEntities);
            //计算出货数量appliedQuantity并更新订单物料表
            messagePushToKafkaService.pushNewMessage(saleOrderNumber, Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.BACK_SHIPMENT_QUANTITY);
        } catch (Exception e) {
            log.error("新增销售发货单失败", e);
        } finally {
            redisTemplate.delete(key);
        }
    }

    /**
     * 判断编号是否重复
     */
    protected void notRepeat(String code) {
        //查询编号是否存在
        LambdaQueryWrapper<StockDeliveryEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StockDeliveryEntity::getSendNumber, code);
        if (this.count(queryWrapper) > 0) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_CODE_DUPLICATE.getMsgDes());
        }
    }

    private void pushToTask(boolean register, StockDeliveryEntity o) {
        MaterialListStateEnum stateEnum = MaterialListStateEnum.getByCode(o.getState());
        TaskUpsertDTO task = TaskUpsertDTO.builder()
                .orderCategory(OrderCategoryEnum.STOCK_DELIVERY.getCode())
                .orderNumber(o.getSendNumber())
                .upstreamOrderCategory(OrderCategoryEnum.SALES_ISSUE_DOC.getCode())
                .upstreamOrderNumber(o.getOutputOrder())
                .taskProgress(null)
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
                                .materialCode(e.getMaterielCode())
                                .materialLineId(e.getId().longValue())
                                .build()
                        )
                        .collect(Collectors.toList())
                )
                .build();
        if(stateEnum != null) {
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
        if(register) {
            taskRegister.upsertTask(task);
        }else {
            taskRegister.deleteTask(JacksonUtil.convertObject(task, TaskDeleteDTO.class));
        }
    }

    /**
     * 新增生效出货单
     *
     * @param entity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createReleasedSendOrder(StockDeliveryEntity entity) {
        if (Boolean.TRUE.equals(approveConfigService.getConfigByCode(ApproveModuleEnum.DELIVERY.getCode()))) {
            throw new ResponseException(RespCodeEnum.ORDER_NEED_TO_APPROVE);
        }
        stockDeliveryService.createSendOrder(entity);
        entity.setState(StockDeliveryStateEnum.RELEASED.getCode());
        stockDeliveryService.checkStateBeforeUpdate(entity);
    }

    @Override
    public void checkStateBeforeUpdate(StockDeliveryEntity entity) {
        StockDeliveryEntity preEntity = this.getById(entity.getDeliveryId());
        if (preEntity == null) {
            throw new ResponseException(RespCodeEnum.STOCK_DELIVERY_NOT_FOUND);
        }
        //上传附件
        saveNewFile(entity, false);
        Integer preState = preEntity.getState();
        Integer newState = entity.getState();
        if (!preState.equals(newState)) {
            // 如果状态发生变更，需要发布状态变更消息
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_STATE_TOPIC, KafkaMessageTypeEnum.STOCK_DELIVERY_STATUS_CHANGE_MESSAGE);
        }
        //关闭、取消状态
        if (preState == StockDeliveryStateEnum.CLOSED.getCode()
                || preState == StockDeliveryStateEnum.CANCELED.getCode()) {
            if (!StringUtils.equals(entity.getRemark(), preEntity.getRemark())) {
                preEntity.setRemark(entity.getRemark());
            } else {
                throw new ResponseException(RespCodeEnum.STOCK_END_OF_PROCESS);
            }
        }
        //创建状态
        if (preState == StockDeliveryStateEnum.CREATED.getCode()) {
            if (Boolean.TRUE.equals(approveConfigService.getConfigByCode(ApproveModuleEnum.DELIVERY.getCode()))) {
                //如果是驳回状态,修改数据后变更为待审核状态。此处只要是创建状态,状态改为待审批可覆盖这个需求
                if (newState == StockDeliveryStateEnum.CREATED.getCode()) {
                    entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
                }
                if (newState == StockDeliveryStateEnum.RELEASED.getCode()) {
                    throw new ResponseException(RespCodeEnum.STOCK_STATE_UPDATE_WRONGFUL);
                }
            }
            if (newState == StockDeliveryStateEnum.CREATED.getCode()
                    || newState == StockDeliveryStateEnum.RELEASED.getCode()
                    || newState == StockDeliveryStateEnum.CANCELED.getCode()) {
                updateDelivery(entity);
                //调用更新出货单的方法时推送消息
                messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.STOCK_DELIVERY_UPDATE_MESSAGE);
                // 注册任务中心
                pushToTask(true, entity);
                //计算出货数量appliedQuantity并更新订单物料表
                String saleOrderNumber = getRelateSaleOrderNumber(entity);
                messagePushToKafkaService.pushNewMessage(saleOrderNumber, Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.BACK_SHIPMENT_QUANTITY);
                return;
            }
            throw new ResponseException(RespCodeEnum.STOCK_STATE_UPDATE_WRONGFUL);
        }
        //生效状态
        if (preState == StockDeliveryStateEnum.RELEASED.getCode()) {
            // 前一状态是创建，新状态是完成并且发货为成品
            if (newState == StockDeliveryStateEnum.FINISHED.getCode()) {
                // 查询仓库类型
                WarehouseEntity houseByOrderNumber = getStockWareHouseByOrderNumber(entity);
                if (WarehouseTypeEnum.FINISHED_PRODUCT_WAREHOUSE.getCode().equals(houseByOrderNumber.getWarehouseType())) {
                    StockMaterialSendRecordDTO stockMaterialSendRecordDTO = StockMaterialSendRecordDTO.builder()
                            .materialEntities(entity.getMaterialEntities())
                            .createTime(new Date())
                            .status(newState)
                            .warehouseName(houseByOrderNumber.getWarehouseName())
                            .warehouseType(houseByOrderNumber.getWarehouseType())
                            .build();
                    messagePushToKafkaService.pushNewMessage(stockMaterialSendRecordDTO, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.STOCK_INVENTORY_SEND_CHANGE_TO_DOC_MESSAGE);
                }
            }

            if (newState == StockDeliveryStateEnum.RELEASED.getCode()
                    || newState == StockDeliveryStateEnum.FINISHED.getCode()
                    || newState == StockDeliveryStateEnum.CANCELED.getCode()) {
                preEntity.setState(newState);
                preEntity.setRemark(entity.getRemark());
                this.updateById(preEntity);
                //调用更新出货单的方法时推送消息
                messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.STOCK_DELIVERY_UPDATE_MESSAGE);
                // 注册任务中心
                pushToTask(true, entity);
                //计算出货数量appliedQuantity并更新订单物料表
                String saleOrderNumber = getRelateSaleOrderNumber(entity);
                messagePushToKafkaService.pushNewMessage(saleOrderNumber, Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.BACK_SHIPMENT_QUANTITY);
                return;
            }
            throw new ResponseException(RespCodeEnum.STOCK_STATE_UPDATE_WRONGFUL);
        }
        //完成状态
        if (preState == StockDeliveryStateEnum.FINISHED.getCode()) {
            if (newState == StockDeliveryStateEnum.FINISHED.getCode()
                    || newState == StockDeliveryStateEnum.CLOSED.getCode()) {
                preEntity.setState(newState);
                preEntity.setRemark(entity.getRemark());
                this.updateById(preEntity);
                //调用更新出货单的方法时推送消息
                messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.STOCK_DELIVERY_UPDATE_MESSAGE);
                // 注册任务中心
                pushToTask(true, entity);
                //计算出货数量appliedQuantity并更新订单物料表
                String saleOrderNumber = getRelateSaleOrderNumber(entity);
                messagePushToKafkaService.pushNewMessage(saleOrderNumber, Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.BACK_SHIPMENT_QUANTITY);
                //发布发货单完成事件
                applicationContext.publishEvent(new StockDeliveryStateEvent(this, preEntity));
                // 发货单完成——发送消息到kakfa
                return;
            }
            throw new ResponseException(RespCodeEnum.STOCK_STATE_UPDATE_WRONGFUL);
        }

    }

    private void saveNewFile(StockDeliveryEntity entity, boolean isAdd) {
        if (!isAdd) {
            appendixService.removeByRelateId(String.valueOf(entity.getDeliveryId()), AppendixTypeEnum.DELIVERY.getCode());
        }
        if (CollectionUtils.isEmpty(entity.getAppendixEntities())) {
            return;
        }
        entity.getAppendixEntities().forEach(appendixEntity -> {
            appendixEntity.setIsUsed(true);
            appendixEntity.setCreateUser(entity.getCreateBy());
            appendixEntity.setCreateTime(new Date());
            appendixEntity.setRelateId(String.valueOf(entity.getDeliveryId()));
            appendixEntity.setRelateName(entity.getSendNumber());
            appendixEntity.setType(AppendixTypeEnum.DELIVERY.getCode());
            // 附件上传标记地址
            uploadService.markUploadFile(appendixEntity.getFilePath(), appendixEntity);
        });
        // 将文件改为引用
        appendixService.saveOrUpdateBatch(entity.getAppendixEntities());
    }

    /**
     * 获取关联的销售订单编号
     */
    private String getRelateSaleOrderNumber(StockDeliveryEntity entity) {
        //通过发货单关联的出库单号，查询出库单
        WmsStockSale wmsStockSale = JacksonUtil.getResponseObject(stockSaleInterface.getSimpleDetails(StockSaleNumberReq.builder()
                .orderNo(entity.getOutputOrder())
                .type(InputOrOutputRelateTypeEnum.SALES_ISSUE_DOC_SALES_ORDER.getTypeCode()).build()), WmsStockSale.class);
        ;
        if (Objects.isNull(wmsStockSale)) {
            return null;
        }
        if (InputOrOutputRelateTypeEnum.SALES_ISSUE_DOC_SALES_ORDER.getRelateOrderType().equals(wmsStockSale.getRefType())) {
            return wmsStockSale.getRefOrderNo();
        }
        if (InputOrOutputRelateTypeEnum.SALES_ISSUE_DOC_DELIVERY_REQUISITION.getRelateOrderType().equals(wmsStockSale.getRefType())) {
            // 通过出货申请单查询关联的销售订单
            DeliveryApplicationEntity deliveryApplication = deliveryApplicationService.lambdaQuery()
                    .eq(DeliveryApplicationEntity::getApplicationNum, wmsStockSale.getRefOrderNo())
                    .one();
            return Objects.isNull(deliveryApplication) ? null : deliveryApplication.getSaleOrderNumber();
        }
        return null;
    }

    private void updateDelivery(StockDeliveryEntity entity) {
        Integer deliveryId = entity.getDeliveryId();
        //1、删除关联物料信息
        QueryWrapper<StockDeliveryMaterialEntity> transferMaterielWrapper = new QueryWrapper<>();
        transferMaterielWrapper.lambda().eq(StockDeliveryMaterialEntity::getDeliveryId, deliveryId);
        deliveryMaterialService.remove(transferMaterielWrapper);
        this.updateById(entity);
        List<StockDeliveryMaterialEntity> materialEntities = entity.getMaterialEntities();
        materialEntities.forEach(materielEntity -> {
            materielEntity.setDeliveryId(deliveryId);
            materielEntity.setId(null);
        });
        deliveryMaterialService.saveBatch(materialEntities);
    }

    @Override
    public StockDeliveryEntity getSendOrderDetail(Integer deliveryId) {
        StockDeliveryEntity entity = this.getById(deliveryId);
        QueryWrapper<StockDeliveryMaterialEntity> transferMaterielWrapper = new QueryWrapper<>();
        transferMaterielWrapper.lambda().eq(StockDeliveryMaterialEntity::getDeliveryId, deliveryId);
        List<StockDeliveryMaterialEntity> materielEntities = deliveryMaterialService.list(transferMaterielWrapper);
        materielEntities.forEach(stockDeliveryMaterialEntity -> stockDeliveryMaterialEntity.setMaterialFields(materialService.getMaterialEntityByCode(stockDeliveryMaterialEntity.getMaterielCode())));
        entity.setMaterialEntities(materielEntities);
        List<AppendixEntity> appendixWorkOrderEntities = appendixService.getFilesById(AppendixTypeEnum.DELIVERY.getCode(), String.valueOf(deliveryId), null);
        entity.setAppendixEntities(appendixWorkOrderEntities);
        // 通过出库单号获取销售订单
        String relateSaleOrderNumber = getRelateSaleOrderNumber(entity);

        Map<String, Double> priceMap = new HashMap<>(16);
        if (StringUtils.isNotBlank(relateSaleOrderNumber)) {
            SaleOrderEntity saleOrderEntity = JacksonUtil.getResponseObject(openApiInterface.getSaleOrderDetailBySaleOrderByNumber(SaleOrderDetailDTO.builder().saleOrderNumber(relateSaleOrderNumber).build()), SaleOrderEntity.class);
            entity.setSaleOrder(saleOrderEntity);
            //处理发货单单价及总额(发货单打印会用到)
            if (Objects.nonNull(saleOrderEntity) && !CollectionUtils.isEmpty(saleOrderEntity.getSaleOrderMaterials())) {
                priceMap = saleOrderEntity.getSaleOrderMaterials().stream().filter(dto -> dto.getPrice() != null)
                        .collect(Collectors.toMap(SaleOrderMaterialEntity::getMaterialCode, SaleOrderMaterialEntity::getPrice, (oldValue, newValue) -> newValue));
            }
        }
        for (StockDeliveryMaterialEntity materielEntity : materielEntities) {
            String materielCode = materielEntity.getMaterielCode();
            if (priceMap.containsKey(materielCode)) {
                Double price = priceMap.get(materielCode);
                Double amount = materielEntity.getAmount();
                materielEntity.setPrice(price);
                materielEntity.setTotalPrice(amount * price);
            }
        }
        ArrayList<StockDeliveryEntity> list = new ArrayList<>();
        list.add(entity);
        showStateAndName(list);
        return entity;
    }

    @Override
    public StockDeliveryEntity deleteSendOrder(Integer deliveryId) {
        StockDeliveryEntity entity = this.getById(deliveryId);
        if (entity.getState() != StockDeliveryStateEnum.CREATED.getCode()) {
            throw new ResponseException(RespCodeEnum.STOCK_ORDER_NOT_FOUND);
        }
        //1、删除关联物料信息
        QueryWrapper<StockDeliveryMaterialEntity> transferMaterielWrapper = new QueryWrapper<>();
        transferMaterielWrapper.lambda().eq(StockDeliveryMaterialEntity::getDeliveryId, deliveryId);
        deliveryMaterialService.remove(transferMaterielWrapper);
        //        计算出货数量appliedQuantity并更新订单物料表
        String saleOrderNumber = getRelateSaleOrderNumber(entity);
        messagePushToKafkaService.pushNewMessage(saleOrderNumber, Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.BACK_SHIPMENT_QUANTITY);
        this.removeById(deliveryId);
        //调用更新出货单的方法时推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.STOCK_DELIVERY_DELETE_MESSAGE);
        // 注册任务中心
        pushToTask(false, entity);
        return entity;
    }

    @Override
    public void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username) {
        if (id == null) {
            return;
        }
        LambdaQueryWrapper<StockDeliveryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(StockDeliveryEntity::getDeliveryId, StockDeliveryEntity::getState, StockDeliveryEntity::getApprovalStatus)
                .eq(StockDeliveryEntity::getDeliveryId, id);
        StockDeliveryEntity entity = this.getOne(wrapper);
        if (entity == null || entity.getState() == null) {
            return;
        }
        Integer preApprovalStatus = entity.getApprovalStatus();
        if (preApprovalStatus == null) {
            preApprovalStatus = entity.getState().equals(StockDeliveryStateEnum.CREATED.getCode()) ?
                    ApprovalStatusEnum.TO_BE_APPROVAL.getCode() : ApprovalStatusEnum.REJECTED.getCode();
        }
        boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();

        boolean toReject = approvalStatus == ApprovalStatusEnum.REJECTED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
        if (toApproved || toReject) {
            LambdaUpdateWrapper<StockDeliveryEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(StockDeliveryEntity::getDeliveryId, id)
                    .set(StockDeliveryEntity::getApprovalStatus, approvalStatus)
                    .set(StockDeliveryEntity::getApprovalSuggestion, approvalSuggestion)
                    .set(StockDeliveryEntity::getActualApprover, username)
                    .set(StockDeliveryEntity::getApprovalTime, new Date());
            if (toApproved) {
                uw.set(StockDeliveryEntity::getState, StockDeliveryStateEnum.RELEASED.getCode());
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
        List<StockDeliveryEntity> entities = this.listByIds(ids);
//        List<String> approvers = entities.stream().map(StockDeliveryEntity::getApprover).distinct().collect(Collectors.toList());
//        approvers.remove(dto.getActualApprover());
//        if (!CollectionUtils.isEmpty(approvers)) {
//            throw new ResponseException(RespCodeEnum.CURRENT_USER_CAN_ONLY_APPROVED_HIS_OWN);
//        }
        List<StockDeliveryEntity> list = entities.stream().filter(o -> StockDeliveryStateEnum.CREATED.getCode() == o.getState())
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
        for (StockDeliveryEntity entity : list) {
            Integer preApprovalStatus = entity.getApprovalStatus();
            entity.setApprovalStatus(approvalStatus);
            entity.setApprovalSuggestion(dto.getApprovalSuggestion());
            entity.setActualApprover(dto.getActualApprover());
            entity.setApprovalTime(date);

            boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                    && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
            if (toApproved) {
                entity.setState(StockDeliveryStateEnum.RELEASED.getCode());
            }
        }
        stockDeliveryService.updateBatchById(list);
    }

    @Override
    public Boolean batchUpdateState(BatchChangeStateDTO batchApprovalDTO, String username) {
        List<StockDeliveryEntity> list = this.lambdaQuery().in(StockDeliveryEntity::getDeliveryId, batchApprovalDTO.getIds()).list();
        // 改状态时，要求状态都是一样的才能改
        long stateCount = list.stream().map(StockDeliveryEntity::getState).distinct().count();
        if (stateCount > 1) {
            throw new ResponseException(RespCodeEnum.MUST_BE_IN_THE_SAME_STATE_TO_MODIFY);
        }
        //开启审批后不可直接将创建状态改为生效
        Boolean responseObject = approveConfigService.getConfigByCode(ApproveModuleEnum.DELIVERY.getCode());
        Integer integer = list.stream().map(StockDeliveryEntity::getState).distinct().collect(Collectors.toList()).get(0);
        if (MaterialStateEnum.CREATE.getCode() == integer && responseObject) {
            throw new ResponseException(RespCodeEnum.APPROVE_IS_USER_UPDATE_STATE_IS_EFFECT);
        }
        if (integer > batchApprovalDTO.getState()) {
            throw new ResponseException(RespCodeEnum.UPDATE_STATE_NOT_CROSS_LEVEL);
        }
        boolean update = this.lambdaUpdate().in(StockDeliveryEntity::getDeliveryId, batchApprovalDTO.getIds())
                .set(StockDeliveryEntity::getState, batchApprovalDTO.getState())
                .set(StockDeliveryEntity::getUpdateTime, new Date())
                .set(StockDeliveryEntity::getUpdateBy, username)
                .update();
        return update;
    }


    /**
     * 根据出入库单号进行查询仓库类型
     *
     * @param entity
     * @return
     */
    private WarehouseEntity getStockWareHouseByOrderNumber(StockDeliveryEntity entity) {
        WmsStockSale wmsStockSale = JacksonUtil.getResponseObject(stockSaleInterface.getSimpleDetails(StockSaleNumberReq.builder()
                .orderNo(entity.getOutputOrder())
                .type(InputOrOutputRelateTypeEnum.SALES_ISSUE_DOC_SALES_ORDER.getTypeCode()).build()), WmsStockSale.class);

        if (wmsStockSale == null) {
            throw new ResponseException(RespCodeEnum.STOCK_DELIVERY_NOT_FOUND);
        }
        WarehouseEntity warehouseEntity = JacksonUtil.getResponseObject(warehouseInterface.getOne(wmsStockSale.getWarehouseCode()), WarehouseEntity.class);
        return warehouseEntity;
    }

}
