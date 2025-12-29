package com.yelink.dfs.service.impl.target;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.mapper.target.TargetDictMapper;
import com.yelink.dfs.service.target.TargetDictService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 指标字典
 *
 * @author zengzhengfu
 * @Date 2021-03-01 15:10
 */
@Service
@AllArgsConstructor
public class TargetDictServiceImpl extends ServiceImpl<TargetDictMapper, TargetDictEntity> implements TargetDictService {

    /**
     * 添加指标
     *
     * @param entity
     */
    public void addTarget(TargetDictEntity entity) {
        boolean save = save(entity);
    }

    /**
     * 删除指标
     *
     * @param targetId
     */
    public void deleteById(int targetId) {
        boolean remove = removeById(targetId);
    }

    /**
     * 修改指标
     *
     * @param entity
     */
    public void updateTarget(TargetDictEntity entity) {
        boolean update = updateById(entity);
    }

    @Override
    public TargetDictEntity getByTargetName(String targetName) {
        LambdaQueryWrapper<TargetDictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TargetDictEntity::getTargetName, targetName)
                .last("limit 1");
        return getOne(wrapper);
    }
}
