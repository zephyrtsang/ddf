package com.yelink.dfs.service.impl.notice;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.notice.InfoNoticeLineEntity;
import com.yelink.dfs.mapper.notice.InfoNoticeLineMapper;
import com.yelink.dfs.service.notice.InfoNoticeLineService;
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
public class InfoNoticeLineServiceImpl extends ServiceImpl<InfoNoticeLineMapper, InfoNoticeLineEntity> implements InfoNoticeLineService {


    /**
     * 新增关联产线
     *
     * @param configId
     * @param lines
     */
    @Override
    public void addLines(Integer configId, List<InfoNoticeLineEntity> lines) {
        if (CollectionUtils.isEmpty(lines)) {
            return;
        }
        for (InfoNoticeLineEntity line : lines) {
            line.setConfigId(configId);
        }
        this.saveBatch(lines);
    }

    @Override
    public void removeByConfigId(Integer configId) {
        LambdaQueryWrapper<InfoNoticeLineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InfoNoticeLineEntity::getConfigId, configId);
        this.remove(wrapper);
    }

    /**
     * 获取关联产线
     *
     * @param id
     * @return
     */
    @Override
    public List<InfoNoticeLineEntity> getByConfigId(Integer id) {
        if (id == null) {
            return new ArrayList<>();
        }
        return this.lambdaQuery().eq(InfoNoticeLineEntity::getConfigId, id).list();
    }
}
