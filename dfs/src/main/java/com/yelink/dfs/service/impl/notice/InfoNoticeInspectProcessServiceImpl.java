package com.yelink.dfs.service.impl.notice;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.notice.InfoNoticeInspectProcessEntity;
import com.yelink.dfs.mapper.notice.InfoNoticeInspectProcessMapper;
import com.yelink.dfs.service.notice.InfoNoticeInspectProcessService;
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
public class InfoNoticeInspectProcessServiceImpl extends ServiceImpl<InfoNoticeInspectProcessMapper, InfoNoticeInspectProcessEntity> implements InfoNoticeInspectProcessService {


    /**
     * 新增关联送检阶段
     *
     * @param configId
     * @param inspectProcesses
     */
    @Override
    public void addInspectProcesses(Integer configId, List<InfoNoticeInspectProcessEntity> inspectProcesses) {
        if (CollectionUtils.isEmpty(inspectProcesses)) {
            return;
        }
        for (InfoNoticeInspectProcessEntity procedure : inspectProcesses) {
            procedure.setConfigId(configId);
        }
        this.saveBatch(inspectProcesses);
    }

    /**
     * 删除关联送检阶段
     *
     * @param configId
     */
    @Override
    public void removeByConfigId(Integer configId) {
        LambdaQueryWrapper<InfoNoticeInspectProcessEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InfoNoticeInspectProcessEntity::getConfigId, configId);
        this.remove(wrapper);
    }

    /**
     * 获取关联送检阶段
     *
     * @param id
     * @return
     */
    @Override
    public List<InfoNoticeInspectProcessEntity> getByConfigId(Integer id) {
        if (id == null) {
            return new ArrayList<>();
        }
        return this.lambdaQuery().eq(InfoNoticeInspectProcessEntity::getConfigId, id).list();
    }
}
