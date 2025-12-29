package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.model.VersionModelIdEnum;
import com.yelink.dfs.constant.product.TimeoutThresholdTypeEnum;
import com.yelink.dfs.entity.common.VersionChangeDTO;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureControllerConfigEntity;
import com.yelink.dfs.mapper.product.ProcedureControllerConfigMapper;
import com.yelink.dfs.service.common.VersionChangeRecordService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.ProcedureControllerConfigService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-05-09 10:15
 */
@Slf4j
@Service
public class ProcedureControllerConfigServiceImpl extends ServiceImpl<ProcedureControllerConfigMapper, ProcedureControllerConfigEntity> implements ProcedureControllerConfigService {

    @Lazy
    @Autowired
    private CraftProcedureService craftProcedureService;
    @Autowired
    private CraftService craftService;
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private WorkPropertise workPropertise;
    @Resource
    private VersionChangeRecordService versionChangeRecordService;
    /**
     * 获取工艺工序控制配置详情
     *
     * @param craftProcedureId
     * @return
     */
    @Override
    public ProcedureControllerConfigEntity getDetail(Integer craftProcedureId) {
        LambdaQueryWrapper<ProcedureControllerConfigEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ProcedureControllerConfigEntity::getCraftProcedureId, craftProcedureId);
        ProcedureControllerConfigEntity procedureControllerConfigEntity;
        try {
            procedureControllerConfigEntity = this.getOne(lambdaQueryWrapper);
        } catch (Exception e) {
            log.error("", e);
            throw new ResponseException("工艺工序含多条控制配置记录");
        }
        //如果为历史数据需要补全配置
        //if (procedureControllerConfigEntity == null) {
        //    procedureControllerConfigEntity = this.saveConfig(craftProcedureId);
        //}
        CraftProcedureEntity craftProcedureEntity = craftProcedureService.getById(craftProcedureId);
        if (craftProcedureEntity == null) {
            throw new ResponseException("找不到对应工艺工序信息");
        }
        CraftEntity craftEntity = craftService.getById(craftProcedureEntity.getCraftId());
        if (craftEntity == null) {
            throw new ResponseException("找不到对应工艺信息");
        }
        procedureControllerConfigEntity.setProcedureControllerCheck(craftEntity.getProcedureControllerCheck());
        procedureControllerConfigEntity.setProductionTimeoutThresholdConfigurationUnitName(TimeoutThresholdTypeEnum.getNameByCode(procedureControllerConfigEntity.getProductionTimeoutThresholdConfigurationUnit()));
        procedureControllerConfigEntity.setFlowTimeoutThresholdConfigurationUnitTypeName(TimeoutThresholdTypeEnum.getNameByCode(procedureControllerConfigEntity.getFlowTimeoutThresholdConfigurationUnitType()));
        return procedureControllerConfigEntity;
    }


    /**
     * 修改工艺工序控制配置
     *
     * @param procedureControllerConfigEntity
     */
    @Override
    public void edit(ProcedureControllerConfigEntity procedureControllerConfigEntity) {
        //校验状态
        CraftProcedureEntity craftProcedureEntity = craftProcedureService.getById(procedureControllerConfigEntity.getCraftProcedureId());
        // 如果为最后一道工序，换算系数只能为1
        boolean isLastProcedure = craftProcedureEntity.getIsLastProcedure().equals(Constant.YES);
        if (isLastProcedure && !procedureControllerConfigEntity.getConversionFactor().equals(1.0)) {
            throw new ResponseException(RespCodeEnum.LAST_PROCEDURE_CONVERT_FACTOR_NEED_ONE);
        }
        this.updateById(procedureControllerConfigEntity);
        if (Objects.isNull(procedureControllerConfigEntity.getMaxFailCount())) {
            this.lambdaUpdate().set(ProcedureControllerConfigEntity::getMaxFailCount, null)
                    .eq(ProcedureControllerConfigEntity::getId, procedureControllerConfigEntity.getId())
                    .update();
        }
        craftProcedureService.deleteScannerRedis(craftProcedureEntity);
    }


    /**
     * 添加配置记录
     *
     * @return
     */
    @Override
    public ProcedureControllerConfigEntity saveConfig(Integer craftProcedureId) {
        try {
            Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.DFS_PROCEDURE_CONTROLLER_CONFIG + craftProcedureId, new Date(), 1, TimeUnit.MINUTES);
            if (lockStatus == null || !lockStatus) {
                log.info("获取redis同步锁失败");
                throw new ResponseException("当前方法已被占用，稍后再试");
            }
            CraftProcedureEntity craftProcedureEntity = craftProcedureService.getById(craftProcedureId);
            if (craftProcedureEntity == null) {
                throw new ResponseException("找不到对应工艺工序");
            }
            //添加工序控制配置
            ProcedureControllerConfigEntity controllerConfigEntity = ProcedureControllerConfigEntity.builder()
                    .craftProcedureId(craftProcedureEntity.getId())
                    .increaseProductionVolume(0.0)
                    .reformCheck(false)
                    .jumpStationCheck(false)
                    .productionCheck(false)
                    .materialCheck(false)
                    .createBy(craftProcedureEntity.getCreateBy())
                    .createTime(craftProcedureEntity.getCreateTime())
                    .build();
            this.save(controllerConfigEntity);
            return controllerConfigEntity;
        } finally {
            redisTemplate.delete(RedisKeyPrefix.DFS_PROCEDURE_CONTROLLER_CONFIG + craftProcedureId);
        }
    }


    @Override
    public ProcedureControllerConfigEntity getEntityByCraftProcedureId(Integer craftProcedureId) {
        LambdaQueryWrapper<ProcedureControllerConfigEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureControllerConfigEntity::getCraftProcedureId, craftProcedureId);
        return this.getOne(wrapper);
    }

    @Override
    public Map<Integer, ProcedureControllerConfigEntity> getMapByCraftProcedureIds(List<Integer> craftProcedureIds) {
        if (CollectionUtils.isEmpty(craftProcedureIds)) {
            return new HashMap<>();
        }
        return this.lambdaQuery().in(ProcedureControllerConfigEntity::getCraftProcedureId, craftProcedureIds).list()
                .stream().collect(Collectors.toMap(ProcedureControllerConfigEntity::getCraftProcedureId, v -> v));
    }
}
