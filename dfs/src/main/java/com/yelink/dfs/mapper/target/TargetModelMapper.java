package com.yelink.dfs.mapper.target;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.target.TargetModelEntity;
import org.springframework.stereotype.Repository;

import java.util.List;


/**
 * TargetModelMapper
 *
 * @author zengzhengfu
 * @Date 2021-03-06 16:13
 */
@Repository
public interface TargetModelMapper extends BaseMapper<TargetModelEntity> {

    /**
     * 获取实时记录指标集合
     *
     * @param modelId
     * @return
     */
    List<String> getConstantTargetList(Integer modelId);
}
