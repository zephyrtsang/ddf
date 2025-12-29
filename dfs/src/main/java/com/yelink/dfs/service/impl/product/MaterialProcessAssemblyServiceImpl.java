package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.mapper.product.MaterialProcessAssemblyMapper;
import com.yelink.dfs.service.product.MaterialProcessAssemblyService;
import com.yelink.dfscommon.entity.dfs.MaterialProcessAssemblyEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-19 16:35
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class MaterialProcessAssemblyServiceImpl extends ServiceImpl<MaterialProcessAssemblyMapper, MaterialProcessAssemblyEntity> implements MaterialProcessAssemblyService {

    @Override
    public void save(MaterialEntity materialEntity) {
        String materialCode = materialEntity.getCode();
        // 删除旧数据
        this.lambdaUpdate().eq(MaterialProcessAssemblyEntity::getMaterialCode, materialCode).remove();
        MaterialProcessAssemblyEntity entity = materialEntity.getProcessAssemblyEntity();
        if (entity == null || (entity.getTheoryLife() == null && entity.getLifeNoticeUp() == null && StringUtils.isBlank(entity.getLifeUnit()))) {
            return;
        }
        entity.setId(null);
        entity.setMaterialCode(materialCode);
        this.save(entity);
    }
}
