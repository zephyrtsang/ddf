package com.yelink.dfs.service.impl.furnace;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.furnace.ConfigDefValEntity;
import com.yelink.dfs.mapper.furnace.ConfigDefValMapper;
import com.yelink.dfs.service.furnace.ConfigDefValService;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author zhuang
 * @Date 2021-10-22 16:04
 */
@Service
public class ConfigDefValServiceImpl extends ServiceImpl<ConfigDefValMapper, ConfigDefValEntity> implements ConfigDefValService {

    @Override
    public ConfigDefValEntity getTappingCapacityDefVal(Integer fid) {
        LambdaQueryWrapper<ConfigDefValEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(ConfigDefValEntity::getFid, fid)
                .eq(ConfigDefValEntity::getCode, Constant.TAPPING_CAPACITY_EN);
        return this.getOne(qw);
    }

    @Override
    public ConfigDefValEntity getSecMaterialDefVal(Integer fid, String code) {
        LambdaQueryWrapper<ConfigDefValEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(ConfigDefValEntity::getFid, fid)
                .eq(ConfigDefValEntity::getCode, code);
        return this.getOne(qw);
    }

    @Override
    public void saveOrUpdateByFidCode(ConfigDefValEntity entity) {
        ConfigDefValEntity configDefValEntity = getSecMaterialDefVal(entity.getFid(),entity.getCode());
        if(configDefValEntity != null){
            entity.setId(configDefValEntity.getId());
        }
        saveOrUpdate(entity);

    }

    @Override
    public void saveOrUpdateByFid(ConfigDefValEntity entity) {
        LambdaQueryWrapper<ConfigDefValEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(ConfigDefValEntity::getFid, entity.getFid());
        qw.eq(ConfigDefValEntity::getCode,entity.getCode());
        ConfigDefValEntity configDefValEntity = this.getOne(qw);
        if(configDefValEntity != null){
            entity.setId(configDefValEntity.getId());
        }
        saveOrUpdate(entity);
    }

    @Override
    public ConfigDefValEntity getByFidCode(String materialCode, Integer fid) {
        LambdaQueryWrapper<ConfigDefValEntity> configQw = new LambdaQueryWrapper<>();
        configQw.eq(ConfigDefValEntity::getCode, materialCode)
                .eq(ConfigDefValEntity::getFid, fid);
        return getOne(configQw);
    }
}
