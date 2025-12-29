package com.yelink.dfs.service.impl.device;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.device.GridDeviceEntity;
import com.yelink.dfs.mapper.device.GridDeviceMapper;
import com.yelink.dfs.service.device.GridDeviceService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-03 17:24
 */
@Service
public class GridDeviceServiceImpl extends ServiceImpl<GridDeviceMapper, GridDeviceEntity> implements GridDeviceService {

    @Override
    public List<String> getDeviceIds(Integer gid) {
        QueryWrapper<GridDeviceEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(GridDeviceEntity::getGid, gid);

        List<GridDeviceEntity> list = list(wrapper);
        List<String> deviceIds = new ArrayList<>();
        for (GridDeviceEntity entity : list) {
            deviceIds.add(entity.getDeviceId());
        }
        return deviceIds;
    }
}
