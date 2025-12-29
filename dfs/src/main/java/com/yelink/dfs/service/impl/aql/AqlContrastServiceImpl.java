package com.yelink.dfs.service.impl.aql;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.aql.AqlContrastEntity;
import com.yelink.dfs.mapper.aql.AqlContrastMapper;
import com.yelink.dfs.service.aql.AqlContrastService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author Chensn
 * @Date 2021-11-02 19:23
 */
@Service
@AllArgsConstructor
public class AqlContrastServiceImpl extends ServiceImpl<AqlContrastMapper, AqlContrastEntity> implements AqlContrastService {


    @Override
    public AqlContrastEntity getByScopeCode(String scopeCode) {
        LambdaQueryWrapper<AqlContrastEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AqlContrastEntity::getScopeCode, scopeCode);
        return this.getOne(queryWrapper);
    }
}
