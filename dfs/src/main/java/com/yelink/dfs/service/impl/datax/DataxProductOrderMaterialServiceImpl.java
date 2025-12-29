package com.yelink.dfs.service.impl.datax;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.datax.DataxProductOrderMaterialEntity;
import com.yelink.dfs.mapper.datax.DataxProductOrderMaterialMapper;
import com.yelink.dfs.service.datax.DataxProductOrderMaterialService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author idea
 */
@Service
public class DataxProductOrderMaterialServiceImpl extends ServiceImpl<DataxProductOrderMaterialMapper, DataxProductOrderMaterialEntity> implements DataxProductOrderMaterialService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public boolean existByGridCode(String gridCode) {
        return lambdaQuery().eq(DataxProductOrderMaterialEntity::getGridCode, gridCode).exists();
    }
}
