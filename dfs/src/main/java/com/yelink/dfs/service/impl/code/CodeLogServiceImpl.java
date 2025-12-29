package com.yelink.dfs.service.impl.code;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.dto.RelationOrderDTO;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.task.TaskEntity;
import com.yelink.dfs.mapper.code.CodeLogMapper;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderInterface;
import com.yelink.dfs.open.v1.code.dto.CodeLogPageDTO;
import com.yelink.dfs.open.v1.workOrder.dto.WorkOrderDetailDTO;
import com.yelink.dfs.service.code.CodeLogService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.common.config.OrderTypeConfigService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.task.OrderCategoryService;
import com.yelink.dfs.service.task.TaskService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.code.CodeRelationTypeEnum;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderDetailDTO;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.dfs.OrderTypeConfigEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeLogEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Slf4j
@Service
public class CodeLogServiceImpl extends ServiceImpl<CodeLogMapper, CodeLogEntity> implements CodeLogService {

    @Resource
    private SysUserService userService;
    @Resource
    private CraftProcedureService craftProcedureService;
    @Resource
    private FacilitiesService facilitiesService;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private WorkPropertise workPropertise;
    @Resource
    private OrderTypeConfigService orderTypeConfigService;
    @Resource
    private TaskService taskService;
    @Resource
    private ProductFlowCodeService productFlowCodeService;
    @Lazy
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private ExtProductOrderInterface extProductOrderInterface;
    @Resource
    private GridService gridService;
    @Resource
    private OrderCategoryService orderCategoryService;

    @Override
    public Page<CodeLogEntity> getList(CodeLogPageDTO dto) {
        LambdaQueryWrapper<CodeLogEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(dto.getStartTime()) && StringUtils.isNotBlank(dto.getEndTime())) {
            wrapper.between(CodeLogEntity::getCreateTime, dto.getStartTime(), dto.getEndTime());
        }
        wrapper.like(StringUtils.isNotBlank(dto.getNickname()), CodeLogEntity::getNickname, dto.getNickname());
        wrapper.like(StringUtils.isNotBlank(dto.getCode()), CodeLogEntity::getCode, dto.getCode());
        wrapper.eq(StringUtils.isNotBlank(dto.getFullCode()), CodeLogEntity::getCode, dto.getFullCode());
        wrapper.like(StringUtils.isNotBlank(dto.getType()), CodeLogEntity::getType, dto.getType());
        wrapper.like(StringUtils.isNotBlank(dto.getDes()), CodeLogEntity::getDes, dto.getDes());
        wrapper.like(StringUtils.isNotBlank(dto.getUrl()), CodeLogEntity::getUrl, dto.getUrl());
        wrapper.like(StringUtils.isNotBlank(dto.getRemark()), CodeLogEntity::getRemark, dto.getRemark());
        wrapper.eq(StringUtils.isNotBlank(dto.getRelationType()), CodeLogEntity::getRelationType, dto.getRelationType())
                .eq(StringUtils.isNotBlank(dto.getRelationNumber()), CodeLogEntity::getRelationNumber, dto.getRelationNumber());
        wrapper.orderByDesc(CodeLogEntity::getId);
        Page<CodeLogEntity> page = this.page(dto.limitPage(CodeLogEntity.class), wrapper);
        showName(page.getRecords());
        return page;
    }

    /**
     * 根据条码号拿到日志列表
     *
     * @param code
     * @return
     */
    @Override
    public List<CodeLogEntity> listByCode(String code) {
        List<CodeLogEntity> codeLogEntityList = this.lambdaQuery().eq(CodeLogEntity::getCode, code).list();
        showName(codeLogEntityList);
        return codeLogEntityList;
    }

    private void showName(List<CodeLogEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        Set<String> relationTypes = records.stream().map(CodeLogEntity::getRelationType).collect(Collectors.toSet());
        Map<String, String> relationTypeNameMap = orderTypeConfigService.lambdaQuery().in(OrderTypeConfigEntity::getCode, relationTypes).list()
                .stream().collect(Collectors.toMap(OrderTypeConfigEntity::getCode, OrderTypeConfigEntity::getName));
        for (CodeLogEntity record : records) {
            // 关联类型名称
            record.setRelationTypeName(relationTypeNameMap.get(record.getRelationType()));
        }
    }

    @Async
    @Override
    public void add(ProductFlowCodeEntity codeEntity, ProductFlowCodeRecordEntity recordEntity, String des, String type) {
        String nickname = userService.getNicknameByUsername(recordEntity.getReportBy());
        FacilitiesEntity facilitiesEntity = this.getFac(recordEntity.getFacId());
        CraftProcedureEntity craftProcedureEntity = this.getCraftProcedure(recordEntity.getProdureId());
        StringBuilder builder = new StringBuilder();
        builder.append("在工位[");
        if (facilitiesEntity != null) {
            builder.append(facilitiesEntity.getFname());
        }
        builder.append("]，工序[");
        if (craftProcedureEntity != null) {
            builder.append(craftProcedureEntity.getProcedureName());
        }
        builder.append("]进行了").append(des).append("。");
        CodeLogEntity entity = CodeLogEntity.builder().code(codeEntity.getProductFlowCode())
                .relationType(codeEntity.getRelationTypeCode()).relationNumber(codeEntity.getRelationNumber())
                .type(type).des(builder.toString()).username(recordEntity.getReportBy()).nickname(nickname)
                .createTime(new Date()).build();
        this.save(entity);
    }

    /**
     * 查询工位信息
     *
     * @param fid
     * @return
     */
    private FacilitiesEntity getFac(Integer fid) {
        FacilitiesEntity facilitiesEntity;
        String facilitiesEntityKey = RedisKeyPrefix.SCANNER_FACILITIES + fid;
        Object object = redisTemplate.opsForValue().get(facilitiesEntityKey);
        if (object != null) {
            facilitiesEntity = JSONObject.parseObject((String) object, FacilitiesEntity.class);
        } else {
            facilitiesEntity = facilitiesService.getById(fid);
            if (facilitiesEntity != null) {
                redisTemplate.opsForValue().set(facilitiesEntityKey, JSONObject.toJSONString(facilitiesEntity), workPropertise.getScannerRecordTime(), TimeUnit.MINUTES);
            }
        }
        return facilitiesEntity;
    }

    /**
     * 查询工艺工序信息
     *
     * @param craftProcedureId
     * @return
     */
    private CraftProcedureEntity getCraftProcedure(Integer craftProcedureId) {
        CraftProcedureEntity craftProcedureEntity;
        String craftProcedureEntityKey = RedisKeyPrefix.SCANNER_CRAFT_PROCEDURE + craftProcedureId;
        Object craftProcedureObject = redisTemplate.opsForValue().get(craftProcedureEntityKey);
        if (craftProcedureObject != null) {
            craftProcedureEntity = JSONObject.parseObject((String) craftProcedureObject, CraftProcedureEntity.class);
        } else {
            craftProcedureEntity = craftProcedureService.getById(craftProcedureId);
            if (craftProcedureEntity != null) {
                redisTemplate.opsForValue().set(craftProcedureEntityKey, JSONObject.toJSONString(craftProcedureEntity), workPropertise.getScannerRecordTime(), TimeUnit.MINUTES);
            }
        }

        return craftProcedureEntity;
    }

    /**
     * 获取条码关联单据列表
     *
     * @param code
     * @return
     */
    @Override
    public List<RelationOrderDTO> listRelationNumberByCode(String code) {
        ProductFlowCodeEntity codeEntity = productFlowCodeService.getByProductFlowCode(code);
        if (codeEntity == null) {
            throw new ResponseException("找不到对应条码信息");
        }
        // 查询条码日志
        QueryWrapper<CodeLogEntity> wrapper = new QueryWrapper<>();
        wrapper.select("distinct relation_number, relation_type");
        wrapper.lambda().eq(CodeLogEntity::getCode, code);
        List<CodeLogEntity> list = this.list(wrapper);
        List<RelationOrderDTO> result = new ArrayList<>();
        Map<String, Integer> codeRelationMap = new HashMap<>();
        for (int i = 0; i < list.size(); i++) {
            CodeLogEntity entity = list.get(i);
            RelationOrderDTO dto = RelationOrderDTO.builder().relationNumber(entity.getRelationNumber())
                    .relationType(entity.getRelationType())
                    .relationSource("条码关联")
                    .build();
            result.add(dto);
            codeRelationMap.put(getKey(entity.getRelationType(), entity.getRelationNumber()), i);
        }
        // 查询任务中心关联单据
        List<TaskEntity> taskEntities = taskService.orderTrace(codeEntity.getRelationTypeCode(), codeEntity.getRelationNumber());
        for (TaskEntity taskEntity : taskEntities) {
            RelationOrderDTO orderDTO = RelationOrderDTO.builder().relationNumber(taskEntity.getOrderNumber())
                    .materialLineId(taskEntity.getMaterialLineId())
                    .relationType(taskEntity.getOrderCategory())
                    .orderState(taskEntity.getOrderState())
                    .orderStateName(taskEntity.getOrderStateName())
                    .orderProgress(taskEntity.getTaskProgress())
                    .build();
            String key = getKey(taskEntity.getOrderCategory(), taskEntity.getOrderNumber());
            Integer i = codeRelationMap.get(key);
            if (i != null) {
                // 覆盖原有数据
                orderDTO.setRelationSource("条码关联");
                result.set(i, orderDTO);
            } else {
                orderDTO.setRelationSource("单据关联");
                result.add(orderDTO);
            }
        }
        Map<String, String> categoryCodeNameMap = orderCategoryService.getCodeNameMap();
        for (RelationOrderDTO dto : result) {
            dto.setRelationTypeName(categoryCodeNameMap.get(dto.getRelationType()));
            if (CodeRelationTypeEnum.WORK_ORDER.getCodeStr().equals(dto.getRelationType())) {
                // 查询工单信息
                WorkOrderDetailDTO workOrderDetailDTO = WorkOrderDetailDTO.builder().workOrderNumber(dto.getRelationNumber()).isShowSimpleInfo(true).build();
                WorkOrderEntity workOrderEntity = workOrderService.getWorkOrderById(workOrderDetailDTO);
                if (workOrderEntity != null) {
                    dto.setWorkCenterId(workOrderEntity.getWorkCenterId());
                    dto.setWorkCenterName(workOrderEntity.getWorkCenterName());
                    dto.setProductionBasicUnitCode(workOrderEntity.getProductionBasicUnitCode());
                    dto.setProductionBasicUnitName(workOrderEntity.getProductionBasicUnitName());
                }
            } else if (CodeRelationTypeEnum.PRODUCT_ORDER.getCodeStr().equals(dto.getRelationType())) {
                // 查询生产订单信息
                ProductOrderEntity orderEntity = extProductOrderInterface.selectProductOrderByNumber(ProductOrderDetailDTO.builder().productOrderNumber(dto.getRelationNumber()).build());
                String gridCode = orderEntity.getProductOrderMaterial().getGridCode();
                if (StringUtils.isBlank(gridCode)) {
                    continue;
                }
                dto.setGridCode(gridCode);
                GridEntity gridEntity = gridService.getDetailByCode(gridCode);
                dto.setGridName(gridEntity.getGname());
            }
        }
        return result;
    }

    private String getKey(String relationType, String relationNumber) {
        return relationType + Constants.UNDER_LINE + relationNumber;
    }

    @Override
    public void addCodeLog(List<ProductFlowCodeEntity> codeEntities, String des) {
        if (CollectionUtils.isEmpty(codeEntities)) {
            return;
        }
        codeEntities.forEach(o -> o.setCodeLogDes(des));
        this.addCodeLog(codeEntities);
    }

    @Override
    public void addCodeLog(List<ProductFlowCodeEntity> codeEntities) {
        if (CollectionUtils.isEmpty(codeEntities)) {
            return;
        }
        String nickname = userService.getNicknameByUsername(codeEntities.get(0).getCreateBy());
        List<CodeLogEntity> list = new ArrayList<>();
        Date date = new Date();
        for (ProductFlowCodeEntity codeEntity : codeEntities) {
            CodeLogEntity entity = CodeLogEntity.builder().code(codeEntity.getProductFlowCode())
                    .relationType(codeEntity.getRelationTypeCode()).relationNumber(codeEntity.getRelationNumber())
                    .type(codeEntity.getCodeLogDes()).des(codeEntity.getCodeLogDes()).username(codeEntity.getCreateBy()).nickname(nickname)
                    .createTime(date).build();
            list.add(entity);
        }
        this.saveBatch(list);
    }
}
