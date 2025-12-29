package com.yelink.dfs.service.impl.user;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.user.SysUserColumnRecordEntity;
import com.yelink.dfs.mapper.user.SysUserColumnRecordMapper;
import com.yelink.dfs.open.v2.common.config.dto.ColumnConfDTO;
import com.yelink.dfs.open.v2.common.config.dto.ColumnConfSelectDTO;
import com.yelink.dfs.service.user.SysUserColumnRecordService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.utils.JacksonUtil;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class SysUserColumnRecordServiceImpl extends ServiceImpl<SysUserColumnRecordMapper, SysUserColumnRecordEntity> implements SysUserColumnRecordService {

    @Resource
    protected UserAuthenService userAuthenService;
    @Resource
    private RedisTemplate redisTemplate;

    @Override
    public SysUserColumnRecordEntity getColumnConf(ColumnConfSelectDTO selectDTO) {
        String username = StringUtils.isNotBlank(selectDTO.getUsername()) ? selectDTO.getUsername() : userAuthenService.getUsername();
        LambdaQueryWrapper<SysUserColumnRecordEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(SysUserColumnRecordEntity::getUserName, username);
        qw.eq(SysUserColumnRecordEntity::getModularType, selectDTO.getModelType());
        return this.getOne(qw);
    }

    @Override
    public void saveOrUpdateColumnConf(ColumnConfDTO dto) {
        String username = StringUtils.isNotBlank(dto.getUserName()) ? dto.getUserName() : userAuthenService.getUsername();
        dto.setUserName(username);
        String key = MethodConst.USER_COLUMN + Constant.UNDERLINE + username;
        // 加锁，防止并发问题
        try {
            Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(key, new Date(), 1, TimeUnit.SECONDS);
            if (lockStatus == null || !lockStatus) {
                return;
            }

            SysUserColumnRecordEntity sysUserColumnRecordEntity = JacksonUtil.convertObject(dto, SysUserColumnRecordEntity.class);
            LambdaUpdateWrapper<SysUserColumnRecordEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(SysUserColumnRecordEntity::getUserName, dto.getUserName())
                    .eq(SysUserColumnRecordEntity::getModularType, dto.getModularType());

            SysUserColumnRecordEntity one = this.getOne(updateWrapper);
            if (one == null) {
                this.save(sysUserColumnRecordEntity);
            } else {
                sysUserColumnRecordEntity.setId(one.getId());
                this.updateById(sysUserColumnRecordEntity);
            }
        } catch (Exception e) {
            log.error("列配置保存失败", e);
        } finally {
            redisTemplate.delete(key);
        }
    }
}
