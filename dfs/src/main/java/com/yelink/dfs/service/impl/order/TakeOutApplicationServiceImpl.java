package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.CodeFactory;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.order.TakeOutApplicationStateEnum;
import com.yelink.dfs.entity.order.TakeOutApplicationEntity;
import com.yelink.dfs.entity.order.TakeOutApplicationMaterialEntity;
import com.yelink.dfs.entity.order.TakeOutApplicationStockEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.TakeOutApplicationSelectDTO;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.order.TakeOutApplicationMapper;
import com.yelink.dfs.pushdown.writeback.WriteBackWorkOrder2TakeOutApplication;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.order.TakeOutApplicationMaterialService;
import com.yelink.dfs.service.order.TakeOutApplicationService;
import com.yelink.dfs.service.order.TakeOutApplicationStockService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.BillMaterialVo;
import com.yelink.dfscommon.dto.BillVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-04-07 16:20
 */
@Service
public class TakeOutApplicationServiceImpl extends ServiceImpl<TakeOutApplicationMapper, TakeOutApplicationEntity> implements TakeOutApplicationService {

    @Resource
    private CodeFactory codeFactory;
    @Resource
    private WorkPropertise workPropertise;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private BomService bomService;
    @Resource
    private ApproveConfigService approveConfigService;
    @Resource
    private TakeOutApplicationStockService takeOutApplicationStockService;
    @Resource
    private TakeOutApplicationMaterialService takeOutApplicationMaterialService;
    @Resource
    private WriteBackWorkOrder2TakeOutApplication writeBackWorkOrder2TakeOutApplication;
    @Resource
    private TakeOutApplicationServiceImpl takeOutApplicationService;


    @Override
    public Page<TakeOutApplicationEntity> getTakeOutApplicationList(TakeOutApplicationSelectDTO selectDTO) {
        Integer current = selectDTO.getCurrent();
        Integer size = selectDTO.getSize();
        LambdaQueryWrapper<TakeOutApplicationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(selectDTO.getApplicationNum()), TakeOutApplicationEntity::getApplicationNum, selectDTO.getApplicationNum());
        wrapper.like(StringUtils.isNotBlank(selectDTO.getWorkOrderNumber()), TakeOutApplicationEntity::getWorkOrderNumber, selectDTO.getWorkOrderNumber());
        wrapper.like(StringUtils.isNotBlank(selectDTO.getWorkOrderName()), TakeOutApplicationEntity::getWorkOrderName, selectDTO.getWorkOrderName());
        wrapper.eq(StringUtils.isNotBlank(selectDTO.getApprover()), TakeOutApplicationEntity::getApprover, selectDTO.getApprover());
        wrapper.eq(selectDTO.getState() != null, TakeOutApplicationEntity::getState, selectDTO.getState());
        wrapper.between(StringUtils.isNoneEmpty(selectDTO.getCreateStartTime(), selectDTO.getCreateEndTime()), TakeOutApplicationEntity::getCreateTime, selectDTO.getCreateStartTime(), selectDTO.getCreateEndTime());
        wrapper.between(StringUtils.isNoneEmpty(selectDTO.getPlanPickStartTime(), selectDTO.getPlanPickEndTime()), TakeOutApplicationEntity::getPlanPickingTime, selectDTO.getPlanPickStartTime(), selectDTO.getPlanPickEndTime());
        wrapper.between(StringUtils.isNoneEmpty(selectDTO.getActualPickStartTime(), selectDTO.getActualPickEndTime()), TakeOutApplicationEntity::getActualPickingTime, selectDTO.getActualPickStartTime(), selectDTO.getActualPickEndTime());
        if (StringUtils.isNotBlank(selectDTO.getStates())) {
            wrapper.in(TakeOutApplicationEntity::getState, Arrays.asList(selectDTO.getStates().split(Constant.SEP)));
        }
        if (StringUtils.isNotBlank(selectDTO.getApprovalStatus())) {
            wrapper.in(TakeOutApplicationEntity::getApprovalStatus, Arrays.asList(selectDTO.getApprovalStatus().split(Constant.SEP)));
        }
        wrapper.orderByDesc(TakeOutApplicationEntity::getCreateTime)
                .orderByDesc(TakeOutApplicationEntity::getId);
        Page<TakeOutApplicationEntity> page = new Page<>();
        if (current == null || size == null) {
            List<TakeOutApplicationEntity> list = list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = page(new Page<>(current, size), wrapper);
        }
        List<TakeOutApplicationEntity> records = page.getRecords();
        setNameAndList(records);
        return page;
    }

    private void setNameAndList(List<TakeOutApplicationEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<SysUserEntity> sysUserEntities = sysUserService.selectList();
        // 查询关联的物料
        List<Integer> takeOutIds = list.stream().map(TakeOutApplicationEntity::getId).collect(Collectors.toList());
        List<TakeOutApplicationMaterialEntity> materialList = takeOutApplicationMaterialService.lambdaQuery().in(TakeOutApplicationMaterialEntity::getTakeOutApplicationId, takeOutIds).list();
        Map<String, List<TakeOutApplicationMaterialEntity>> materialCollect = materialList.stream().collect(Collectors.groupingBy(TakeOutApplicationMaterialEntity::getTakeOutApplicationNum));

        Map<String, String> nickNames = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        Map<String, String> signatureUrlMap = sysUserService.getSignatureUrlMap(null);
        list.forEach(entity -> {
            entity.setTakeOutApplicationMaterials(materialCollect.get(entity.getApplicationNum()));
            // 展示审核状态名称
            entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
            entity.setStateName(TakeOutApplicationStateEnum.getNameByCode(entity.getState()));
            entity.setApproverName(nickNames.get(entity.getApprover()));
            entity.setActualApproverName(nickNames.get(entity.getActualApprover()));
            entity.setActualApproverSignatureUrl(signatureUrlMap.get(entity.getActualApprover()));
        });

    }

    @Override
    public TakeOutApplicationEntity getTakeOutApplication(Integer id) {
        TakeOutApplicationEntity entity = this.getById(id);
        //查出存储的关联物料
        QueryWrapper<TakeOutApplicationMaterialEntity> mqw = new QueryWrapper<>();
        mqw.lambda().eq(TakeOutApplicationMaterialEntity::getTakeOutApplicationId, id);
        List<TakeOutApplicationMaterialEntity> materialList = takeOutApplicationMaterialService.list(mqw);
        Map<String, TakeOutApplicationMaterialEntity> materialCollect = materialList.stream().collect(Collectors.toMap(TakeOutApplicationMaterialEntity::getCode, materialEntity -> materialEntity, (o1, o2) -> o2));

        Integer bomId = entity.getBomId();
        if (bomId != null) {
            BomEntity bomEntity = bomService.selectById(entity.getBomId());
            List<BomRawMaterialEntity> bomRawMaterialEntities = bomEntity.getBomRawMaterialEntities();
            if (!CollectionUtils.isEmpty(bomRawMaterialEntities)) {
                bomRawMaterialEntities.forEach(bomRawMaterial -> {
                    if (materialCollect.containsKey(bomRawMaterial.getCode())) {
                        TakeOutApplicationMaterialEntity takeOutEntity = materialCollect.get(bomRawMaterial.getCode());
                        bomRawMaterial.setReferenceNum(takeOutEntity.getReferenceNum());
                        bomRawMaterial.setPlanNum(takeOutEntity.getPlanNum());
                        bomRawMaterial.setActualNum(takeOutEntity.getActualNum());
                    }
                });
            }
            entity.setBomEntity(bomEntity);
        }
        //查询出关联的领料单号
        QueryWrapper<TakeOutApplicationStockEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(TakeOutApplicationStockEntity::getTakeOutApplicationId, id);
        List<TakeOutApplicationStockEntity> stockList = takeOutApplicationStockService.list(qw);
        entity.setStockList(stockList);
        showStateAndName(entity);
        return entity;
    }

    @Override
    public void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username) {
        if (id == null) {
            return;
        }
        LambdaQueryWrapper<TakeOutApplicationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(TakeOutApplicationEntity::getId, TakeOutApplicationEntity::getState, TakeOutApplicationEntity::getApprovalStatus)
                .eq(TakeOutApplicationEntity::getId, id);
        TakeOutApplicationEntity entity = this.getOne(wrapper);
        if (entity == null || entity.getState() == null) {
            return;
        }
        Integer preApprovalStatus = entity.getApprovalStatus();
        if (preApprovalStatus == null) {
            preApprovalStatus = entity.getState().equals(TakeOutApplicationStateEnum.CREATED.getCode()) ?
                    ApprovalStatusEnum.TO_BE_APPROVAL.getCode() : ApprovalStatusEnum.REJECTED.getCode();
        }
        boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();

        boolean toReject = approvalStatus == ApprovalStatusEnum.REJECTED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
        if (toApproved || toReject) {
            LambdaUpdateWrapper<TakeOutApplicationEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(TakeOutApplicationEntity::getId, id)
                    .set(TakeOutApplicationEntity::getApprovalStatus, approvalStatus)
                    .set(TakeOutApplicationEntity::getApprovalSuggestion, approvalSuggestion)
                    .set(TakeOutApplicationEntity::getActualApprover, username)
                    .set(TakeOutApplicationEntity::getApprovalTime, new Date());
            if (toApproved) {
                uw.set(TakeOutApplicationEntity::getState, TakeOutApplicationStateEnum.RELEASED.getCode());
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
        List<TakeOutApplicationEntity> entities = this.listByIds(ids);
//        List<String> approvers = entities.stream().map(TakeOutApplicationEntity::getApprover).distinct().collect(Collectors.toList());
//        approvers.remove(dto.getActualApprover());
//        if (!CollectionUtils.isEmpty(approvers)) {
//            throw new ResponseException(RespCodeEnum.CURRENT_USER_CAN_ONLY_APPROVED_HIS_OWN);
//        }
        List<TakeOutApplicationEntity> list = entities.stream().filter(o -> TakeOutApplicationStateEnum.CREATED.getCode() == o.getState())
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
        for (TakeOutApplicationEntity entity : list) {
            Integer preApprovalStatus = entity.getApprovalStatus();
            entity.setApprovalStatus(approvalStatus);
            entity.setApprovalSuggestion(dto.getApprovalSuggestion());
            entity.setActualApprover(dto.getActualApprover());
            entity.setApprovalTime(date);

            boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                    && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
            if (toApproved) {
                entity.setState(TakeOutApplicationStateEnum.RELEASED.getCode());
            }
        }
        takeOutApplicationService.updateBatchById(list);
    }

    @Override
    public List<BillVo> judgeBeforeInsert(TakeOutApplicationEntity entity) {
        if (entity.getBomEntity() == null || CollectionUtils.isEmpty(entity.getBomEntity().getBomRawMaterialEntities())) {
            throw new ResponseException(RespCodeEnum.BOM_LIST_IS_NULL);
        }
        Map<String, Double> applicationMaterialMap = new HashMap<>();
        List<BillVo> billVos = new ArrayList<>();
        List<BillMaterialVo> billMaterialVos = new ArrayList<>();
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        // 获取生产工单绑定的BOM物料
        Map<String, BigDecimal> totalMaterialMap = new HashMap<>();
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(entity.getWorkOrderNumber());
        BomEntity latestBomEntity = bomService.selectNewByProductCode(workOrderEntity.getMaterialCode(), workOrderEntity.getSkuId());
        if (Objects.nonNull(latestBomEntity)) {
            List<BomRawMaterialEntity> bomRawMaterialEntities = latestBomEntity.getBomRawMaterialEntities();
            totalMaterialMap = bomRawMaterialEntities.stream()
                    .collect(Collectors.toMap(BomRawMaterialEntity::getCode, BomRawMaterialEntity::getNum, BigDecimal::add));
        }
        // 获取此次绑定的物料信息
        BomEntity bomEntity = entity.getBomEntity();
        Map<String, Double> thisMap = bomEntity.getBomRawMaterialEntities().stream()
                .collect(Collectors.toMap(BomRawMaterialEntity::getCode, BomRawMaterialEntity::getPlanNum, Double::sum));
        // 获取生产工单关联的生产领料单的物料数量之和(不包含取消状态下的单据)
        LambdaQueryWrapper<TakeOutApplicationEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(TakeOutApplicationEntity::getWorkOrderNumber, entity.getWorkOrderNumber());
        List<TakeOutApplicationEntity> applicationEntities = this.list(qw);
        if (!CollectionUtils.isEmpty(applicationEntities)) {
            List<Integer> ids = applicationEntities.stream()
                    .filter(o -> !o.getState().equals(TakeOutApplicationStateEnum.CANCELED.getCode()))
                    .map(TakeOutApplicationEntity::getId).collect(Collectors.toList());
            LambdaQueryWrapper<TakeOutApplicationMaterialEntity> materielWrapper = new LambdaQueryWrapper<>();
            materielWrapper.in(TakeOutApplicationMaterialEntity::getTakeOutApplicationId, ids);
            List<TakeOutApplicationMaterialEntity> materialEntities = takeOutApplicationMaterialService.list(materielWrapper);
            applicationMaterialMap = materialEntities.stream()
                    .filter(o -> thisMap.containsKey(o.getCode()))
                    .collect(Collectors.toMap(TakeOutApplicationMaterialEntity::getCode, TakeOutApplicationMaterialEntity::getPlanNum, (o1, o2) -> {
                        o1 += o2;
                        return o1;
                    }));
        }
        // 循环遍历本次提交的物料数量，如果销售订单关联的生产订单的数量之和(包括当前的生产订单) > 销售订单的计划数量，给前端提示
        for (Map.Entry<String, Double> entry : thisMap.entrySet()) {
            String materialCode = entry.getKey();
            double amount = entry.getValue();
            double saleOrderAmount = totalMaterialMap.get(materialCode) == null ? 0.0 : totalMaterialMap.get(materialCode).doubleValue();
            double beforeAddAmount = applicationMaterialMap.get(materialCode) == null ? 0.0 : applicationMaterialMap.get(materialCode);
            if (beforeAddAmount + amount > saleOrderAmount) {
                double diff = beforeAddAmount + amount - saleOrderAmount;
                billMaterialVos.add(BillMaterialVo.builder()
                        .materialCode(materialCode)
                        .quantity(diff)
                        .build());
            }
        }
        billVos.add(BillVo.builder()
                .billTypeCode(Constant.TAKE_OUT_APPLICATION)
                .relatedBillNumber(entity.getWorkOrderNumber())
                .relatedBillTypeCode(Constant.WORK_ORDER)
                .materialVos(billMaterialVos).build());
        return billVos;
    }

    @Override
    public List<TakeOutApplicationMaterialEntity> listTakeOutApplicationMaterials(String workOrderNumber) {
        List<TakeOutApplicationMaterialEntity> takeOutApplicationMaterials = new ArrayList<>();
        // 领料申请数量生成工单 关联的生产领料单（除创建和取消状态）
        List<TakeOutApplicationEntity> takeOutApplications = this.lambdaQuery()
                .eq(TakeOutApplicationEntity::getWorkOrderNumber, workOrderNumber)
                .in(TakeOutApplicationEntity::getState, TakeOutApplicationStateEnum.RELEASED.getCode(), TakeOutApplicationStateEnum.FINISHED.getCode(), TakeOutApplicationStateEnum.CLOSED.getCode())
                .list();
        if (!CollectionUtils.isEmpty(takeOutApplications)) {
            List<Integer> takeOutApplicationIds = takeOutApplications.stream().map(TakeOutApplicationEntity::getId).collect(Collectors.toList());
            // 查询生产领料单关联的物料
            takeOutApplicationMaterials = takeOutApplicationMaterialService.lambdaQuery()
                    .in(TakeOutApplicationMaterialEntity::getTakeOutApplicationId, takeOutApplicationIds)
                    .list();
        }
        return takeOutApplicationMaterials;
    }

    @Override
    public TakeOutApplicationEntity getTakeOutApplicationByNumber(String applicationNum) {
        LambdaQueryWrapper<TakeOutApplicationEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TakeOutApplicationEntity::getApplicationNum, applicationNum);
        return this.getOne(queryWrapper);
    }

    private void showStateAndName(TakeOutApplicationEntity entity) {
        entity.setStateName(TakeOutApplicationStateEnum.getNameByCode(entity.getState()));
        // 展示审核状态名称
        entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
        Set<String> usernames = Stream.of(entity.getCreateBy(), entity.getApprover(), entity.getActualApprover()).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<String, SysUserEntity> usernameEntityMap = sysUserService.getListByUserNames(new ArrayList<>(usernames)).stream().collect(Collectors.toMap(SysUserEntity::getUsername, v -> v));
        Map<String, String> signatureUrlMap = sysUserService.getSignatureUrlMap(new ArrayList<>(usernames));

        if (StringUtils.isNotBlank(entity.getCreateBy())) {
            SysUserEntity select = usernameEntityMap.getOrDefault(entity.getCreateBy(), new SysUserEntity());
            entity.setCreateByName(select.getNickname());
            entity.setCreateByPhone(select.getMobile());
        }
        entity.setApproverName(usernameEntityMap.getOrDefault(entity.getApprover(), new SysUserEntity()).getNickname());
        entity.setActualApproverName(usernameEntityMap.getOrDefault(entity.getActualApprover(), new SysUserEntity()).getNickname());
        entity.setActualApproverSignatureUrl(signatureUrlMap.get(entity.getActualApprover()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TakeOutApplicationEntity createTakeOutApplication(TakeOutApplicationEntity entity) {
        Date date = new Date();
        //生成领料单号
        String orderNumber = StringUtils.isNotBlank(entity.getApplicationNum()) ? entity.getApplicationNum() : codeFactory.getOrderNumber(workPropertise.getTakeOutApplication());
        notRepeat(orderNumber);
        BomEntity bomEntity = entity.getBomEntity();
        entity.setApplicationNum(orderNumber);
        entity.setBomId(bomEntity.getId());
        entity.setBomNum(bomEntity.getBomNum());
        entity.setCreateTime(date);
        entity.setUpdateTime(date);
        // 如果需要审批，则缺省为待审核状态
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.PRODUCTION_TAKING.getCode())) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }
        save(entity);
        //保存物料清单
        saveMaterialList(entity);
        return entity;
    }

    private void notRepeat(String orderNumber) {
        LambdaQueryWrapper<TakeOutApplicationEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(TakeOutApplicationEntity::getApplicationNum, orderNumber);
        if (count(qw) > 0) {
            throw new ResponseException(RespCodeEnum.TAKE_OUT_APPLICATION_NUM_DUPLICATE.getMsgDes());
        }
    }

    /**
     * 新增生效领料单单
     *
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TakeOutApplicationEntity addReleasedApplication(TakeOutApplicationEntity entity, String username) {
        // 判断是否需要审批
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.PRODUCTION_TAKING.getCode())) {
            throw new ResponseException(RespCodeEnum.ORDER_NEED_TO_APPROVE);
        }
        TakeOutApplicationEntity applicationEntity = takeOutApplicationService.createTakeOutApplication(entity);
        entity.setState(TakeOutApplicationStateEnum.RELEASED.getCode());
        takeOutApplicationService.updateTakeOutApplication(entity, username);
        return applicationEntity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TakeOutApplicationEntity updateTakeOutApplication(TakeOutApplicationEntity entity, String username) {
        TakeOutApplicationEntity old = getById(entity.getId());
        BomEntity bomEntity = entity.getBomEntity();
        entity.setApplicationNum(old.getApplicationNum());
        entity.setBomId(bomEntity.getId());
        entity.setBomNum(bomEntity.getBomNum());
        entity.setUpdateTime(new Date());
        Integer newState = entity.getState();
//        创建状态
        if (old.getState() == TakeOutApplicationStateEnum.CREATED.getCode()) {
            if (approveConfigService.getConfigByCode(ApproveModuleEnum.PRODUCTION_TAKING.getCode())) {
                if (newState == TakeOutApplicationStateEnum.RELEASED.getCode()) {
                    throw new ResponseException(RespCodeEnum.ORDER_NEED_TO_APPROVE);
                }
                //如果是驳回状态,修改数据后变更为待审核状态。此处只要是创建状态,状态改为待审批可覆盖这个需求
                if (newState == TakeOutApplicationStateEnum.CREATED.getCode()) {
                    entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
                }
            }
            LambdaUpdateWrapper<TakeOutApplicationEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(TakeOutApplicationEntity::getId, entity.getId())
                    .set(TakeOutApplicationEntity::getWorkOrderId, entity.getWorkOrderId())
                    .set(TakeOutApplicationEntity::getWorkOrderNumber, entity.getWorkOrderNumber())
                    .set(TakeOutApplicationEntity::getWorkOrderName, entity.getWorkOrderName())
                    .set(TakeOutApplicationEntity::getApprovalStatus, entity.getApprovalStatus())
                    .set(TakeOutApplicationEntity::getApprover, entity.getApprover())
                    .set(TakeOutApplicationEntity::getPlanPickingTime, entity.getPlanPickingTime())
                    .set(TakeOutApplicationEntity::getState, newState)
                    .set(TakeOutApplicationEntity::getBomId, entity.getBomId())
                    .set(TakeOutApplicationEntity::getBomNum, entity.getBomNum());
            update(uw);
            //保存物料清单
            updateMaterialList(entity);
        }
        if (old.getState() == TakeOutApplicationStateEnum.RELEASED.getCode()) {
            //发放状态
            if (newState == TakeOutApplicationStateEnum.CREATED.getCode()) {
                throw new ResponseException(RespCodeEnum.NOT_ALLOW_TO_MODIFY_CREATED_STATE);
            }
            LambdaUpdateWrapper<TakeOutApplicationEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(TakeOutApplicationEntity::getId, entity.getId())
                    .set(TakeOutApplicationEntity::getState, newState)
                    .set(TakeOutApplicationEntity::getUpdateTime, entity.getUpdateTime());
            update(uw);
            //更新领料出库单
            updateStockList(entity, old);
            //保存物料清单
            updateMaterialList(entity);
        }
        if (old.getState() == TakeOutApplicationStateEnum.FINISHED.getCode()) {
            //完成状态
            if (newState == TakeOutApplicationStateEnum.CLOSED.getCode()) {
                UpdateWrapper<TakeOutApplicationEntity> uw = new UpdateWrapper<>();
                uw.lambda().eq(TakeOutApplicationEntity::getId, entity.getId())
                        .set(TakeOutApplicationEntity::getState, newState)
                        .set(TakeOutApplicationEntity::getActualPickingTime, entity.getActualPickingTime());
                update(uw);
                //更新领料出库单
                updateStockList(entity, old);
                //保存物料清单
                updateMaterialList(entity);
            }
        }
        if (old.getState() == TakeOutApplicationStateEnum.CLOSED.getCode()
                || old.getState() == TakeOutApplicationStateEnum.CANCELED.getCode()) {
            throw new ResponseException(RespCodeEnum.NOT_ALLOW_TO_MODIFY);
        }
        writeBackWorkOrder2TakeOutApplication.dealWriteBack(entity);
        return entity;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public TakeOutApplicationEntity deleteTakeOutApplication(Integer id) {
        TakeOutApplicationEntity entity = getById(id);
        //不是创建状态不允许删除
        if (entity.getState() != TakeOutApplicationStateEnum.CREATED.getCode()) {
            throw new ResponseException(RespCodeEnum.NOT_ALLOW_TO_REMOVE);
        }
        removeById(id);
        removeMaterialList(id);
        removeStockList(id);
        return entity;
    }

    private void updateStockList(TakeOutApplicationEntity entity, TakeOutApplicationEntity old) {
        //删除领料出库单
        removeStockList(entity.getId());
        //保存领料出库单
        saveStockList(entity, old);
    }

    private void removeStockList(Integer id) {
        QueryWrapper<TakeOutApplicationStockEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(TakeOutApplicationStockEntity::getTakeOutApplicationId, id);
        takeOutApplicationStockService.remove(qw);
    }

    private void saveStockList(TakeOutApplicationEntity entity, TakeOutApplicationEntity old) {
        //保存领料出库单
        List<TakeOutApplicationStockEntity> stockList = entity.getStockList();
        stockList.forEach(stock -> {
            stock.setTakeOutApplicationId(old.getId());
            stock.setTakeOutApplicationNum(old.getApplicationNum());
            stock.setCreateBy(entity.getUpdateBy());
            stock.setCreateTime(entity.getUpdateTime());
        });
        takeOutApplicationStockService.saveBatch(stockList);
    }

    private void updateMaterialList(TakeOutApplicationEntity entity) {
        //删除原有的物料清单
        removeMaterialList(entity.getId());
        //保存物料清单
        saveMaterialList(entity);
    }

    private void saveMaterialList(TakeOutApplicationEntity entity) {
        BomEntity bomEntity = entity.getBomEntity();
        List<BomRawMaterialEntity> bomRawMaterialList = bomEntity.getBomRawMaterialEntities();
        if (CollectionUtils.isEmpty(bomRawMaterialList)) {
            return;
        }
        List<TakeOutApplicationMaterialEntity> list = new ArrayList<>();
        for (BomRawMaterialEntity materialEntity : bomRawMaterialList) {
            list.add(
                    TakeOutApplicationMaterialEntity.builder()
                            .takeOutApplicationId(entity.getId())
                            .takeOutApplicationNum(entity.getApplicationNum())
                            .code(materialEntity.getCode())
                            .skuId(materialEntity.getSkuId())
                            .planNum(materialEntity.getPlanNum())
                            .referenceNum(materialEntity.getReferenceNum())
                            .actualNum(materialEntity.getActualNum())
                            .updateBy(entity.getUpdateBy())
                            .createBy(entity.getUpdateBy())
                            .updateTime(entity.getUpdateTime())
                            .createTime(entity.getUpdateTime())
                            .build()
            );
        }
        takeOutApplicationMaterialService.saveBatch(list);
    }

    private void removeMaterialList(Integer id) {
        //删除物料清单
        QueryWrapper<TakeOutApplicationMaterialEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(TakeOutApplicationMaterialEntity::getTakeOutApplicationId, id);
        takeOutApplicationMaterialService.remove(qw);
    }
}
