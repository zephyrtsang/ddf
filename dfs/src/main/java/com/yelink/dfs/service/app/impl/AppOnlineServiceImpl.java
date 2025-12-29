package com.yelink.dfs.service.app.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.app.AppOnlineMapper;
import com.yelink.dfs.open.v2.common.config.dto.AppOnlineInsertDTO;
import com.yelink.dfs.service.app.AppOnlineService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.app.AppOnlineEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 在线小程序清单Service实现类
 */
@Service
public class AppOnlineServiceImpl extends ServiceImpl<AppOnlineMapper, AppOnlineEntity> implements AppOnlineService {

    @Override
    public AppOnlineEntity getByApplicationId(String applicationId) {
        LambdaQueryWrapper<AppOnlineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppOnlineEntity::getApplicationId, applicationId);
        return getOne(wrapper);
    }

    @Override
    public AppOnlineEntity getByPermissionId(String permissionId) {
        LambdaQueryWrapper<AppOnlineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppOnlineEntity::getPermissionId, permissionId);
        return getOne(wrapper);
    }

    @Override
    public void bind(List<AppOnlineInsertDTO> insertDTOs) {
        List<AppOnlineEntity> appOnlineEntities = JacksonUtil.convertArray(insertDTOs, AppOnlineEntity.class);
        for (AppOnlineEntity appOnlineEntity : appOnlineEntities) {
            AppOnlineEntity existEntity = this.lambdaQuery().eq(AppOnlineEntity::getPermissionId, appOnlineEntity.getPermissionId()).one();
            if (Objects.nonNull(existEntity)) {
                throw new ResponseException(RespCodeEnum.DFS_EXIST_SAME_APP_ONLINE_DATA);
            }
        }
        this.saveBatch(appOnlineEntities);
    }
}