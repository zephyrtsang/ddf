package com.yelink.dfs.service.impl.model;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.model.FacSensorEntity;
import com.yelink.dfs.mapper.model.FacSensorMapper;
import com.yelink.dfs.service.model.FacSensorService;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-18 10:41
 */
@Service
@AllArgsConstructor
public class FacSensorServiceImpl extends ServiceImpl<FacSensorMapper, FacSensorEntity> implements FacSensorService {

    private FacSensorMapper facSensorMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bind(Integer fid, List<FacSensorEntity> list) {
        deleteFacSensorByFid(fid);
        Iterator<FacSensorEntity> iterator = list.iterator();
        while (iterator.hasNext()) {
            FacSensorEntity next = iterator.next();
            if (StringUtils.isBlank(next.getEui())) {
                iterator.remove();
            } else {
                //判断是否为看板，看板只能绑定一个
                boardIsBinded(next);
                next.setFid(fid);
                next.setCreateDate(new Date());
            }
        }

        this.saveBatch(list);
    }

    /**
     * 判断是否是工位/产线看板，看板只能绑定一个工位或产线
     *
     * @param next
     */
    private void boardIsBinded(FacSensorEntity next) {
        Integer sensorType = next.getSensorType();
        if (sensorType == SensorTypeCodeEnum.CUBICLE_BOARD.getCode()
                || sensorType == SensorTypeCodeEnum.LINE_BOARD.getCode()) {
            QueryWrapper<FacSensorEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(FacSensorEntity::getEui, next.getEui());
            facSensorMapper.delete(queryWrapper);
        }
    }

    private void deleteFacSensorByFid(Integer fid) {
        QueryWrapper<FacSensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FacSensorEntity::getFid, fid);
        facSensorMapper.delete(queryWrapper);
    }

    @Override
    public FacSensorEntity getOneFacSensorByEui(String eui) {
        QueryWrapper<FacSensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FacSensorEntity::getEui, eui);
        return facSensorMapper.selectOne(queryWrapper);
    }

    @Override
    public List<String> getSensorEuis(Integer facId) {
        List<FacSensorEntity> list = getSensorEuiList(facId);
        List<String> euis = new ArrayList<>();
        for (FacSensorEntity entity : list) {
            euis.add(entity.getEui());
        }
        return euis;
    }

    @Override
    public List<FacSensorEntity> getSensorEuiList(Integer fid) {
        QueryWrapper<FacSensorEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(FacSensorEntity::getFid, fid);
        List<FacSensorEntity> list = list(wrapper);
        return list;
    }

    @Override
    public List<FacSensorEntity> getFacSensorListByEui(String eui) {
        QueryWrapper<FacSensorEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(FacSensorEntity::getEui, eui);
        return this.list(wrapper);

    }


}
