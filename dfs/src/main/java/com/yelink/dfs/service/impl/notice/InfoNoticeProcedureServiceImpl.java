package com.yelink.dfs.service.impl.notice;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.notice.InfoNoticeProcedureEntity;
import com.yelink.dfs.mapper.notice.InfoNoticeProcedureMapper;
import com.yelink.dfs.service.notice.InfoNoticeProcedureService;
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
public class InfoNoticeProcedureServiceImpl extends ServiceImpl<InfoNoticeProcedureMapper, InfoNoticeProcedureEntity> implements InfoNoticeProcedureService {


    /**
     * 新增关联工序
     *
     * @param configId
     * @param procedures
     */
    @Override
    public void addProcedures(Integer configId, List<InfoNoticeProcedureEntity> procedures) {
        if (CollectionUtils.isEmpty(procedures)) {
            return;
        }
        for (InfoNoticeProcedureEntity procedure : procedures) {
            procedure.setConfigId(configId);
        }
        this.saveBatch(procedures);
    }

    /**
     * 删除关联工序
     *
     * @param configId
     */
    @Override
    public void removeByConfigId(Integer configId) {
        LambdaQueryWrapper<InfoNoticeProcedureEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InfoNoticeProcedureEntity::getConfigId, configId);
        this.remove(wrapper);
    }

    /**
     * 获取关联工序
     *
     * @param id
     * @return
     */
    @Override
    public List<InfoNoticeProcedureEntity> getByConfigId(Integer id) {
        if (id == null) {
            return new ArrayList<>();
        }
        return this.lambdaQuery().eq(InfoNoticeProcedureEntity::getConfigId, id).list();
    }
}
