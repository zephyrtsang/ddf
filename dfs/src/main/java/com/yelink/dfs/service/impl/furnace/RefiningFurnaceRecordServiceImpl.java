package com.yelink.dfs.service.impl.furnace;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.furnace.FurnaceStateEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.furnace.RefiningFurnaceRecordEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.mapper.furnace.RefiningFurnaceRecordMapper;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.furnace.RefiningFurnaceRecordService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-01 17:01
 */
@Service
@AllArgsConstructor
public class RefiningFurnaceRecordServiceImpl extends ServiceImpl<RefiningFurnaceRecordMapper, RefiningFurnaceRecordEntity> implements RefiningFurnaceRecordService {
    private WorkOrderService workOrderService;
    private MaterialService materialService;
    private DeviceService deviceService;

    @Override
    public List<RefiningFurnaceRecordEntity> getList(Integer fid) {
        QueryWrapper<RefiningFurnaceRecordEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(RefiningFurnaceRecordEntity::getFid, fid)
                .eq(RefiningFurnaceRecordEntity::getState, FurnaceStateEnum.STOP.getCode())
                .eq(RefiningFurnaceRecordEntity::getIsConfirm, false);
        return this.list(wrapper);
    }

    @Override
    public RefiningFurnaceRecordEntity getDetail(Integer id) {
        RefiningFurnaceRecordEntity entity = this.getById(id);
        //获取产品规格
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(entity.getWorkOrderNumber());
        String materialStandard = null;
        if (workOrderEntity != null) {
            MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(workOrderEntity.getMaterialCode());
            if (materialEntity != null) {
                materialStandard = materialEntity.getStandard();
            }
        }
        entity.setMaterialStandard(materialStandard);
        // 获取实时的累计耗时
        Date endTime = new Date();
        Long time = DateUtil.getTime(entity.getStartTime(), endTime);
        entity.setCumulativeTime(MathUtil.divideDouble(time, 60 * 1000, 1).longValue());
        return entity;
    }

    @Override
    public Boolean updateBindingPrincipal(RefiningFurnaceRecordEntity entity) {
        UpdateWrapper<RefiningFurnaceRecordEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(RefiningFurnaceRecordEntity::getId, entity.getId())
                .set(RefiningFurnaceRecordEntity::getFurnaceUserId, entity.getFurnaceUserId());
        return this.update(updateWrapper);
    }

    @Override
    public Boolean updateIsConfirm(RefiningFurnaceRecordEntity entity) {
        UpdateWrapper<RefiningFurnaceRecordEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(RefiningFurnaceRecordEntity::getId, entity.getId())
                .set(RefiningFurnaceRecordEntity::getIsConfirm, true)
                .set(RefiningFurnaceRecordEntity::getEndTime,new Date())
                .set(RefiningFurnaceRecordEntity::getState, FurnaceStateEnum.FINISH.getCode());
        return this.update(updateWrapper);

    }

    @Override
    public Boolean updateTappingCapacityVal(RefiningFurnaceRecordEntity entity) {
        UpdateWrapper<RefiningFurnaceRecordEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(RefiningFurnaceRecordEntity::getId, entity.getId())
                .set(RefiningFurnaceRecordEntity::getRefiningFurnaceTappingCapacityVal, entity.getRefiningFurnaceTappingCapacityVal());
        return this.update(updateWrapper);
    }

    @Override
    public List<RefiningFurnaceRecordEntity> getListByTime(String startTime, String endTime) {
        List<Integer> states = new ArrayList<>();
        states.add(FurnaceStateEnum.FINISH.getCode());
        states.add(FurnaceStateEnum.RUNNING.getCode());
        //通过时间范围获取相对应炉次信息、
        LambdaQueryWrapper<RefiningFurnaceRecordEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(RefiningFurnaceRecordEntity::getState, states);
        WrapperUtil.between(wrapper, RefiningFurnaceRecordEntity::getCreateTime, startTime, endTime);
        List<RefiningFurnaceRecordEntity> list = this.list(wrapper);
        list.forEach(this::showNameAndState);
        return list;

    }

    @Override
    public Boolean updateState(RefiningFurnaceRecordEntity entity) {
        UpdateWrapper<RefiningFurnaceRecordEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(RefiningFurnaceRecordEntity::getId, entity.getId())
                .set(RefiningFurnaceRecordEntity::getRefiningFurnaceFid,entity.getRefiningFurnaceFid())
                .set(RefiningFurnaceRecordEntity::getState, FurnaceStateEnum.RUNNING.getCode());
        return this.update(updateWrapper);
    }

    @Override
    public RefiningFurnaceRecordEntity getRunningFurnace(Integer fid) {
        QueryWrapper<RefiningFurnaceRecordEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(RefiningFurnaceRecordEntity::getRefiningFurnaceFid, fid)
                .eq(RefiningFurnaceRecordEntity::getState, FurnaceStateEnum.RUNNING.getCode())
                .orderByDesc(RefiningFurnaceRecordEntity::getCreateTime)
                .orderByDesc(RefiningFurnaceRecordEntity::getId)
                .last("limit 1");
        return this.getOne(wrapper);
    }

    private void showNameAndState(RefiningFurnaceRecordEntity entity) {
        DeviceEntity deviceEntity = deviceService.getById(entity.getDeviceId());
        entity.setDeviceName(deviceEntity != null ? deviceEntity.getDeviceName() : null);
        String nameByCode = FurnaceStateEnum.getNameByCode(entity.getState());
        entity.setStateName(nameByCode);
    }

    @Override
    public RefiningFurnaceRecordEntity selectBy(String furnaceCode, Integer fid) {
        LambdaQueryWrapper<RefiningFurnaceRecordEntity> refiningWrapper = new LambdaQueryWrapper<>();
        refiningWrapper.eq(RefiningFurnaceRecordEntity::getFurnaceCode, furnaceCode)
                .eq(RefiningFurnaceRecordEntity::getRefiningFurnaceFid, fid);
        return getOne(refiningWrapper);
    }


}
