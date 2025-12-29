package com.yelink.dfs.service.impl.device;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.device.FacDeviceEntity;
import com.yelink.dfs.mapper.device.FacDeviceMapper;
import com.yelink.dfs.service.device.FacDeviceService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-03 14:53
 */
@Service
public class FacDeviceServiceImpl extends ServiceImpl<FacDeviceMapper, FacDeviceEntity> implements FacDeviceService {

    @Override
    public List<String> getDeviceIds(Integer fid) {

        QueryWrapper<FacDeviceEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(FacDeviceEntity::getFid, fid);
        List<FacDeviceEntity> list = list(wrapper);
        List<String> deviceIds = new ArrayList<>();

        for (FacDeviceEntity entity : list) {
            deviceIds.add(entity.getDeviceId());
        }

        return deviceIds;

    }
}
