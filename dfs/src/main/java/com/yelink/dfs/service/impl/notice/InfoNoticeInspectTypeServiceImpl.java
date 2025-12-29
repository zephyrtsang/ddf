package com.yelink.dfs.service.impl.notice;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.notice.InfoNoticeInspectTypeEntity;
import com.yelink.dfs.mapper.notice.InfoNoticeInspectTypeMapper;
import com.yelink.dfs.service.notice.InfoNoticeInspectTypeService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-18 16:12
 */
@Service
@AllArgsConstructor
public class InfoNoticeInspectTypeServiceImpl extends ServiceImpl<InfoNoticeInspectTypeMapper, InfoNoticeInspectTypeEntity> implements InfoNoticeInspectTypeService {


    /**
     * 新增关联送检类型
     *
     * @param configId
     * @param inspectTypes
     */
    @Override
    public void addInspectTypes(Integer configId, List<InfoNoticeInspectTypeEntity> inspectTypes) {
        if (CollectionUtils.isEmpty(inspectTypes)) {
            return;
        }
        for (InfoNoticeInspectTypeEntity procedure : inspectTypes) {
            procedure.setConfigId(configId);
        }
        this.saveBatch(inspectTypes);
    }

    /**
     * 删除关联送检类型
     *
     * @param configId
     */
    @Override
    public void removeByConfigId(Integer configId) {
        LambdaQueryWrapper<InfoNoticeInspectTypeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InfoNoticeInspectTypeEntity::getConfigId, configId);
        this.remove(wrapper);
    }

    /**
     * 获取关联送检类型
     *
     * @param id
     * @return
     */
    @Override
    public List<InfoNoticeInspectTypeEntity> getByConfigId(Integer id) {
        if (id == null) {
            return new ArrayList<>();
        }
        return this.lambdaQuery().eq(InfoNoticeInspectTypeEntity::getConfigId, id).list();
    }
}
